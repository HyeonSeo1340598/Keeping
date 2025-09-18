import type { Metadata } from 'next'
import React from 'react'

import ConditionalLayout from '@/components/ConditionalLayout'
import './globals.css'
// 개발 모드에서 환경/설정 점검 로그 출력
if (process.env.NODE_ENV === 'development') {
  // eslint-disable-next-line @typescript-eslint/no-var-requires
  require('@/utils/buildChecks')
}
// 프로덕션 가드
if (process.env.NODE_ENV === 'production') {
  // eslint-disable-next-line @typescript-eslint/no-var-requires
  require('@/lib/prodGuard').assertProductionEnv()
}

export const metadata: Metadata = {
  title: 'Keeping',
  description: '선결제 디지털 플랫폼',
}

export default function RootLayout({
  children,
}: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="ko">
      <head>
        {/* 폰트 preload로 로딩 최적화 */}
        <link
          rel="preload"
          href="/fonts/NanumSquareNeo-bRg.ttf"
          as="font"
          type="font/ttf"
          crossOrigin="anonymous"
        />
        <link
          rel="preload"
          href="/fonts/Tenada.ttf"
          as="font"
          type="font/ttf"
          crossOrigin="anonymous"
        />
      </head>
      <body className="bg-white text-black antialiased">
        <ConditionalLayout>{children}</ConditionalLayout>
      </body>
    </html>
  )
}
