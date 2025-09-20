package com.ssafy.keeping.domain.charge.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 포인트 적립 성공 이벤트
 * - 포인트 적립 처리 완료 후 발행
 * - 알림 발송과 정산 처리를 트리거함
 */
@Getter
@Builder
public class PointAccumulationSuccessEvent implements SagaEvent {

    private final String eventId;
    private final String sagaId;
    private final String transactionUniqueNo;
    private final LocalDateTime timestamp;

    // 비즈니스 데이터
    private final Long transactionId;
    private final Long customerId;
    private final String customerName;
    private final Long storeId;
    private final String storeName;
    private final Long ownerId;
    private final Long paymentAmount;
    private final Long totalPoints;
    private final Long remainingBalance;

    @JsonCreator
    public PointAccumulationSuccessEvent(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("sagaId") String sagaId,
            @JsonProperty("transactionUniqueNo") String transactionUniqueNo,
            @JsonProperty("timestamp") LocalDateTime timestamp,
            @JsonProperty("transactionId") Long transactionId,
            @JsonProperty("customerId") Long customerId,
            @JsonProperty("customerName") String customerName,
            @JsonProperty("storeId") Long storeId,
            @JsonProperty("storeName") String storeName,
            @JsonProperty("ownerId") Long ownerId,
            @JsonProperty("paymentAmount") Long paymentAmount,
            @JsonProperty("totalPoints") Long totalPoints,
            @JsonProperty("remainingBalance") Long remainingBalance) {

        this.eventId = eventId != null ? eventId : UUID.randomUUID().toString();
        this.sagaId = sagaId;
        this.transactionUniqueNo = transactionUniqueNo;
        this.timestamp = timestamp != null ? timestamp : LocalDateTime.now();
        this.transactionId = transactionId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.storeId = storeId;
        this.storeName = storeName;
        this.ownerId = ownerId;
        this.paymentAmount = paymentAmount;
        this.totalPoints = totalPoints;
        this.remainingBalance = remainingBalance;
    }

    @Override
    public String getEventType() {
        return "POINT_ACCUMULATION_SUCCESS";
    }

    public static PointAccumulationSuccessEvent create(
            String sagaId,
            String transactionUniqueNo,
            Long transactionId,
            Long customerId,
            String customerName,
            Long storeId,
            String storeName,
            Long ownerId,
            Long paymentAmount,
            Long totalPoints,
            Long remainingBalance) {

        return PointAccumulationSuccessEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .sagaId(sagaId)
                .transactionUniqueNo(transactionUniqueNo)
                .timestamp(LocalDateTime.now())
                .transactionId(transactionId)
                .customerId(customerId)
                .customerName(customerName)
                .storeId(storeId)
                .storeName(storeName)
                .ownerId(ownerId)
                .paymentAmount(paymentAmount)
                .totalPoints(totalPoints)
                .remainingBalance(remainingBalance)
                .build();
    }
}