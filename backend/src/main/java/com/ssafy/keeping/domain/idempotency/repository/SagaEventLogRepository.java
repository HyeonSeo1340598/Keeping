package com.ssafy.keeping.domain.idempotency.repository;

import com.ssafy.keeping.domain.idempotency.model.SagaEventLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SagaEventLogRepository extends JpaRepository<SagaEventLog, Long> {

    /**
     * 이벤트 ID와 Consumer Group으로 처리 로그 조회
     */
    Optional<SagaEventLog> findByEventIdAndConsumerGroup(String eventId, String consumerGroup);

    /**
     * 특정 SAGA의 모든 이벤트 로그 조회
     */
    java.util.List<SagaEventLog> findBySagaIdOrderByCreatedAtAsc(String sagaId);

    /**
     * 실패한 이벤트들 조회
     */
    java.util.List<SagaEventLog> findByStatusOrderByCreatedAtDesc(SagaEventLog.SagaEventStatus status);
}