'use client'

import { useEffect, useState } from 'react'

export default function PwaResetPage() {
  const [done, setDone] = useState(false)
  const [logs, setLogs] = useState<string[]>([])

  useEffect(() => {
    const run = async () => {
      const add = (m: string) => setLogs(prev => [...prev, m])

      try {
        add('서비스워커/캐시 초기화 시작')

        if ('serviceWorker' in navigator) {
          const regs = await navigator.serviceWorker.getRegistrations()
          await Promise.all(regs.map(r => r.unregister()))
          add(`SW 해제 완료: ${regs.length}개`)
        } else {
          add('SW 미지원 환경')
        }

        if ('caches' in window) {
          const keys = await caches.keys()
          await Promise.all(keys.map(k => caches.delete(k)))
          add(`캐시 삭제 완료: ${keys.length}개`)
        } else {
          add('CacheStorage 미지원')
        }

        // 컨트롤러 해제 후 강제 새로고침 유도
        add('초기화 완료. 앱을 새로고침하세요.')
      } catch (e) {
        add('초기화 도중 오류 발생')
        console.error(e)
      } finally {
        setDone(true)
      }
    }
    run()
  }, [])

  return (
    <div
      style={{
        padding: 16,
        fontFamily: 'system-ui, -apple-system, Segoe UI, Roboto',
      }}
    >
      <h1 style={{ fontSize: 18, fontWeight: 700 }}>PWA 초기화</h1>
      <p>서비스워커와 캐시를 삭제해 최신 버전으로 다시 받아옵니다.</p>
      <pre
        style={{
          whiteSpace: 'pre-wrap',
          background: '#f6f6f6',
          padding: 12,
          borderRadius: 8,
        }}
      >
        {logs.join('\n') || '실행 중...'}
      </pre>
      {done && (
        <button
          onClick={() => window.location.replace('/')}
          style={{
            marginTop: 12,
            padding: '8px 12px',
            borderRadius: 8,
            border: '1px solid #ddd',
          }}
        >
          홈으로 이동
        </button>
      )}
    </div>
  )
}
