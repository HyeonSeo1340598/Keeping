package com.ssafy.keeping.domain.idempotency.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * SAGA 이벤트 처리 로그
 * Consumer 레벨 멱등성 보장을 위한 엔티티
 */
@Entity
@Table(name = "saga_event_log",
       uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "consumer_group"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SagaEventLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String eventId;

    @Column(nullable = false, length = 255)
    private String sagaId;

    @Column(nullable = false, length = 100)
    private String consumerGroup;

    @Column(nullable = false, length = 100)
    private String eventType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SagaEventStatus status;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    @Column
    private LocalDateTime processedAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public SagaEventLog(String eventId, String sagaId, String consumerGroup,
                       String eventType, SagaEventStatus status, String errorMessage) {
        this.eventId = eventId;
        this.sagaId = sagaId;
        this.consumerGroup = consumerGroup;
        this.eventType = eventType;
        this.status = status != null ? status : SagaEventStatus.PROCESSING;
        this.errorMessage = errorMessage;
    }

    public void markAsProcessing() {
        this.status = SagaEventStatus.PROCESSING;
    }

    public void markAsSuccess() {
        this.status = SagaEventStatus.SUCCESS;
        this.processedAt = LocalDateTime.now();
    }

    public void markAsFailed(String errorMessage) {
        this.status = SagaEventStatus.FAILED;
        this.errorMessage = errorMessage;
        this.processedAt = LocalDateTime.now();
    }

    public boolean isProcessed() {
        return status == SagaEventStatus.SUCCESS || status == SagaEventStatus.FAILED;
    }

    public enum SagaEventStatus {
        PROCESSING, SUCCESS, FAILED
    }
}