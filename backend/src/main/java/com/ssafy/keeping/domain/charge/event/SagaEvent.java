package com.ssafy.keeping.domain.charge.event;

import java.time.LocalDateTime;

/**
 * SAGA 패턴의 모든 이벤트가 구현해야 하는 기본 인터페이스
 */
public interface SagaEvent {

    /**
     * 이벤트 고유 ID (멱등성 보장용)
     */
    String getEventId();

    /**
     * SAGA 인스턴스 ID
     */
    String getSagaId();

    /**
     * 거래 고유 번호
     */
    String getTransactionUniqueNo();

    /**
     * 이벤트 발생 시간
     */
    LocalDateTime getTimestamp();

    /**
     * 이벤트 타입
     */
    String getEventType();
}