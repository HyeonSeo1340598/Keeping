package com.ssafy.keeping.domain.charge.consumer;

import com.ssafy.keeping.domain.charge.event.PaymentRollbackEvent;
import com.ssafy.keeping.domain.charge.event.PaymentRollbackDLQEvent;
import com.ssafy.keeping.domain.idempotency.service.SagaIdempotencyService;
import com.ssafy.keeping.domain.payment.transactions.model.Transaction;
import com.ssafy.keeping.domain.payment.transactions.repository.TransactionRepository;
import com.ssafy.keeping.global.exception.CustomException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 보상 트랜잭션 Consumer
 * - PaymentRollbackEvent를 받아서 카드 결제 취소 처리
 * - SAGA 패턴의 핵심인 Compensation 로직 구현
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CompensationConsumer {

    private final SagaIdempotencyService sagaIdempotencyService;
    private final TransactionRepository transactionRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String CONSUMER_GROUP = "compensation-consumer";

    @KafkaListener(topics = "payment-rollback", groupId = "keeping-payment-group")
    @Transactional
    public void handlePaymentRollback(PaymentRollbackEvent event, Acknowledgment acknowledgment) {
        log.error("보상 트랜잭션 시작 - EventId: {}, SagaId: {}, TransactionUniqueNo: {}, Reason: {}",
                event.getEventId(), event.getSagaId(), event.getTransactionUniqueNo(), event.getReason());

        // 멱등성 검사
        if (sagaIdempotencyService.isEventProcessed(event.getEventId(), CONSUMER_GROUP)) {
            log.info("이미 처리된 보상 트랜잭션 이벤트 - EventId: {}", event.getEventId());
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
            // 카드 결제 취소 처리
            boolean rollbackSuccess = processPaymentRollback(event);

            if (rollbackSuccess) {
                // SAGA 보상 완료 상태로 업데이트
                sagaIdempotencyService.updateSagaStatus(
                        event.getSagaId(),
                        com.ssafy.keeping.domain.idempotency.model.SagaInstance.SagaStatus.COMPENSATING,
                        "PAYMENT_ROLLBACK_COMPLETED"
                );

                // 이벤트 처리 성공 기록
                sagaIdempotencyService.markEventAsSuccess(event.getEventId(), CONSUMER_GROUP);

                log.info("보상 트랜잭션 성공 - TransactionUniqueNo: {}, SagaId: {}",
                        event.getTransactionUniqueNo(), event.getSagaId());

            } else {
                throw new RuntimeException("카드 결제 취소 실패");
            }

        } catch (Exception e) {
            log.error("보상 트랜잭션 실패 - EventId: {}, Error: {}", event.getEventId(), e.getMessage(), e);

            // 보상 트랜잭션도 실패한 경우 Dead Letter Queue로 전송
            sendToDeadLetterQueue(event, e.getMessage());

            // SAGA 최종 실패 처리
            sagaIdempotencyService.markSagaAsFailed(
                    event.getSagaId(),
                    "보상 트랜잭션 실패: " + e.getMessage()
            );

            // 이벤트 처리 실패 기록
            sagaIdempotencyService.markEventAsFailed(event.getEventId(), CONSUMER_GROUP, e.getMessage());
        }

        acknowledgment.acknowledge();
    }

    private boolean processPaymentRollback(PaymentRollbackEvent event) {
        try {
            // 1. Transaction 조회 (이미 생성되었다면)
            Optional<Transaction> transactionOpt = transactionRepository
                    .findByTransactionUniqueNo(event.getTransactionUniqueNo());

            if (transactionOpt.isPresent()) {
                // Transaction이 이미 생성된 경우: 포인트도 이미 적립됨
                // 포인트 롤백 + 카드 결제 취소 필요
                log.warn("포인트 적립 후 롤백 발생 - TransactionUniqueNo: {}, 수동 처리 필요",
                        event.getTransactionUniqueNo());

                // 실제 운영에서는 포인트 차감 로직 필요
                // 현재는 카드 결제 취소만 수행
            }

            // 2. 카드 결제 취소 처리 (로그로 대체)
            log.warn("🔄 [COMPENSATION] 카드 결제 취소 처리 시작");
            log.warn("📊 취소 대상 거래: TransactionUniqueNo = {}", event.getTransactionUniqueNo());
            log.warn("👤 고객 ID: {}", event.getCustomerId());
            log.warn("🏪 가게 ID: {}", event.getStoreId());
            log.warn("💰 취소 사유: {}", event.getReason());

            // 실제 운영에서는 여기서 외부 카드 결제 취소 API 호출
            // 현재는 학습 목적으로 로그로 대체

            // 성공적으로 취소되었다고 가정
            log.info("✅ [COMPENSATION] 카드 결제 취소 완료 (시뮬레이션)");
            log.info("📋 취소된 거래번호: {}", event.getTransactionUniqueNo());

            return true; // 항상 성공으로 처리

        } catch (Exception e) {
            log.error("🚨 [COMPENSATION] 카드 결제 취소 처리 중 예외 발생 - TransactionUniqueNo: {}, Error: {}",
                    event.getTransactionUniqueNo(), e.getMessage());
            return false;
        }
    }

    private void sendToDeadLetterQueue(PaymentRollbackEvent event, String errorMessage) {
        try {
            // Dead Letter Queue로 이벤트 전송
            PaymentRollbackDLQEvent dlqEvent = PaymentRollbackDLQEvent.builder()
                    .originalEvent(event)
                    .errorMessage(errorMessage)
                    .retryCount(1)
                    .build();

            kafkaTemplate.send("payment-saga-dlq", dlqEvent);

            log.error("보상 트랜잭션 실패 이벤트를 DLQ로 전송 - TransactionUniqueNo: {}, Error: {}",
                    event.getTransactionUniqueNo(), errorMessage);

        } catch (Exception e) {
            log.error("DLQ 전송 실패 - TransactionUniqueNo: {}, Error: {}",
                    event.getTransactionUniqueNo(), e.getMessage());
        }
    }

}