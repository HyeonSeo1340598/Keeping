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
 * SAGA 인스턴스 상태 관리
 * 전체 SAGA 프로세스의 진행 상황을 추적
 */
@Entity
@Table(name = "saga_instance")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SagaInstance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String sagaId;

    @Column(nullable = false, length = 255)
    private String transactionUniqueNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SagaStatus status;

    @Column(nullable = false, length = 100)
    private String currentStep;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public SagaInstance(String sagaId, String transactionUniqueNo,
                       SagaStatus status, String currentStep) {
        this.sagaId = sagaId;
        this.transactionUniqueNo = transactionUniqueNo;
        this.status = status != null ? status : SagaStatus.STARTED;
        this.currentStep = currentStep != null ? currentStep : "PAYMENT_COMPLETED";
    }

    public void updateStatus(SagaStatus status, String currentStep) {
        this.status = status;
        this.currentStep = currentStep;
    }

    public void markAsFailed(String errorMessage) {
        this.status = SagaStatus.FAILED;
        this.errorMessage = errorMessage;
    }

    public void markAsCompleted() {
        this.status = SagaStatus.COMPLETED;
        this.currentStep = "COMPLETED";
    }

    public boolean isCompleted() {
        return status == SagaStatus.COMPLETED;
    }

    public boolean isFailed() {
        return status == SagaStatus.FAILED;
    }

    public enum SagaStatus {
        STARTED,                    // SAGA 시작
        POINT_ACCUMULATION_SUCCESS, // 포인트 적립 성공
        NOTIFICATION_SENT,          // 알림 발송 완료
        SETTLEMENT_SCHEDULED,       // 정산 등록 완료
        COMPLETED,                  // 전체 완료
        FAILED,                     // 실패
        COMPENSATING               // 보상 트랜잭션 진행 중
    }
}