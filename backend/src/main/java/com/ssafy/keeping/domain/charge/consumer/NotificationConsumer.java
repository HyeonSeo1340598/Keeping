package com.ssafy.keeping.domain.charge.consumer;

import com.ssafy.keeping.domain.charge.event.PointAccumulationSuccessEvent;
import com.ssafy.keeping.domain.idempotency.service.SagaIdempotencyService;
import com.ssafy.keeping.domain.notification.entity.NotificationType;
import com.ssafy.keeping.domain.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

/**
 * 알림 발송 Consumer
 * - PointAccumulationSuccessEvent를 받아서 점주에게 알림 발송
 * - 실패해도 전체 SAGA를 롤백하지 않음 (비즈니스 룰)
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final SagaIdempotencyService sagaIdempotencyService;
    private final NotificationService notificationService;

    private static final String CONSUMER_GROUP = "notification-consumer";

    @KafkaListener(topics = "point-accumulation-success", groupId = "keeping-payment-group")
    public void handlePointAccumulationSuccess(PointAccumulationSuccessEvent event, Acknowledgment acknowledgment) {
        log.info("알림 발송 처리 시작 - EventId: {}, SagaId: {}, OwnerId: {}",
                event.getEventId(), event.getSagaId(), event.getOwnerId());

        // 멱등성 검사
        if (sagaIdempotencyService.isEventProcessed(event.getEventId(), CONSUMER_GROUP)) {
            log.info("이미 처리된 알림 이벤트 - EventId: {}", event.getEventId());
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
            // 알림 발송
            String notificationContent = String.format(
                    "%s님이 %s에서 %,d원을 결제했습니다 (포인트: %,d)",
                    event.getCustomerName(),
                    event.getStoreName(),
                    event.getPaymentAmount(),
                    event.getTotalPoints()
            );

            notificationService.sendToOwner(
                    event.getOwnerId(),
                    NotificationType.POINT_CHARGE,
                    notificationContent
            );

            // SAGA 상태 업데이트
            sagaIdempotencyService.updateSagaStatus(
                    event.getSagaId(),
                    com.ssafy.keeping.domain.idempotency.model.SagaInstance.SagaStatus.NOTIFICATION_SENT,
                    "NOTIFICATION_SENT"
            );

            // 이벤트 처리 성공 기록
            sagaIdempotencyService.markEventAsSuccess(event.getEventId(), CONSUMER_GROUP);

            log.info("알림 발송 성공 - OwnerId: {}, CustomerName: {}, PaymentAmount: {}",
                    event.getOwnerId(), event.getCustomerName(), event.getPaymentAmount());

        } catch (Exception e) {
            log.warn("알림 발송 실패 - EventId: {}, OwnerId: {}, Error: {}",
                    event.getEventId(), event.getOwnerId(), e.getMessage());

            // 알림 실패는 전체 SAGA를 롤백하지 않음 (비즈니스 룰)
            // 실패 기록만 남기고 계속 진행
            sagaIdempotencyService.markEventAsFailed(event.getEventId(), CONSUMER_GROUP, e.getMessage());
        }

        acknowledgment.acknowledge();
    }
}