package com.ssafy.keeping.domain.charge.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 카드 결제 완료 이벤트
 * - 외부 API 카드 결제 성공 후 발행
 * - 포인트 적립 처리를 트리거함
 */
@Getter
@Builder
public class PaymentCompletedEvent implements SagaEvent {

    private final String eventId;
    private final String sagaId;
    private final String transactionUniqueNo;
    private final LocalDateTime timestamp;

    // 비즈니스 데이터
    private final Long customerId;
    private final Long storeId;
    private final String storeName;
    private final Long paymentAmount;
    private final Long bonusAmount;
    private final Long totalPoints;
    private final Integer bonusPercentage;

    // 카드 정보 (보상 트랜잭션용)
    private final String cardNo;
    private final String cvc;

    @JsonCreator
    public PaymentCompletedEvent(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("sagaId") String sagaId,
            @JsonProperty("transactionUniqueNo") String transactionUniqueNo,
            @JsonProperty("timestamp") LocalDateTime timestamp,
            @JsonProperty("customerId") Long customerId,
            @JsonProperty("storeId") Long storeId,
            @JsonProperty("storeName") String storeName,
            @JsonProperty("paymentAmount") Long paymentAmount,
            @JsonProperty("bonusAmount") Long bonusAmount,
            @JsonProperty("totalPoints") Long totalPoints,
            @JsonProperty("bonusPercentage") Integer bonusPercentage,
            @JsonProperty("cardNo") String cardNo,
            @JsonProperty("cvc") String cvc) {

        this.eventId = eventId != null ? eventId : UUID.randomUUID().toString();
        this.sagaId = sagaId != null ? sagaId : UUID.randomUUID().toString();
        this.transactionUniqueNo = transactionUniqueNo;
        this.timestamp = timestamp != null ? timestamp : LocalDateTime.now();
        this.customerId = customerId;
        this.storeId = storeId;
        this.storeName = storeName;
        this.paymentAmount = paymentAmount;
        this.bonusAmount = bonusAmount;
        this.totalPoints = totalPoints;
        this.bonusPercentage = bonusPercentage;
        this.cardNo = cardNo;
        this.cvc = cvc;
    }

    @Override
    public String getEventType() {
        return "PAYMENT_COMPLETED";
    }

    public static PaymentCompletedEvent create(
            String transactionUniqueNo,
            String sagaId,
            Long customerId,
            Long storeId,
            String storeName,
            Long paymentAmount,
            Long bonusAmount,
            Long totalPoints,
            Integer bonusPercentage,
            String cardNo,
            String cvc) {

        return PaymentCompletedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .sagaId(sagaId)
                .transactionUniqueNo(transactionUniqueNo)
                .timestamp(LocalDateTime.now())
                .customerId(customerId)
                .storeId(storeId)
                .storeName(storeName)
                .paymentAmount(paymentAmount)
                .bonusAmount(bonusAmount)
                .totalPoints(totalPoints)
                .bonusPercentage(bonusPercentage)
                .cardNo(cardNo)
                .cvc(cvc)
                .build();
    }
}