package com.ssafy.keeping.domain.charge.consumer;

import com.ssafy.keeping.domain.charge.event.PointAccumulationSuccessEvent;
import com.ssafy.keeping.domain.idempotency.service.SagaIdempotencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

/**
 * 정산 Consumer
 * - PointAccumulationSuccessEvent를 받아서 정산 관련 처리
 * - 실제로는 SettlementTask가 이미 PointAccumulationConsumer에서 생성되므로
 *   추가적인 정산 로직이나 통계 업데이트 등을 수행
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SettlementConsumer {

    private final SagaIdempotencyService sagaIdempotencyService;

    private static final String CONSUMER_GROUP = "settlement-consumer";

    @KafkaListener(topics = "point-accumulation-success", groupId = "keeping-payment-group")
    public void handlePointAccumulationSuccess(PointAccumulationSuccessEvent event, Acknowledgment acknowledgment) {
        log.info("정산 처리 시작 - EventId: {}, SagaId: {}, TransactionId: {}",
                event.getEventId(), event.getSagaId(), event.getTransactionId());

        // 멱등성 검사
        if (sagaIdempotencyService.isEventProcessed(event.getEventId(), CONSUMER_GROUP)) {
            log.info("이미 처리된 정산 이벤트 - EventId: {}", event.getEventId());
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
            // 정산 관련 추가 처리 (예: 통계 업데이트, 정산 스케줄링 등)
            processSettlementRelatedTasks(event);

            // SAGA 상태 업데이트
            sagaIdempotencyService.updateSagaStatus(
                    event.getSagaId(),
                    com.ssafy.keeping.domain.idempotency.model.SagaInstance.SagaStatus.SETTLEMENT_SCHEDULED,
                    "SETTLEMENT_SCHEDULED"
            );

            // 모든 단계 완료 확인 후 SAGA 완료 처리
            markSagaAsCompletedIfAllStepsFinished(event.getSagaId());

            // 이벤트 처리 성공 기록
            sagaIdempotencyService.markEventAsSuccess(event.getEventId(), CONSUMER_GROUP);

            log.info("정산 처리 완료 - TransactionId: {}, StoreId: {}, Amount: {}",
                    event.getTransactionId(), event.getStoreId(), event.getPaymentAmount());

        } catch (Exception e) {
            log.error("정산 처리 실패 - EventId: {}, Error: {}", event.getEventId(), e.getMessage(), e);

            // 정산 실패는 롤백하지 않을 수도 있음 (비즈니스 룰에 따라)
            sagaIdempotencyService.markEventAsFailed(event.getEventId(), CONSUMER_GROUP, e.getMessage());
        }

        acknowledgment.acknowledge();
    }

    private void processSettlementRelatedTasks(PointAccumulationSuccessEvent event) {
        // 정산 관련 추가 로직 구현
        // 예: 일별/월별 정산 통계 업데이트, 정산 배치 작업 스케줄링 등

        log.info("정산 관련 작업 수행 - StoreId: {}, PaymentAmount: {}, TransactionId: {}",
                event.getStoreId(), event.getPaymentAmount(), event.getTransactionId());

        // 여기에 실제 정산 로직 구현
        // 예시: 가게별 일일 매출 집계, 수수료 계산 등
    }

    private void markSagaAsCompletedIfAllStepsFinished(String sagaId) {
        // 실제 구현에서는 모든 Consumer가 완료되었는지 확인하는 로직 필요
        // 현재는 단순히 완료 처리
        try {
            sagaIdempotencyService.markSagaAsCompleted(sagaId);
            log.info("SAGA 완료 처리 - SagaId: {}", sagaId);
        } catch (Exception e) {
            log.warn("SAGA 완료 처리 실패 - SagaId: {}, Error: {}", sagaId, e.getMessage());
        }
    }
}