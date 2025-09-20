package com.ssafy.keeping.domain.charge.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 정산 이벤트
 * - 포인트 적립 성공 후 발행
 * - 정산 태스크 생성을 트리거함
 */
@Getter
@Builder
public class SettlementEvent implements SagaEvent {

    private final String eventId;
    private final String sagaId;
    private final String transactionUniqueNo;
    private final LocalDateTime timestamp;

    // 비즈니스 데이터
    private final Long transactionId;
    private final Long storeId;
    private final Long actualPaymentAmount;
    private final LocalDateTime settlementDueDate;

    @JsonCreator
    public SettlementEvent(
            @JsonProperty("eventId") String eventId,
            @JsonProperty("sagaId") String sagaId,
            @JsonProperty("transactionUniqueNo") String transactionUniqueNo,
            @JsonProperty("timestamp") LocalDateTime timestamp,
            @JsonProperty("transactionId") Long transactionId,
            @JsonProperty("storeId") Long storeId,
            @JsonProperty("actualPaymentAmount") Long actualPaymentAmount,
            @JsonProperty("settlementDueDate") LocalDateTime settlementDueDate) {

        this.eventId = eventId != null ? eventId : UUID.randomUUID().toString();
        this.sagaId = sagaId;
        this.transactionUniqueNo = transactionUniqueNo;
        this.timestamp = timestamp != null ? timestamp : LocalDateTime.now();
        this.transactionId = transactionId;
        this.storeId = storeId;
        this.actualPaymentAmount = actualPaymentAmount;
        this.settlementDueDate = settlementDueDate;
    }

    @Override
    public String getEventType() {
        return "SETTLEMENT";
    }

    public static SettlementEvent create(
            String sagaId,
            String transactionUniqueNo,
            Long transactionId,
            Long storeId,
            Long actualPaymentAmount,
            LocalDateTime settlementDueDate) {

        return SettlementEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .sagaId(sagaId)
                .transactionUniqueNo(transactionUniqueNo)
                .timestamp(LocalDateTime.now())
                .transactionId(transactionId)
                .storeId(storeId)
                .actualPaymentAmount(actualPaymentAmount)
                .settlementDueDate(settlementDueDate)
                .build();
    }
}