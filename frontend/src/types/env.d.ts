declare namespace NodeJS {
  interface ProcessEnv {
    NODE_ENV: 'development' | 'production' | 'test'
    NEXT_PUBLIC_API_URL?: string
    NEXT_PUBLIC_API_BASE_URL?: string
    NEXT_PUBLIC_API_VERSION?: string
    NEXT_PUBLIC_PWA_ENABLED?: 'true' | 'false'
    NEXT_PUBLIC_VAPID_PUBLIC_KEY?: string
    NEXT_PUBLIC_FIREBASE_API_KEY?: string
    NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN?: string
    NEXT_PUBLIC_FIREBASE_PROJECT_ID?: string
    NEXT_PUBLIC_FIREBASE_STORAGE_BUCKET?: string
    NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID?: string
    NEXT_PUBLIC_FIREBASE_APP_ID?: string
    NEXT_PUBLIC_FIREBASE_MEASUREMENT_ID?: string
  }
}

export {}


