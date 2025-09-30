// 점주(Owner) 알림 타입
export type OwnerNotificationType =
  | 'POINT_CHARGE' // 포인트 충전
  | 'PERSONAL_POINT_USE' // 개인 포인트 사용
  | 'GROUP_POINT_USE' // 모임 포인트 사용
  | 'POINT_CANCELED' // 포인트 사용 취소
  | 'PAYMENT_CANCELED' // 결제 취소

// 고객(Customer) 알림 타입
export type CustomerNotificationType =
  | 'PAYMENT_REQUEST' // 포인트 결제 요청
  | 'GROUP_JOIN_REQUEST' // 모임 가입 요청
  | 'GROUP_JOIN_ACCEPTED' // 모임 가입 승인
  | 'GROUP_JOIN_REJECTED' // 모임 가입 거절
  | 'GROUP_JOINED' // 모임 참여 완료
  | 'GROUP_LEADER_CHANGED' // 모임 리더 변경
  | 'MEMBER_EXPELLED' // 모임원 내보내기
  | 'GROUP_POINT_SHARED' // 모임 지갑에 포인트 공유
  | 'GROUP_LEFT' // 모임 나가기
  | 'GROUP_DISBANDED' // 모임해체

// 공통 타입 (기본/일반 알림)
export type CommonNotificationType = 'GENERAL'

export type NotificationType =
  | OwnerNotificationType
  | CustomerNotificationType
  | CommonNotificationType

// 알림 카테고리 정의
export type NotificationCategory = 'payment' | 'group' | 'point' | 'order'

// 주문 아이템 타입
export interface OrderItem {
  name: string
  quantity: number
  price: number
}

// 알림 데이터 상세 정보 타입
export interface NotificationPayload {
  intentId?: string
  intentPublicId?: string
  customerName?: string
  amount?: number
  storeName?: string
  storeId?: number
  items?: OrderItem[]
}

export interface NotificationData {
  id: number
  type: NotificationType
  title: string
  message: string
  timestamp: string
  isRead: boolean
  data?: NotificationPayload
}

// 알림 타입별 카테고리 매핑
export const getNotificationCategory = (
  type: NotificationType
): NotificationCategory => {
  // 결제/정산 관련
  if (['PAYMENT_REQUEST', 'PAYMENT_CANCELED'].includes(type as any)) {
    return 'payment'
  }
  // 포인트 관련
  if (
    ['POINT_CHARGE', 'PERSONAL_POINT_USE', 'POINT_CANCELED'].includes(
      type as any
    )
  ) {
    return 'point'
  }
  // 그룹/모임 관련 (그 외 기본)
  return 'group'
}

// 알림 타입별 제목 매핑
export const getNotificationTitle = (type: NotificationType): string => {
  switch (type) {
    // Owner 알림
    case 'POINT_CHARGE':
      return '포인트 충전'
    case 'PERSONAL_POINT_USE':
      return '개인 포인트 사용'
    case 'GROUP_POINT_USE':
      return '모임 포인트 사용'
    case 'POINT_CANCELED':
      return '포인트 사용 취소'
    case 'PAYMENT_CANCELED':
      return '결제 취소'

    // Customer 알림
    case 'PAYMENT_REQUEST':
      return '포인트 결제 요청'
    case 'GROUP_JOIN_REQUEST':
      return '모임 가입 요청'
    case 'GROUP_JOIN_ACCEPTED':
      return '모임 가입 승인'
    case 'GROUP_JOIN_REJECTED':
      return '모임 가입 거절'
    case 'GROUP_JOINED':
      return '모임 참여 완료'
    case 'GROUP_LEADER_CHANGED':
      return '모임 리더 변경'
    case 'MEMBER_EXPELLED':
      return '모임원 내보내기'
    case 'GROUP_POINT_SHARED':
      return '모임 지갑에 포인트 공유'
    case 'GROUP_LEFT':
      return '모임 나가기'
    case 'GROUP_DISBANDED':
      return '모임 해체'

    case 'GENERAL':
      return '알림'

    default:
      return '알림'
  }
}

// 알림 타입별 아이콘 매핑
export const getNotificationIcon = (type: NotificationType): string => {
  switch (type) {
    // Owner 포인트 관련
    case 'POINT_CHARGE':
    case 'PERSONAL_POINT_USE':
    case 'POINT_CANCELED':
      return '💰'

    // Owner 결제 관련
    case 'PAYMENT_CANCELED':
      return '💳'

    // Owner 그룹 관련
    case 'GROUP_POINT_USE':
      return '👥'

    // Customer 결제 관련
    case 'PAYMENT_REQUEST':
      return '💳'

    // Customer 그룹 관련
    case 'GROUP_JOIN_REQUEST':
    case 'GROUP_JOIN_ACCEPTED':
    case 'GROUP_JOIN_REJECTED':
    case 'GROUP_JOINED':
    case 'GROUP_LEADER_CHANGED':
    case 'MEMBER_EXPELLED':
    case 'GROUP_POINT_SHARED':
    case 'GROUP_LEFT':
    case 'GROUP_DISBANDED':
      return '👥'

    default:
      return '🔔'
  }
}
