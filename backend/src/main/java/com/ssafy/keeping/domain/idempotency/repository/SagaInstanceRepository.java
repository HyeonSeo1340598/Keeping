package com.ssafy.keeping.domain.idempotency.repository;

import com.ssafy.keeping.domain.idempotency.model.SagaInstance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SagaInstanceRepository extends JpaRepository<SagaInstance, Long> {

    /**
     * SAGA ID로 인스턴스 조회
     */
    Optional<SagaInstance> findBySagaId(String sagaId);

    /**
     * 거래 고유번호로 SAGA 인스턴스 조회
     */
    Optional<SagaInstance> findByTransactionUniqueNo(String transactionUniqueNo);

    /**
     * 특정 상태의 SAGA 인스턴스들 조회
     */
    java.util.List<SagaInstance> findByStatusOrderByCreatedAtDesc(SagaInstance.SagaStatus status);
}