<<<<<<< HEAD
import { NotificationAPI, ApiResponse } from '@/types/api'
=======
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
import apiClient from './axios'

// 알림 관련 API 함수들
export const notificationApi = {
  // 읽지 않은 알림 개수 조회
  getUnreadCount: async (ownerId: number): Promise<number> => {
    try {
<<<<<<< HEAD
      const response = await apiClient.get<ApiResponse<{ unreadCount: number }>>(
        `/notifications/owner/${ownerId}/unread-count`
      )
      
=======
      const response = await apiClient.get<
        ApiResponse<{ unreadCount: number }>
      >(`/notifications/owner/${ownerId}/unread-count`)

>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
      return response.data.data.unreadCount
    } catch (error) {
      console.error('읽지 않은 알림 개수 조회 실패:', error)
      return 0 // 에러 시 0 반환
    }
  },

  // 알림 목록 조회 (페이징)
  getNotificationList: async (
<<<<<<< HEAD
    ownerId: number, 
    page: number = 0, 
    size: number = 20
  ): Promise<NotificationAPI.NotificationResponseDto[]> => {
    try {
      const response = await apiClient.get<NotificationAPI.OwnerNotificationListResponse>(
        `/notifications/owner/${ownerId}?page=${page}&size=${size}`
      )
      
      return response.data.data.content
=======
    ownerId: number,
    page: number = 0,
    size: number = 20
  ): Promise<any[]> => {
    try {
      const response = await apiClient.get<any>(
        `/notifications/owner/${ownerId}?page=${page}&size=${size}`
      )

      return response.data?.data?.content ?? []
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
    } catch (error) {
      console.error('알림 목록 조회 실패:', error)
      return []
    }
  },

  // 알림 읽음 처리
<<<<<<< HEAD
  markAsRead: async (ownerId: number, notificationId: number): Promise<boolean> => {
    try {
      await apiClient.post(`/notifications/owner/${ownerId}/mark-read/${notificationId}`)
=======
  markAsRead: async (
    ownerId: number,
    notificationId: number
  ): Promise<boolean> => {
    try {
      await apiClient.post(
        `/notifications/owner/${ownerId}/mark-read/${notificationId}`
      )
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
      return true
    } catch (error) {
      console.error('알림 읽음 처리 실패:', error)
      return false
    }
  },

  // 알림 설정 조회
<<<<<<< HEAD
  getSettings: async (ownerId: number): Promise<NotificationAPI.UserNotificationSettings | null> => {
    try {
      const response = await apiClient.get<NotificationAPI.GetSettingsResponse>(
        `/notifications/owner/${ownerId}/settings`
      )
      
      return response.data.data
=======
  getSettings: async (ownerId: number): Promise<any | null> => {
    try {
      const response = await apiClient.get<any>(
        `/notifications/owner/${ownerId}/settings`
      )

      return response.data?.data ?? null
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
    } catch (error) {
      console.error('알림 설정 조회 실패:', error)
      return null
    }
  },

  // 알림 설정 업데이트
<<<<<<< HEAD
  updateSettings: async (
    ownerId: number, 
    settings: NotificationAPI.UpdateSettingsRequest['settings']
  ): Promise<boolean> => {
    try {
      await apiClient.put(`/notifications/owner/${ownerId}/settings`, { settings })
=======
  updateSettings: async (ownerId: number, settings: any): Promise<boolean> => {
    try {
      await apiClient.put(`/notifications/owner/${ownerId}/settings`, {
        settings,
      })
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
      return true
    } catch (error) {
      console.error('알림 설정 업데이트 실패:', error)
      return false
    }
<<<<<<< HEAD
  }
=======
  },
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
}

// 편의 함수들
export const getAccessToken = (): string | null => {
  return localStorage.getItem('accessToken')
}

export const isAuthenticated = (): boolean => {
  return !!getAccessToken()
<<<<<<< HEAD
}
=======
}
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
