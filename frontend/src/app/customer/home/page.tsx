'use client'
import { CategoryTabs } from '@/components/customer/home/CategoryTabs'
import { FoodCategory } from '@/components/customer/home/FoodCategory'
import { HeaderCards } from '@/components/customer/home/HeaderCards'
import { LifeCategory } from '@/components/customer/home/LifeCategory'
import { SearchBar } from '@/components/customer/home/SearchBar'
import { PaymentRequestModal } from '@/components/ui/PaymentRequestModal'
import { useNotificationSystem } from '@/hooks/useNotificationSystem'
import { useAuthStore } from '@/store/useAuthStore'
import { useState } from 'react'

export default function Page() {
  const [isFoodActive, setIsFoodActive] = useState(true)
  const { user, loading, error } = useAuthStore()
  const { paymentRequestModal } = useNotificationSystem()
  console.log('홈페이지 - useUser 상태:', { user, loading, error })
  if (loading) {
    return (
      <div className="mx-auto flex max-w-7xl flex-col items-center px-4 py-6">
        <div className="w-full max-w-4xl">
          <div className="animate-pulse">
            <div className="mb-4 h-32 rounded bg-gray-200"></div>
            <div className="mb-4 h-12 rounded bg-gray-200"></div>
            <div className="mb-4 h-8 rounded bg-gray-200"></div>
          </div>
        </div>
      </div>
    )
  }

  return (
    <div className="mx-auto flex max-w-7xl flex-col items-center px-4 py-6">
      <div className="w-full max-w-4xl">
        <HeaderCards />
        <SearchBar />
        <CategoryTabs
          isFoodActive={isFoodActive}
          setIsFoodActive={setIsFoodActive}
        />
        {isFoodActive ? <FoodCategory /> : <LifeCategory />}
      </div>

      {/* 결제 요청 모달 */}
      <PaymentRequestModal
        isOpen={paymentRequestModal.isOpen}
        intentPublicId={paymentRequestModal.intentPublicId}
        onClose={paymentRequestModal.onClose}
        onApprove={paymentRequestModal.onApprove}
        onReject={paymentRequestModal.onReject}
      />
    </div>
  )
}
