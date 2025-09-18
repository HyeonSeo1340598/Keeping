'use client'

import { useEffect, useState } from 'react'

interface SafeHydrationProps {
  children: React.ReactNode
  fallback?: React.ReactNode
}

/**
 * SSR/클라이언트 하이드레이션 불일치 방지 컴포넌트
 */
export function SafeHydration({ children, fallback = null }: SafeHydrationProps) {
  const [hasMounted, setHasMounted] = useState(false)

  useEffect(() => {
    setHasMounted(true)
  }, [])

  if (!hasMounted) {
    return <>{fallback}</>
  }

  return <>{children}</>
}

/**
 * 클라이언트 전용 컴포넌트 래퍼
 */
export function ClientOnly({ children, fallback = null }: SafeHydrationProps) {
  return <SafeHydration fallback={fallback}>{children}</SafeHydration>
}

export default SafeHydration

