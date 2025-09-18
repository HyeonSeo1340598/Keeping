// 빌드 시점에 환경 변수 및 설정 검증

/**
 * 필수 환경 변수 검증
 */
export function validateEnvironmentVariables() {
  const requiredEnvVars = [
    'NEXT_PUBLIC_API_BASE_URL',
    'NEXT_PUBLIC_FIREBASE_API_KEY',
    'NEXT_PUBLIC_FIREBASE_PROJECT_ID',
  ]

  const missingVars = requiredEnvVars.filter(
    (varName) => !process.env[varName]
  )

  if (missingVars.length > 0) {
    console.warn(
      `⚠️  Missing environment variables: ${missingVars.join(', ')}`
    )
    console.warn('Using fallback values for development')
  }
}

/**
 * Firebase 설정 검증
 */
export function validateFirebaseConfig() {
  const firebaseConfig = {
    apiKey: process.env.NEXT_PUBLIC_FIREBASE_API_KEY || 'demo-key',
    authDomain: process.env.NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN || 'demo.firebaseapp.com',
    projectId: process.env.NEXT_PUBLIC_FIREBASE_PROJECT_ID || 'demo-project',
    storageBucket: process.env.NEXT_PUBLIC_FIREBASE_STORAGE_BUCKET || 'demo.appspot.com',
    messagingSenderId: process.env.NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID || '123456789',
    appId: process.env.NEXT_PUBLIC_FIREBASE_APP_ID || '1:123456789:web:abcdef',
  }

  // 필수 필드 검증
  const requiredFields = ['apiKey', 'projectId', 'appId']
  const missingFields = requiredFields.filter(
    (field) => !firebaseConfig[field as keyof typeof firebaseConfig] || 
    firebaseConfig[field as keyof typeof firebaseConfig].includes('demo')
  )

  if (missingFields.length > 0) {
    console.warn('⚠️  Firebase config using demo values:', missingFields)
  }

  return firebaseConfig
}

/**
 * API 설정 검증
 */
export function validateApiConfig() {
  const apiBaseUrl = process.env.NEXT_PUBLIC_API_BASE_URL
  
  if (!apiBaseUrl || apiBaseUrl.includes('example.com')) {
    console.warn('⚠️  API base URL not configured properly')
    return false
  }

  // URL 형식 검증
  try {
    new URL(apiBaseUrl)
    return true
  } catch {
    console.error('❌ Invalid API base URL format:', apiBaseUrl)
    return false
  }
}

/**
 * 전체 빌드 검증 실행
 */
export function runBuildChecks() {
  console.log('🔍 Running build checks...')
  
  validateEnvironmentVariables()
  validateFirebaseConfig()
  validateApiConfig()
  
  console.log('✅ Build checks completed')
}

// 빌드 시점에 자동 실행 (개발 환경에서만)
if (process.env.NODE_ENV === 'development') {
  runBuildChecks()
}

