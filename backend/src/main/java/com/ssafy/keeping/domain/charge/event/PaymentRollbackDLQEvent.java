package com.ssafy.keeping.domain.charge.event;

import lombok.*;

import java.time.LocalDateTime;

/**
 * 보상 트랜잭션 실패 시 DLQ로 전송되는 이벤트
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)  // Jackson 역직렬화용
@AllArgsConstructor
@Builder
public class PaymentRollbackDLQEvent {

    private PaymentRollbackEvent originalEvent;
    private String errorMessage;
    private int retryCount;

    @Builder.Default
    private LocalDateTime failedAt = LocalDateTime.now();
}