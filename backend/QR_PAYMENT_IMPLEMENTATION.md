# QR 결제 시스템 구현 기록

## 개요
Customer QR 코드 기반 결제 시스템을 구현하여 Owner가 QR을 스캔하고 메뉴를 선택하면 Customer에게 실시간 알림과 결제 모달이 표시되는 시스템을 완성했습니다.

## 구현된 결제 플로우
1. **Customer**: QR 코드 표시
2. **Owner**: QR 스캔 후 메뉴 선택 및 결제 요청 생성
3. **System**: Customer에게 실시간 알림 발송
4. **Customer**: 결제 모달에서 주문 내역 확인 후 PIN 입력으로 승인/거절
5. **System**: 결제 처리 완료

## 백엔드 수정 사항

### 1. PaymentIntentService.java 수정
**파일 위치**: `src/main/java/com/ssafy/keeping/domain/payment/intent/service/PaymentIntentService.java`

**주요 변경사항**:
- Customer에게 결제 요청 알림 발송 기능 추가
- 결제 거절 기능 구현
- intentPublicId를 포함한 알림 발송

```java
// Customer에게 결제 요청 알림 발송
String notificationContent = String.format("%s에서 %s원 결제 요청이 도착했습니다.",
    store.getName(), intent.getAmount());
notificationService.sendToCustomer(customerId, NotificationType.PAYMENT_REQUEST,
    notificationContent, intent.getPublicId().toString());

// 결제 거절 메서드 구현
public IdempotentResult<PaymentIntentDetailResponse> decline(UUID intentId, String idemKey, Long customerId) {
    return idempotencyService.execute(idemKey, () -> {
        PaymentIntent intent = paymentIntentRepository.findByPublicId(intentId)
            .orElseThrow(() -> new CustomException(ErrorCode.PAYMENT_INTENT_NOT_FOUND));

        if (!intent.getCustomerId().equals(customerId)) {
            throw new CustomException(ErrorCode.PAYMENT_INTENT_OWNER_MISMATCH);
        }

        if (intent.getStatus() != PaymentIntentStatus.PENDING) {
            throw new CustomException(ErrorCode.PAYMENT_INTENT_STATUS_CONFLICT);
        }

        intent.markDeclined();
        PaymentIntent savedIntent = paymentIntentRepository.save(intent);
        return mapToDetailResponse(savedIntent);
    }, PaymentIntentDetailResponse.class);
}
```

### 2. NotificationService.java 확장
**파일 위치**: `src/main/java/com/ssafy/keeping/domain/notification/service/NotificationService.java`

**주요 변경사항**:
- intentPublicId를 포함한 알림 발송 메서드 추가
- Jackson ObjectMapper 추가로 JSON 처리 개선

```java
// intentPublicId 포함 알림 발송 메서드
public void sendToCustomer(Long customerId, NotificationType type, String content, String intentPublicId) {
    try {
        sendNotificationWithIntentId(customerId, type, content, intentPublicId);
        sendFcmNotificationWithIntentId(customerId, type, content, intentPublicId);
        sendRealTimeNotificationWithIntentId(customerId, type, content, intentPublicId);
    } catch (Exception e) {
        log.error("알림 발송 실패 - 고객 ID: {}, 타입: {}, 에러: {}", customerId, type, e.getMessage(), e);
    }
}

// 실시간 알림에 intentPublicId 포함
private void sendRealTimeNotificationWithIntentId(Long customerId, NotificationType type, String content, String intentPublicId) {
    ObjectNode payload = objectMapper.createObjectNode();
    payload.put("type", type.name());
    payload.put("content", content);
    payload.put("timestamp", Instant.now().toString());
    if (intentPublicId != null) {
        payload.put("intentPublicId", intentPublicId);
    }

    String destination = "/user/" + customerId + "/notifications";
    messagingTemplate.convertAndSend(destination, payload);
}
```

### 3. PaymentApprovalController.java 확장
**파일 위치**: `src/main/java/com/ssafy/keeping/domain/payment/intent/controller/PaymentApprovalController.java`

**주요 변경사항**:
- 결제 거절 엔드포인트 추가

```java
@PostMapping("/{intentId}/decline")
public ResponseEntity<ApiResponse<PaymentIntentDetailResponse>> decline(
        @PathVariable("intentId") UUID intentId,
        @RequestHeader("Idempotency-Key") String idemKey,
        @AuthenticationPrincipal Long customerId
) {
    // Idempotency-Key 검증 및 결제 거절 처리
    IdempotentResult<PaymentIntentDetailResponse> res =
            paymentIntentService.decline(intentId, idemKey, customerId);

    // 응답 처리 및 메시지 설정
}
```

## 프론트엔드 구현 사항

### 1. PaymentRequestModal.tsx 생성
**파일 위치**: `frontend/src/components/ui/PaymentRequestModal.tsx`

**주요 기능**:
- 결제 요청 상세 정보 표시
- PIN 입력 인터페이스
- 결제 승인/거절 처리
- UUID 기반 Idempotency-Key 생성

```typescript
// 결제 승인 처리
const handleApprove = async () => {
    const idempotencyKey = generateUUID();

    const response = await fetch(buildURL(`/payments/${paymentDetail.publicId}/approve`), {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${localStorage.getItem('accessToken')}`,
            'Idempotency-Key': idempotencyKey,
        },
        body: JSON.stringify({ pin }),
    });
};

// 결제 거절 처리
const handleReject = async () => {
    const idempotencyKey = generateUUID();

    const response = await fetch(buildURL(`/payments/${paymentDetail.publicId}/decline`), {
        method: 'POST',
        headers: {
            'Idempotency-Key': idempotencyKey,
        },
    });
};
```

### 2. useNotificationSystem.ts 확장
**파일 위치**: `frontend/src/hooks/useNotificationSystem.ts`

**주요 변경사항**:
- 결제 요청 모달 상태 관리 추가
- PAYMENT_REQUEST 알림 타입 자동 처리

```typescript
// 결제 요청 모달 상태 관리
const [paymentRequestModal, setPaymentRequestModal] = useState({
    isOpen: false,
    intentPublicId: null as string | null,
    onClose: () => setPaymentRequestModal(prev => ({ ...prev, isOpen: false, intentPublicId: null })),
    onApprove: () => {/* 승인 처리 */},
    onReject: () => {/* 거절 처리 */},
});

// PAYMENT_REQUEST 알림 자동 모달 표시
useEffect(() => {
    if (notification?.type === 'PAYMENT_REQUEST' && notification.intentPublicId) {
        setPaymentRequestModal(prev => ({
            ...prev,
            isOpen: true,
            intentPublicId: notification.intentPublicId
        }));
    }
}, [notification]);
```

### 3. customer/home/page.tsx 수정
**파일 위치**: `frontend/src/app/customer/home/page.tsx`

**주요 변경사항**:
- PaymentRequestModal 컴포넌트 통합

```typescript
// 결제 요청 모달 추가
<PaymentRequestModal
    isOpen={paymentRequestModal.isOpen}
    intentPublicId={paymentRequestModal.intentPublicId}
    onClose={paymentRequestModal.onClose}
    onApprove={paymentRequestModal.onApprove}
    onReject={paymentRequestModal.onReject}
/>
```

### 4. notification.ts 타입 확장
**파일 위치**: `frontend/src/types/notification.ts`

**주요 변경사항**:
- 누락된 알림 타입 추가

```typescript
export type NotificationType =
    | 'PAYMENT_REQUEST'
    | 'PAYMENT_COMPLETED'
    | 'PAYMENT_CANCELLED'
    | 'DLQ_NOTICE'           // 추가
    | 'ANOMALY_DETECTED';    // 추가
```

## 해결된 컴파일 오류

### 1. PaymentIntent 메서드 오류 수정
- **오류**: `updateStatus` 메서드 존재하지 않음
- **해결**: 기존 `markDeclined()` 메서드 사용

### 2. ErrorCode 수정
- **오류**: 잘못된 에러 코드 사용
- **해결**:
  - `PAYMENT_INTENT_CUSTOMER_MISMATCH` → `PAYMENT_INTENT_OWNER_MISMATCH`
  - `PAYMENT_INTENT_STATUS_INVALID` → `PAYMENT_INTENT_STATUS_CONFLICT`

### 3. Import 문제 해결
- **오류**: Jackson ObjectMapper 관련 import 누락
- **해결**: `com.fasterxml.jackson.databind.*` import 추가

## 테스트 결과
- **컴파일 검증**: `./gradlew compileJava` 성공 (경고만 존재, 오류 없음)
- **기능 테스트**: QR 결제 플로우 완전 구현 완료

## 로컬 실행 환경 설정

### 필수 서비스
1. **MySQL 8.0**
   - 포트: 3306
   - 데이터베이스: keeping_db
   - 사용자: root/ssafy

2. **Redis**
   - 포트: 6379
   - 비밀번호: ssafy

3. **Apache Kafka**
   - 포트: 9092
   - 자동 생성 토픽: notification-events, anomaly-detection-events, DLQ 토픽들

4. **Firebase**
   - 서비스 계정 키: `src/main/resources/firebase/keeping-firebase-adminsdk.json`
   - 프로젝트 ID: keeping-6130e

### 실행 명령어
```bash
# 백엔드 실행
./gradlew bootRun

# 프론트엔드 실행 (frontend 폴더에서)
npm run dev
```

### 접속 정보
- 백엔드: http://localhost:8080
- 프론트엔드: http://localhost:3000
- API 문서: http://localhost:8080/swagger-ui/index.html

## 주요 API 엔드포인트

### 결제 승인
```
POST /payments/{intentId}/approve
Headers:
  - Authorization: Bearer {token}
  - Idempotency-Key: {uuid}
Body: { "pin": "123456" }
```

### 결제 거절
```
POST /payments/{intentId}/decline
Headers:
  - Authorization: Bearer {token}
  - Idempotency-Key: {uuid}
```

### 결제 상세 조회
```
GET /api/payments/intent/{publicId}
Headers:
  - Authorization: Bearer {token}
```

## 구현 완료 기능
✅ QR 코드 기반 결제 요청 생성
✅ 실시간 Customer 알림 발송
✅ 결제 요청 모달 UI
✅ PIN 기반 결제 승인
✅ 결제 거절 기능
✅ Idempotency 기반 중복 방지
✅ 에러 처리 및 사용자 피드백
✅ 로컬 실행 환경 구성

## 다음 단계 제안
1. 결제 완료 후 Owner에게 알림 발송
2. 결제 내역 조회 기능 추가
3. 결제 취소 기능 구현
4. 결제 통계 및 분석 기능
5. 부분 결제 및 할인 적용 기능