<<<<<<< HEAD
import { StoreAPI, ApiResponse } from '@/types/api'
import { apiConfig } from './config'
import apiClient from './axios'
=======
import apiClient from './axios'
import { apiConfig } from './config'
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a

export interface StoreRequestDto {
  name: string
  description: string
  address: string
  phone: string
  category: string
  images?: File[]
}

// 매장 관련 API 함수들
export const storeApi = {
  // 점주의 매장 목록 조회
<<<<<<< HEAD
  getOwnerStores: async (ownerId: number): Promise<StoreAPI.StoreResponseDto[]> => {
    try {
      const response = await apiClient.get<StoreAPI.OwnerStoresResponse>(
        `/owners/stores?ownerId=${ownerId}`
      )
      
      return response.data.data
=======
  getOwnerStores: async (ownerId: number): Promise<any[]> => {
    try {
      const response = await apiClient.get<any>(
        `/owners/stores?ownerId=${ownerId}`
      )

      return response.data?.data ?? []
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
    } catch (error) {
      console.error('매장 목록 조회 실패:', error)
      return []
    }
  },

  // 매장 등록
<<<<<<< HEAD
  registerStore: async (storeData: StoreRequestDto): Promise<StoreAPI.StoreResponseDto | null> => {
    try {
      const formData = new FormData()
      
=======
  registerStore: async (storeData: StoreRequestDto): Promise<any | null> => {
    try {
      const formData = new FormData()

>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
      // 기본 정보 추가
      formData.append('name', storeData.name)
      formData.append('description', storeData.description)
      formData.append('address', storeData.address)
      formData.append('phone', storeData.phone)
      formData.append('category', storeData.category)

      // 이미지 파일들 추가
      if (storeData.images) {
        storeData.images.forEach((image, index) => {
          formData.append('images', image)
        })
      }

<<<<<<< HEAD
      const response = await apiClient.post<StoreAPI.StoreRegisterResponse>(
        '/owners/stores',
        formData,
        {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        }
      )

      return response.data.data
=======
      const response = await apiClient.post<any>('/owners/stores', formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      })

      return response.data?.data ?? null
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
    } catch (error) {
      console.error('매장 등록 실패:', error)
      return null
    }
  },

  // 매출 캘린더 조회
  getSalesCalendar: async (
<<<<<<< HEAD
    storeId: number, 
    year: number, 
    month: number
  ): Promise<StoreAPI.SalesData[]> => {
    try {
      const response = await apiClient.get<StoreAPI.SalesCalendarResponse>(
        `/owners/stores/${storeId}/sales/calendar?year=${year}&month=${month}`
      )
      
      return response.data.data
=======
    storeId: number,
    year: number,
    month: number
  ): Promise<any[]> => {
    try {
      const response = await apiClient.get<any>(
        `/owners/stores/${storeId}/sales/calendar?year=${year}&month=${month}`
      )

      return response.data?.data ?? []
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
    } catch (error) {
      console.error('매출 캘린더 조회 실패:', error)
      return []
    }
<<<<<<< HEAD
  }
=======
  },
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
}

export interface StoreEditRequestDto {
  name?: string
  description?: string
  address?: string
  phone?: string
  category?: string
  images?: File[]
}

export interface StoreResponseDto {
  id: number
  name: string
  description: string
  address: string
  phone: string
  category: string
  imageUrls: string[]
  ownerId: number
  createdAt: string
  updatedAt: string
}

export interface StorePublicDto {
  id: number
  name: string
  description: string
  address: string
  phone: string
  category: string
  imageUrls: string[]
  createdAt: string
  updatedAt: string
}

<<<<<<< HEAD

// 가게 등록
export const createStore = async (storeData: StoreRequestDto): Promise<ApiResponse<StoreResponseDto>> => {
=======
// 가게 등록
export const createStore = async (
  storeData: StoreRequestDto
): Promise<ApiResponse<StoreResponseDto>> => {
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
  try {
    const formData = new FormData()
    formData.append('name', storeData.name)
    formData.append('description', storeData.description)
    formData.append('address', storeData.address)
    formData.append('phone', storeData.phone)
    formData.append('category', storeData.category)
<<<<<<< HEAD
    
=======

>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
    if (storeData.images && storeData.images.length > 0) {
      storeData.images.forEach((image, index) => {
        formData.append('images', image)
      })
    }

    const response = await fetch(`${apiConfig.baseURL}/stores`, {
      method: 'POST',
      body: formData,
      headers: {
<<<<<<< HEAD
        'Authorization': `Bearer ${localStorage.getItem('accessToken')}`
      }
=======
        Authorization: `Bearer ${localStorage.getItem('accessToken')}`,
      },
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
    })

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    const result = await response.json()
    return result
  } catch (error) {
    console.error('가게 등록 실패:', error)
    throw error
  }
}

// 가게 수정
export const editStore = async (
  storeId: number,
  storeData: StoreEditRequestDto
): Promise<ApiResponse<StoreResponseDto>> => {
  try {
    const formData = new FormData()
<<<<<<< HEAD
    
    if (storeData.name) formData.append('name', storeData.name)
    if (storeData.description) formData.append('description', storeData.description)
    if (storeData.address) formData.append('address', storeData.address)
    if (storeData.phone) formData.append('phone', storeData.phone)
    if (storeData.category) formData.append('category', storeData.category)
    
=======

    if (storeData.name) formData.append('name', storeData.name)
    if (storeData.description)
      formData.append('description', storeData.description)
    if (storeData.address) formData.append('address', storeData.address)
    if (storeData.phone) formData.append('phone', storeData.phone)
    if (storeData.category) formData.append('category', storeData.category)

>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
    if (storeData.images && storeData.images.length > 0) {
      storeData.images.forEach((image, index) => {
        formData.append('images', image)
      })
    }

    const response = await fetch(`${apiConfig.baseURL}/stores/${storeId}`, {
      method: 'PATCH',
      body: formData,
      headers: {
<<<<<<< HEAD
        'Authorization': `Bearer ${localStorage.getItem('accessToken')}`
      }
=======
        Authorization: `Bearer ${localStorage.getItem('accessToken')}`,
      },
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
    })

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    const result = await response.json()
    return result
  } catch (error) {
    console.error('가게 수정 실패:', error)
    throw error
  }
}

// 가게 삭제
<<<<<<< HEAD
export const deleteStore = async (storeId: number): Promise<ApiResponse<StoreResponseDto>> => {
=======
export const deleteStore = async (
  storeId: number
): Promise<ApiResponse<StoreResponseDto>> => {
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
  try {
    const response = await fetch(`${apiConfig.baseURL}/stores/${storeId}`, {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json',
<<<<<<< HEAD
        'Authorization': `Bearer ${localStorage.getItem('accessToken')}`
      }
=======
        Authorization: `Bearer ${localStorage.getItem('accessToken')}`,
      },
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
    })

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    const result = await response.json()
    return result
  } catch (error) {
    console.error('가게 삭제 실패:', error)
    throw error
  }
}

// 전체 가게 조회 (공개용)
<<<<<<< HEAD
export const getAllStores = async (): Promise<ApiResponse<StorePublicDto[]>> => {
=======
export const getAllStores = async (): Promise<
  ApiResponse<StorePublicDto[]>
> => {
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
  try {
    const response = await fetch(`${apiConfig.baseURL}/stores`, {
      method: 'GET',
      headers: {
<<<<<<< HEAD
        'Content-Type': 'application/json'
      }
=======
        'Content-Type': 'application/json',
      },
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
    })

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    const result = await response.json()
    return result
  } catch (error) {
    console.error('전체 가게 조회 실패:', error)
    throw error
  }
}

// 특정 가게 조회 (공개용)
<<<<<<< HEAD
export const getStoreById = async (storeId: number): Promise<ApiResponse<StorePublicDto>> => {
=======
export const getStoreById = async (
  storeId: number
): Promise<ApiResponse<StorePublicDto>> => {
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
  try {
    const response = await fetch(`${apiConfig.baseURL}/stores/${storeId}`, {
      method: 'GET',
      headers: {
<<<<<<< HEAD
        'Content-Type': 'application/json'
      }
=======
        'Content-Type': 'application/json',
      },
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
    })

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    const result = await response.json()
    return result
  } catch (error) {
    console.error('가게 조회 실패:', error)
    throw error
  }
}

// 가게명으로 검색 (공개용)
<<<<<<< HEAD
export const getStoresByName = async (name: string): Promise<ApiResponse<StorePublicDto[]>> => {
  try {
    const response = await fetch(`${apiConfig.baseURL}/stores?name=${encodeURIComponent(name)}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json'
      }
    })
=======
export const getStoresByName = async (
  name: string
): Promise<ApiResponse<StorePublicDto[]>> => {
  try {
    const response = await fetch(
      `${apiConfig.baseURL}/stores?name=${encodeURIComponent(name)}`,
      {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
        },
      }
    )
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    const result = await response.json()
    return result
  } catch (error) {
    console.error('가게명 검색 실패:', error)
    throw error
  }
}
