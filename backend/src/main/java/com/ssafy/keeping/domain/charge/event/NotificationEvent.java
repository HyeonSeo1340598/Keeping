package com.ssafy.keeping.domain.charge.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 알림 발송 이벤트
 * - 포인트 적립 성공 후 발행
 * - 점주에게 알림 발송을 트리거함
 */
@Getter
@Builder
public class NotificationEvent implements SagaEvent {

    private final String eventId;
    private final String sagaId;
    private final String transactionUniqueNo;
    private final LocalDateTime timestamp;

    // 비즈니스 데이터
    private final Long ownerId;
    private final String customerName;
    private final Long paymentAmount;
    private final Long totalPoints;
    private final String storeName;
    private final String notificationType;

    @JsonCreator
    public NotificationEvent(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("sagaId") String sagaId,
            @JsonProperty("transactionUniqueNo") String transactionUniqueNo,
            @JsonProperty("timestamp") LocalDateTime timestamp,
            @JsonProperty("ownerId") Long ownerId,
            @JsonProperty("customerName") String customerName,
            @JsonProperty("paymentAmount") Long paymentAmount,
            @JsonProperty("totalPoints") Long totalPoints,
            @JsonProperty("storeName") String storeName,
            @JsonProperty("notificationType") String notificationType) {

        this.eventId = eventId != null ? eventId : UUID.randomUUID().toString();
        this.sagaId = sagaId;
        this.transactionUniqueNo = transactionUniqueNo;
        this.timestamp = timestamp != null ? timestamp : LocalDateTime.now();
        this.ownerId = ownerId;
        this.customerName = customerName;
        this.paymentAmount = paymentAmount;
        this.totalPoints = totalPoints;
        this.storeName = storeName;
        this.notificationType = notificationType;
    }

    @Override
    public String getEventType() {
        return "NOTIFICATION";
    }

    public static NotificationEvent create(
            String sagaId,
            String transactionUniqueNo,
            Long ownerId,
            String customerName,
            Long paymentAmount,
            Long totalPoints,
            String storeName) {

        return NotificationEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .sagaId(sagaId)
                .transactionUniqueNo(transactionUniqueNo)
                .timestamp(LocalDateTime.now())
                .ownerId(ownerId)
                .customerName(customerName)
                .paymentAmount(paymentAmount)
                .totalPoints(totalPoints)
                .storeName(storeName)
                .notificationType("POINT_CHARGE")
                .build();
    }
}