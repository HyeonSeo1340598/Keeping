'use client'

import { useState, useEffect } from 'react'
import { buildURL } from '@/api/config'

interface PaymentIntentItem {
  menuId: number
  menuNameSnap: string
  unitPriceSnap: number
  quantity: number
}

interface PaymentIntentDetail {
  intentId: number
  publicId: string
  customerId: number
  walletId: number
  storeId: number
  amount: number
  status: string
  items: PaymentIntentItem[]
  storeName?: string
}

interface PaymentRequestModalProps {
  isOpen: boolean
  intentPublicId: string | null
  onClose: () => void
  onApprove: () => void
  onReject: () => void
}

export const PaymentRequestModal = ({
  isOpen,
  intentPublicId,
  onClose,
  onApprove,
  onReject,
}: PaymentRequestModalProps) => {
  const [paymentDetail, setPaymentDetail] = useState<PaymentIntentDetail | null>(null)
  const [isLoading, setIsLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [pin, setPin] = useState('')
  const [isProcessing, setIsProcessing] = useState(false)

  // 결제 상세 정보 조회
  const fetchPaymentDetail = async (publicId: string) => {
    try {
      setIsLoading(true)
      setError(null)

      const response = await fetch(buildURL(`/api/payments/intent/${publicId}`), {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('accessToken')}`,
        },
        credentials: 'include',
      })

      if (!response.ok) {
        const errorData = await response.json()
        throw new Error(errorData.message || '결제 정보를 불러올 수 없습니다.')
      }

      const result = await response.json()
      setPaymentDetail(result.data)
    } catch (error) {
      console.error('결제 상세 정보 조회 실패:', error)
      setError(error instanceof Error ? error.message : '결제 정보를 불러올 수 없습니다.')
    } finally {
      setIsLoading(false)
    }
  }

  // UUID 생성 함수
  const generateUUID = () => {
    return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function (c) {
      const r = (Math.random() * 16) | 0
      const v = c === 'x' ? r : (r & 0x3) | 0x8
      return v.toString(16)
    })
  }

  // 결제 승인 처리
  const handleApprove = async () => {
    if (!paymentDetail || !pin) {
      alert('PIN을 입력해주세요.')
      return
    }

    if (pin.length !== 6 || !/^\d{6}$/.test(pin)) {
      alert('PIN은 6자리 숫자여야 합니다.')
      return
    }

    setIsProcessing(true)

    try {
      const idempotencyKey = generateUUID()

      const response = await fetch(buildURL(`/payments/${paymentDetail.publicId}/approve`), {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('accessToken')}`,
          'Idempotency-Key': idempotencyKey,
        },
        credentials: 'include',
        body: JSON.stringify({ pin }),
      })

      if (!response.ok) {
        const errorData = await response.json()
        throw new Error(errorData.message || '결제 승인에 실패했습니다.')
      }

      alert('결제가 승인되었습니다.')
      onApprove()
      onClose()
    } catch (error) {
      console.error('결제 승인 실패:', error)
      alert(error instanceof Error ? error.message : '결제 승인에 실패했습니다.')
    } finally {
      setIsProcessing(false)
    }
  }

  // 결제 거절 처리
  const handleReject = async () => {
    if (!paymentDetail) return

    if (!confirm('결제를 거절하시겠습니까?')) return

    setIsProcessing(true)

    try {
      const idempotencyKey = generateUUID()

      const response = await fetch(buildURL(`/payments/${paymentDetail.publicId}/decline`), {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('accessToken')}`,
          'Idempotency-Key': idempotencyKey,
        },
        credentials: 'include',
      })

      if (!response.ok) {
        const errorData = await response.json()
        throw new Error(errorData.message || '결제 거절에 실패했습니다.')
      }

      alert('결제가 거절되었습니다.')
      onReject()
      onClose()
    } catch (error) {
      console.error('결제 거절 실패:', error)
      alert(error instanceof Error ? error.message : '결제 거절에 실패했습니다.')
    } finally {
      setIsProcessing(false)
    }
  }

  // PIN 입력 처리
  const handlePinChange = (value: string) => {
    // 숫자만 입력 허용, 최대 6자리
    const numericValue = value.replace(/[^0-9]/g, '').slice(0, 6)
    setPin(numericValue)
  }

  // 모달이 열릴 때 결제 정보 조회
  useEffect(() => {
    if (isOpen && intentPublicId) {
      fetchPaymentDetail(intentPublicId)
      setPin('')
      setError(null)
    }
  }, [isOpen, intentPublicId])

  if (!isOpen) return null

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50 p-4">
      <div
        className="relative h-auto max-h-[90vh] w-full max-w-md overflow-hidden rounded-[10px] bg-white"
        style={{ boxShadow: '0px 4px 4px 0 rgba(0,0,0,0.25)' }}
      >
        {/* 헤더 */}
        <div className="flex items-start justify-between p-4">
          <div>
            <p className="mb-2 text-xl font-bold text-black">결제 요청</p>
            <p className="text-xs text-black">
              {paymentDetail?.storeName || '매장'}에서 결제 요청이 도착했습니다.
            </p>
          </div>
          <button
            onClick={onClose}
            className="flex h-9 w-9 items-center justify-center rounded-full transition-colors hover:bg-gray-100"
          >
            <svg
              width={24}
              height={24}
              viewBox="0 0 24 24"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
              className="h-6 w-6"
            >
              <path
                d="M15 9L9 15M9 9L15 15M22 12C22 17.5228 17.5228 22 12 22C6.47715 22 2 17.5228 2 12C2 6.47715 6.47715 2 12 2C17.5228 2 22 6.47715 22 12Z"
                stroke="#1E1E1E"
                strokeLinecap="round"
                strokeLinejoin="round"
              />
            </svg>
          </button>
        </div>

        {/* 구분선 */}
        <div className="mx-4 h-px w-full bg-gray-300"></div>

        {/* 내용 */}
        <div className="max-h-[50vh] overflow-y-auto p-4">
          {isLoading ? (
            <div className="flex items-center justify-center py-8">
              <div className="text-gray-500">결제 정보를 불러오는 중...</div>
            </div>
          ) : error ? (
            <div className="flex items-center justify-center py-8">
              <div className="text-red-500">{error}</div>
            </div>
          ) : paymentDetail ? (
            <div className="space-y-4">
              {/* 주문 항목 */}
              <div>
                <h4 className="mb-3 text-lg font-semibold text-gray-900">주문 내역</h4>
                <div className="space-y-2">
                  {paymentDetail.items.map((item, index) => (
                    <div key={index} className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
                      <div>
                        <div className="font-medium text-gray-900">{item.menuNameSnap}</div>
                        <div className="text-sm text-gray-600">
                          {item.unitPriceSnap.toLocaleString()}원 × {item.quantity}개
                        </div>
                      </div>
                      <div className="text-right">
                        <div className="font-semibold text-gray-900">
                          {(item.unitPriceSnap * item.quantity).toLocaleString()}원
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              </div>

              {/* 총 금액 */}
              <div className="bg-blue-50 p-4 rounded-lg">
                <div className="flex justify-between items-center">
                  <span className="text-lg font-semibold text-gray-900">총 결제 금액</span>
                  <span className="text-xl font-bold text-blue-600">
                    {paymentDetail.amount.toLocaleString()}원
                  </span>
                </div>
              </div>

              {/* PIN 입력 */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  결제 PIN (6자리)
                </label>
                <input
                  type="password"
                  value={pin}
                  onChange={(e) => handlePinChange(e.target.value)}
                  placeholder="000000"
                  maxLength={6}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-center text-lg font-mono"
                  disabled={isProcessing}
                />
                <div className="mt-1 text-xs text-gray-500 text-center">
                  {pin.length}/6
                </div>
              </div>
            </div>
          ) : (
            <div className="flex items-center justify-center py-8">
              <div className="text-gray-500">결제 정보가 없습니다.</div>
            </div>
          )}
        </div>

        {/* 버튼 */}
        <div className="flex gap-3 p-4">
          <button
            onClick={handleReject}
            disabled={isProcessing}
            className="flex-1 rounded-md border border-gray-300 bg-white px-4 py-3 text-base font-medium text-gray-700 transition-colors hover:bg-gray-50 disabled:opacity-50"
          >
            거절
          </button>
          <button
            onClick={handleApprove}
            disabled={isProcessing || !pin || pin.length !== 6 || !paymentDetail}
            className="flex-1 rounded-md bg-blue-600 px-4 py-3 text-base font-bold text-white transition-colors hover:bg-blue-700 disabled:opacity-50"
          >
            {isProcessing ? '처리 중...' : '결제 승인'}
          </button>
        </div>
      </div>
    </div>
  )
}