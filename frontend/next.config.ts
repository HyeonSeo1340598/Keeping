import type { NextConfig } from 'next'

const isWindows = process.platform === 'win32'

// 외부 API Origin 유추 (런타임 캐싱 패턴에 사용)
const API_URL =
  process.env.NEXT_PUBLIC_API_URL || process.env.NEXT_PUBLIC_API_BASE_URL
const escapeRegExp = (str: string) => str.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
let apiOriginPattern: RegExp | null = null
try {
  if (API_URL) {
    const origin = new URL(API_URL).origin
    apiOriginPattern = new RegExp(`^${escapeRegExp(origin)}/.*`)
  }
} catch {}

// runtimeCaching 정의 (next-pwa가 파일 해시 기반으로 자동 버전 관리)
const runtimeCaching: any[] = [
  // 동일 출처 API는 캐시하지 않음 (오프라인 시 명확히 실패하도록)
  {
    urlPattern: /^\/api\/.*$/i,
    handler: 'NetworkOnly',
  },
  // Next 정적 자산
  {
    urlPattern: /\/_next\/image\?url=.+$/i,
    handler: 'StaleWhileRevalidate',
    options: {
      cacheName: 'next-image',
      expiration: { maxEntries: 64, maxAgeSeconds: 86400 },
    },
  },
  {
    urlPattern: /\.(?:js)$/i,
    handler: 'StaleWhileRevalidate',
    options: {
      cacheName: 'static-js-assets',
      expiration: { maxEntries: 32, maxAgeSeconds: 86400 },
    },
  },
  {
    urlPattern: /\.(?:css|less)$/i,
    handler: 'StaleWhileRevalidate',
    options: {
      cacheName: 'static-style-assets',
      expiration: { maxEntries: 32, maxAgeSeconds: 86400 },
    },
  },
  // 폰트/이미지
  {
    urlPattern: /^https:\/\/fonts\.(?:gstatic)\.com\/.*$/i,
    handler: 'CacheFirst',
    options: {
      cacheName: 'google-fonts-webfonts',
      expiration: { maxEntries: 4, maxAgeSeconds: 31536000 },
    },
  },
  {
    urlPattern: /^https:\/\/fonts\.(?:googleapis)\.com\/.*$/i,
    handler: 'StaleWhileRevalidate',
    options: {
      cacheName: 'google-fonts-stylesheets',
      expiration: { maxEntries: 4, maxAgeSeconds: 604800 },
    },
  },
]

// 외부 API가 설정되어 있으면 네트워크 우선 + 짧은 만료로 제한적 캐싱
if (apiOriginPattern) {
  runtimeCaching.unshift({
    urlPattern: apiOriginPattern,
    handler: 'NetworkFirst',
    options: {
      cacheName: 'api-cache',
      networkTimeoutSeconds: 10,
      cacheableResponse: { statuses: [0, 200] },
      expiration: { maxEntries: 50, maxAgeSeconds: 60 },
    },
  })
}

const withPWA = require('next-pwa')({
  dest: 'public',
  register: true,
  skipWaiting: true,
  disable: process.env.NODE_ENV === 'development',
  cleanupOutdatedCaches: true,
  fallbacks: {
    document: '/offline.html',
  },
  runtimeCaching,
})

const nextConfig: NextConfig = {
  ...(isWindows ? {} : { output: 'standalone' }),

  // PWA 최적화
  experimental: {
    optimizeCss: true,
  },

  // 이미지 최적화
  images: {
    formats: ['image/webp', 'image/avif'],
  },

  // 압축
  compress: true,

  // PWA 관련 헤더
  async headers() {
    return [
      {
        source: '/sw.js',
        headers: [
          {
            key: 'Cache-Control',
            value: 'public, max-age=0, must-revalidate',
          },
          {
            key: 'Service-Worker-Allowed',
            value: '/',
          },
        ],
      },
      {
        source: '/manifest.json',
        headers: [
          {
            key: 'Cache-Control',
            value: 'public, max-age=31536000, immutable',
          },
        ],
      },
    ]
  },
}

export default withPWA(nextConfig)
