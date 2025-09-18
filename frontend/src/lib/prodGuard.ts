export function assertProductionEnv() {
  if (process.env.NODE_ENV !== 'production') return

  const required: Array<[string, string | undefined]> = [
    ['NEXT_PUBLIC_API_BASE_URL', process.env.NEXT_PUBLIC_API_BASE_URL],
    ['NEXT_PUBLIC_API_VERSION', process.env.NEXT_PUBLIC_API_VERSION],
  ]

  const missing = required.filter(([, v]) => !v).map(([k]) => k)
  if (missing.length > 0) {
    // 프로덕션에서 필요한 환경변수 누락 시 콘솔 경고(런타임 중단은 하지 않음)
    // 배포 환경에서는 로그 수집 시스템으로 전송하는 것을 권장
    console.warn('[PROD GUARD] Missing env:', missing.join(', '))
  }
}
