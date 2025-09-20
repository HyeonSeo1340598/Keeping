package com.ssafy.keeping.domain.charge.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 결제 롤백 이벤트
 * - 포인트 적립 실패 시 발행
 * - 카드 결제 취소를 트리거함
 */
@Getter
@Builder
public class PaymentRollbackEvent implements SagaEvent {

    private final String eventId;
    private final String sagaId;
    private final String transactionUniqueNo;
    private final LocalDateTime timestamp;

    // 비즈니스 데이터
    private final Long customerId;
    private final Long storeId;
    private final String reason;
    private final String failedStep;
    private final String errorMessage;

    @JsonCreator
    public PaymentRollbackEvent(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("sagaId") String sagaId,
            @JsonProperty("transactionUniqueNo") String transactionUniqueNo,
            @JsonProperty("timestamp") LocalDateTime timestamp,
            @JsonProperty("customerId") Long customerId,
            @JsonProperty("storeId") Long storeId,
            @JsonProperty("reason") String reason,
            @JsonProperty("failedStep") String failedStep,
            @JsonProperty("errorMessage") String errorMessage) {

        this.eventId = eventId != null ? eventId : UUID.randomUUID().toString();
        this.sagaId = sagaId;
        this.transactionUniqueNo = transactionUniqueNo;
        this.timestamp = timestamp != null ? timestamp : LocalDateTime.now();
        this.customerId = customerId;
        this.storeId = storeId;
        this.reason = reason;
        this.failedStep = failedStep;
        this.errorMessage = errorMessage;
    }

    @Override
    public String getEventType() {
        return "PAYMENT_ROLLBACK";
    }

    public static PaymentRollbackEvent create(
            String sagaId,
            String transactionUniqueNo,
            Long customerId,
            Long storeId,
            String reason,
            String failedStep,
            String errorMessage) {

        return PaymentRollbackEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .sagaId(sagaId)
                .transactionUniqueNo(transactionUniqueNo)
                .timestamp(LocalDateTime.now())
                .customerId(customerId)
                .storeId(storeId)
                .reason(reason)
                .failedStep(failedStep)
                .errorMessage(errorMessage)
                .build();
    }
}