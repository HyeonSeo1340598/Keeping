package com.ssafy.keeping.domain.charge.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Dead Letter Queue Consumer
 * - 처리에 실패한 이벤트들을 모니터링하고 수동 처리를 위한 알림 발송
 * - 운영자가 개입해야 하는 케이스들을 관리
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DeadLetterQueueConsumer {

    @KafkaListener(topics = "payment-saga-dlq", groupId = "keeping-payment-group")
    public void handleDeadLetterQueue(@Payload Object payload,
                                    @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                    @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                                    @Header(KafkaHeaders.OFFSET) long offset,
                                    Acknowledgment acknowledgment) {

        log.error("DLQ 메시지 수신 - Topic: {}, Partition: {}, Offset: {}, Payload: {}",
                topic, partition, offset, payload.toString());

        try {
            // DLQ 메시지 처리 로직
            processDLQMessage(payload);

            // 운영자 알림 (실제 구현에서는 Slack, 이메일 등으로 알림)
            sendOperatorAlert(payload);

        } catch (Exception e) {
            log.error("DLQ 메시지 처리 실패 - Error: {}", e.getMessage(), e);
        }

        acknowledgment.acknowledge();
    }

    private void processDLQMessage(Object payload) {
        // DLQ 메시지 분석 및 분류
        log.error("수동 처리 필요한 이벤트: {}", payload);

        // 실제 구현에서는 다음과 같은 처리 가능:
        // 1. 데이터베이스에 DLQ 로그 저장
        // 2. 재시도 가능한 케이스 분류
        // 3. 수동 처리 대기열에 추가
        // 4. 운영 대시보드에 표시
    }

    private void sendOperatorAlert(Object payload) {
        // 운영자 알림 발송
        log.error("🚨 운영자 개입 필요 - SAGA 패턴 실패 케이스 발생");
        log.error("📄 실패 이벤트 내용: {}", payload);
        log.error("🔧 수동 처리 또는 시스템 점검이 필요합니다.");

        // 실제 구현에서는:
        // - Slack 알림
        // - 이메일 발송
        // - 모니터링 시스템 알람
        // - 운영 대시보드 알림
    }
}