import {
  PaymentPathPattern,
  clearIdempotency,
  getOrCreateIdempotency,
  isNetworkOrTimeoutError,
} from '@/lib/idempotency'
import axios from 'axios'
import { apiConfig, endpoints } from './config'

const build = (path: string) => `${apiConfig.baseURL.replace(/\/$/, '')}${path}`

// axios 인스턴스 생성
const apiClient = axios.create({
  baseURL: apiConfig.baseURL,
  timeout: apiConfig.timeout,
  headers: {
    'Content-Type': 'application/json',
  },
})

// 요청 인터셉터 - Authorization + 결제 계열에 Idempotency-Key 자동 적용
apiClient.interceptors.request.use(
  async config => {
    const token = localStorage.getItem('accessToken')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }

    try {
      const path = config.url || ''
      const method = (config.method || 'get').toLowerCase()
      const isPayment = PaymentPathPattern.test(path)
      const isMoneyMethod =
        method === 'post' ||
        method === 'put' ||
        method === 'patch' ||
        method === 'delete'

      if (isPayment && isMoneyMethod) {
        const body = config.data ?? {}
        const { hash, key } = await getOrCreateIdempotency(body)
        ;(config as any).__idemHash = hash
        config.headers['Idempotency-Key'] = key
      }
    } catch (e) {
      console.warn('Idempotency prepare failed:', e)
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 응답 인터셉터 - 토큰 만료 시 자동 갱신 + 결제 계열 성공 시 idempotency 캐시 삭제
apiClient.interceptors.response.use(
  response => {
    try {
      const cfg: any = response.config
      const path = cfg?.url || ''
      if (PaymentPathPattern.test(path)) {
        const idemHash = cfg?.__idemHash
        if (idemHash) clearIdempotency(idemHash)
      }
    } catch {}
    return response
  },
  async error => {
    const originalRequest = error.config

    // 401 에러이고 아직 재시도하지 않은 경우
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true

      try {
        // 토큰 갱신 시도
        const refreshUrl = build(endpoints.auth.refresh)
        const refreshResponse = await axios.post(
          refreshUrl,
          {},
          {
            withCredentials: true, // RefreshToken 쿠키 포함
          }
        )

        const newToken = refreshResponse.data?.data?.accessToken
        if (newToken) {
          localStorage.setItem('accessToken', newToken)
          // 실패한 요청을 새 토큰으로 재시도
          originalRequest.headers.Authorization = `Bearer ${newToken}`
          return apiClient(originalRequest)
        }

        // 토큰이 없다면 실패 처리
        throw new Error('No accessToken from refresh')
      } catch (refreshError) {
        // 토큰 갱신 실패 시 로그아웃 처리
        localStorage.removeItem('accessToken')
        localStorage.removeItem('user')
        window.location.href = '/owner/login'
        return Promise.reject(refreshError)
      }
    }

    // 결제 계열 네트워크 오류/타임아웃 시 동일 Idempotency-Key로 재시도 1회
    try {
      const cfg: any = originalRequest
      const path = cfg?.url || ''
      if (
        PaymentPathPattern.test(path) &&
        isNetworkOrTimeoutError(error) &&
        !cfg.__idemRetried
      ) {
        cfg.__idemRetried = true
        return apiClient(cfg)
      }
    } catch {}

    return Promise.reject(error)
  }
)

export default apiClient
