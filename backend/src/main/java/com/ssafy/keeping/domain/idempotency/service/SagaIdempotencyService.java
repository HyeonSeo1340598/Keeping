package com.ssafy.keeping.domain.idempotency.service;

import com.ssafy.keeping.domain.idempotency.model.SagaEventLog;
import com.ssafy.keeping.domain.idempotency.model.SagaInstance;
import com.ssafy.keeping.domain.idempotency.repository.SagaEventLogRepository;
import com.ssafy.keeping.domain.idempotency.repository.SagaInstanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * SAGA 패턴 전용 멱등성 서비스
 * Consumer 레벨과 SAGA 인스턴스 레벨의 멱등성 보장
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SagaIdempotencyService {

    private final SagaEventLogRepository sagaEventLogRepository;
    private final SagaInstanceRepository sagaInstanceRepository;

    /**
     * 이벤트가 이미 처리되었는지 확인
     */
    public boolean isEventProcessed(String eventId, String consumerGroup) {
        Optional<SagaEventLog> existingLog = sagaEventLogRepository
                .findByEventIdAndConsumerGroup(eventId, consumerGroup);

        if (existingLog.isPresent()) {
            SagaEventLog eventLog = existingLog.get();
            log.info("이벤트 중복 처리 방지 - EventID: {}, ConsumerGroup: {}, Status: {}",
                    eventId, consumerGroup, eventLog.getStatus());
            return eventLog.isProcessed(); // SUCCESS 또는 FAILED 상태면 처리됨
        }

        return false;
    }

    /**
     * 이벤트 처리 시작을 기록 (PROCESSING 상태)
     */
    public SagaEventLog markEventAsProcessing(String eventId, String sagaId,
                                            String consumerGroup, String eventType) {
        // 중복 확인
        Optional<SagaEventLog> existing = sagaEventLogRepository
                .findByEventIdAndConsumerGroup(eventId, consumerGroup);

        if (existing.isPresent()) {
            return existing.get();
        }

        // 새로 생성
        SagaEventLog eventLog = SagaEventLog.builder()
                .eventId(eventId)
                .sagaId(sagaId)
                .consumerGroup(consumerGroup)
                .eventType(eventType)
                .status(SagaEventLog.SagaEventStatus.PROCESSING)
                .build();

        SagaEventLog saved = sagaEventLogRepository.save(eventLog);
        log.info("이벤트 처리 시작 기록 - EventID: {}, ConsumerGroup: {}", eventId, consumerGroup);

        return saved;
    }

    /**
     * 이벤트 처리 성공을 기록
     */
    public void markEventAsSuccess(String eventId, String consumerGroup) {
        SagaEventLog eventLog = sagaEventLogRepository
                .findByEventIdAndConsumerGroup(eventId, consumerGroup)
                .orElseThrow(() -> new IllegalStateException(
                        "이벤트 로그를 찾을 수 없습니다: " + eventId + ", " + consumerGroup));

        eventLog.markAsSuccess();
        log.info("이벤트 처리 성공 기록 - EventID: {}, ConsumerGroup: {}", eventId, consumerGroup);
    }

    /**
     * 이벤트 처리 실패를 기록
     */
    public void markEventAsFailed(String eventId, String consumerGroup, String errorMessage) {
        SagaEventLog eventLog = sagaEventLogRepository
                .findByEventIdAndConsumerGroup(eventId, consumerGroup)
                .orElseThrow(() -> new IllegalStateException(
                        "이벤트 로그를 찾을 수 없습니다: " + eventId + ", " + consumerGroup));

        eventLog.markAsFailed(errorMessage);
        log.error("이벤트 처리 실패 기록 - EventID: {}, ConsumerGroup: {}, Error: {}",
                eventId, consumerGroup, errorMessage);
    }

    /**
     * SAGA 인스턴스 상태 조회
     */
    public Optional<SagaInstance> getSagaInstance(String sagaId) {
        return sagaInstanceRepository.findBySagaId(sagaId);
    }

    /**
     * SAGA 인스턴스 생성 또는 조회
     */
    public SagaInstance createOrGetSagaInstance(String sagaId, String transactionUniqueNo) {
        Optional<SagaInstance> existing = sagaInstanceRepository.findBySagaId(sagaId);

        if (existing.isPresent()) {
            return existing.get();
        }

        SagaInstance sagaInstance = SagaInstance.builder()
                .sagaId(sagaId)
                .transactionUniqueNo(transactionUniqueNo)
                .status(SagaInstance.SagaStatus.STARTED)
                .currentStep("PAYMENT_COMPLETED")
                .build();

        SagaInstance saved = sagaInstanceRepository.save(sagaInstance);
        log.info("SAGA 인스턴스 생성 - SagaID: {}, TransactionUniqueNo: {}",
                sagaId, transactionUniqueNo);

        return saved;
    }

    /**
     * SAGA 상태 업데이트
     */
    public void updateSagaStatus(String sagaId, SagaInstance.SagaStatus status, String currentStep) {
        SagaInstance sagaInstance = sagaInstanceRepository.findBySagaId(sagaId)
                .orElseThrow(() -> new IllegalStateException("SAGA 인스턴스를 찾을 수 없습니다: " + sagaId));

        sagaInstance.updateStatus(status, currentStep);
        log.info("SAGA 상태 업데이트 - SagaID: {}, Status: {}, Step: {}",
                sagaId, status, currentStep);
    }

    /**
     * SAGA 실패 처리
     */
    public void markSagaAsFailed(String sagaId, String errorMessage) {
        SagaInstance sagaInstance = sagaInstanceRepository.findBySagaId(sagaId)
                .orElseThrow(() -> new IllegalStateException("SAGA 인스턴스를 찾을 수 없습니다: " + sagaId));

        sagaInstance.markAsFailed(errorMessage);
        log.error("SAGA 실패 처리 - SagaID: {}, Error: {}", sagaId, errorMessage);
    }

    /**
     * SAGA 완료 처리
     */
    public void markSagaAsCompleted(String sagaId) {
        SagaInstance sagaInstance = sagaInstanceRepository.findBySagaId(sagaId)
                .orElseThrow(() -> new IllegalStateException("SAGA 인스턴스를 찾을 수 없습니다: " + sagaId));

        sagaInstance.markAsCompleted();
        log.info("SAGA 완료 처리 - SagaID: {}", sagaId);
    }
}