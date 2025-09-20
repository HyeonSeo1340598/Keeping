package com.ssafy.keeping.domain.charge.consumer;

import com.ssafy.keeping.domain.charge.event.PaymentCompletedEvent;
import com.ssafy.keeping.domain.charge.event.PaymentRollbackEvent;
import com.ssafy.keeping.domain.charge.event.PointAccumulationSuccessEvent;
import com.ssafy.keeping.domain.charge.model.SettlementTask;
import com.ssafy.keeping.domain.charge.repository.SettlementTaskRepository;
import com.ssafy.keeping.domain.idempotency.service.SagaIdempotencyService;
import com.ssafy.keeping.domain.payment.transactions.constant.TransactionType;
import com.ssafy.keeping.domain.payment.transactions.model.Transaction;
import com.ssafy.keeping.domain.payment.transactions.repository.TransactionRepository;
import com.ssafy.keeping.domain.store.model.Store;
import com.ssafy.keeping.domain.store.repository.StoreRepository;
import com.ssafy.keeping.domain.user.customer.model.Customer;
import com.ssafy.keeping.domain.user.customer.repository.CustomerRepository;
import com.ssafy.keeping.domain.wallet.constant.LotSourceType;
import com.ssafy.keeping.domain.wallet.constant.LotStatus;
import com.ssafy.keeping.domain.wallet.constant.WalletType;
import com.ssafy.keeping.domain.wallet.model.Wallet;
import com.ssafy.keeping.domain.wallet.model.WalletStoreBalance;
import com.ssafy.keeping.domain.wallet.model.WalletStoreLot;
import com.ssafy.keeping.domain.wallet.repository.WalletRepository;
import com.ssafy.keeping.domain.wallet.repository.WalletStoreBalanceRepository;
import com.ssafy.keeping.domain.wallet.repository.WalletStoreLotRepository;
import com.ssafy.keeping.global.exception.CustomException;
import com.ssafy.keeping.global.exception.constants.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 포인트 적립 Consumer
 * - PaymentCompletedEvent를 받아서 포인트 적립 처리
 * - 성공 시 PointAccumulationSuccessEvent 발행
 * - 실패 시 PaymentRollbackEvent 발행
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PointAccumulationConsumer {

    private final SagaIdempotencyService sagaIdempotencyService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    // Repositories
    private final CustomerRepository customerRepository;
    private final StoreRepository storeRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final WalletStoreLotRepository walletStoreLotRepository;
    private final WalletStoreBalanceRepository walletStoreBalanceRepository;
    private final SettlementTaskRepository settlementTaskRepository;

    private static final String CONSUMER_GROUP = "point-accumulation-consumer";

    @KafkaListener(topics = "payment-completed", groupId = "keeping-payment-group")
    @Transactional
    public void handlePaymentCompleted(PaymentCompletedEvent event, Acknowledgment acknowledgment) {
        log.info("포인트 적립 처리 시작 - EventId: {}, SagaId: {}, TransactionUniqueNo: {}",
                event.getEventId(), event.getSagaId(), event.getTransactionUniqueNo());

        // 멱등성 검사
        if (sagaIdempotencyService.isEventProcessed(event.getEventId(), CONSUMER_GROUP)) {
            log.info("이미 처리된 이벤트 - EventId: {}", event.getEventId());
            acknowledgment.acknowledge();
            return;
        }

        // 이벤트 처리 시작 기록
        sagaIdempotencyService.markEventAsProcessing(
                event.getEventId(),
                event.getSagaId(),
                CONSUMER_GROUP,
                event.getEventType()
        );

        try {
            // 포인트 적립 처리
            PointAccumulationResult result = processPointAccumulation(event);

            // 성공 이벤트 발행
            PointAccumulationSuccessEvent successEvent = PointAccumulationSuccessEvent.create(
                    event.getSagaId(),
                    event.getTransactionUniqueNo(),
                    result.getTransactionId(),
                    event.getCustomerId(),
                    result.getCustomerName(),
                    event.getStoreId(),
                    event.getStoreName(),
                    result.getOwnerId(),
                    event.getPaymentAmount(),
                    event.getTotalPoints(),
                    result.getRemainingBalance()
            );

            kafkaTemplate.send("point-accumulation-success", successEvent);

            // SAGA 상태 업데이트
            sagaIdempotencyService.updateSagaStatus(
                    event.getSagaId(),
                    com.ssafy.keeping.domain.idempotency.model.SagaInstance.SagaStatus.POINT_ACCUMULATION_SUCCESS,
                    "POINT_ACCUMULATED"
            );

            // 이벤트 처리 성공 기록
            sagaIdempotencyService.markEventAsSuccess(event.getEventId(), CONSUMER_GROUP);

            log.info("포인트 적립 성공 - TransactionId: {}, TotalPoints: {}, Balance: {}",
                    result.getTransactionId(), event.getTotalPoints(), result.getRemainingBalance());

        } catch (Exception e) {
            log.error("포인트 적립 실패 - EventId: {}, Error: {}", event.getEventId(), e.getMessage(), e);

            // 실패 이벤트 발행 (보상 트랜잭션 트리거)
            PaymentRollbackEvent rollbackEvent = PaymentRollbackEvent.create(
                    event.getSagaId(),
                    event.getTransactionUniqueNo(),
                    event.getCustomerId(),
                    event.getStoreId(),
                    "포인트 적립 실패",
                    "POINT_ACCUMULATION",
                    e.getMessage()
            );

            kafkaTemplate.send("payment-rollback", rollbackEvent);

            // SAGA 실패 처리
            sagaIdempotencyService.markSagaAsFailed(event.getSagaId(), e.getMessage());

            // 이벤트 처리 실패 기록
            sagaIdempotencyService.markEventAsFailed(event.getEventId(), CONSUMER_GROUP, e.getMessage());
        }

        acknowledgment.acknowledge();
    }

    private PointAccumulationResult processPointAccumulation(PaymentCompletedEvent event) {
        // 1. 고객 정보 조회
        Customer customer = customerRepository.findById(event.getCustomerId())
                .orElseThrow(() -> new CustomException(ErrorCode.CUSTOMER_NOT_FOUND));

        // 2. 가게 정보 조회
        Store store = storeRepository.findById(event.getStoreId())
                .orElseThrow(() -> new CustomException(ErrorCode.STORE_NOT_FOUND));

        // 3. 개인 지갑 조회 또는 생성
        Wallet wallet = walletRepository.findByCustomerAndWalletType(customer, WalletType.INDIVIDUAL)
                .orElseGet(() -> {
                    Wallet newWallet = Wallet.builder()
                            .customer(customer)
                            .walletType(WalletType.INDIVIDUAL)
                            .build();
                    return walletRepository.save(newWallet);
                });

        // 4. Transaction 생성
        Transaction transaction = Transaction.builder()
                .wallet(wallet)
                .customer(customer)
                .store(store)
                .transactionType(TransactionType.CHARGE)
                .amount(event.getTotalPoints())
                .transactionUniqueNo(event.getTransactionUniqueNo())
                .build();
        transaction = transactionRepository.save(transaction);

        // 5. WalletStoreLot 생성 (1년 후 만료)
        LocalDateTime expiredAt = LocalDateTime.now().plusYears(1);
        WalletStoreLot lot = WalletStoreLot.builder()
                .wallet(wallet)
                .store(store)
                .amountTotal(event.getTotalPoints())
                .amountRemaining(event.getTotalPoints())
                .acquiredAt(LocalDateTime.now())
                .expiredAt(expiredAt)
                .sourceType(LotSourceType.CHARGE)
                .lotStatus(LotStatus.ACTIVE)
                .originChargeTransaction(transaction)
                .build();
        walletStoreLotRepository.save(lot);

        // 6. WalletStoreBalance 업데이트 또는 생성
        WalletStoreBalance balance = walletStoreBalanceRepository
                .findByWalletAndStore(wallet, store)
                .orElseGet(() -> WalletStoreBalance.builder()
                        .wallet(wallet)
                        .store(store)
                        .balance(0L)
                        .build());

        balance.addBalance(event.getTotalPoints());
        walletStoreBalanceRepository.save(balance);

        // 7. SettlementTask 생성
        SettlementTask settlementTask = SettlementTask.builder()
                .transaction(transaction)
                .actualPaymentAmount(event.getPaymentAmount())
                .status(SettlementTask.Status.PENDING)
                .build();
        settlementTaskRepository.save(settlementTask);

        return PointAccumulationResult.builder()
                .transactionId(transaction.getTransactionId())
                .customerName(customer.getName())
                .ownerId(store.getOwner().getOwnerId())
                .remainingBalance(balance.getBalance())
                .build();
    }

    @lombok.Builder
    @lombok.Getter
    private static class PointAccumulationResult {
        private final Long transactionId;
        private final String customerName;
        private final Long ownerId;
        private final Long remainingBalance;
    }
}