/* Idempotency-Key 관리 유틸 (결제/환불 등 금전 관련 요청용)
 * 규칙:
 * - hash = SHA-256(JSON.stringify(requestBody) with stable key order)
 * - 캐시에 hash가 있으면 해당 키 재사용, 없으면 UUIDv4 생성 후 저장
 * - 성공 시 hash 삭제, 네트워크 오류/타임아웃 시 같은 키로 재시도
 */

export interface IdempotencyInfo {
  hash: string
  key: string
}

const STORAGE_PREFIX = 'idem:'

const inMemoryStore = new Map<string, string>()

function hasLocalStorage(): boolean {
  try {
    if (typeof window === 'undefined' || !('localStorage' in window))
      return false
    const testKey = '__idem_test__'
    window.localStorage.setItem(testKey, '1')
    window.localStorage.removeItem(testKey)
    return true
  } catch {
    return false
  }
}

function stableStringify(value: any): string {
  const seen = new WeakSet()
  const stringify = (v: any): any => {
    if (v && typeof v === 'object') {
      if (seen.has(v)) return '[Circular]'
      seen.add(v)
      if (Array.isArray(v)) {
        return v.map(stringify)
      }
      const keys = Object.keys(v).sort()
      const out: Record<string, any> = {}
      for (const k of keys) out[k] = stringify(v[k])
      return out
    }
    return v
  }
  return JSON.stringify(stringify(value))
}

export async function sha256Hex(input: string): Promise<string> {
  const encoder = new TextEncoder()
  const data = encoder.encode(input)
  // use Web Crypto if available
  if (typeof crypto !== 'undefined' && crypto.subtle) {
    const digest = await crypto.subtle.digest('SHA-256', data)
    return [...new Uint8Array(digest)]
      .map(b => b.toString(16).padStart(2, '0'))
      .join('')
  }
  // very rare fallback: simple hash (non-cryptographic)
  let hash = 0
  for (let i = 0; i < input.length; i++) {
    hash = (hash << 5) - hash + input.charCodeAt(i)
    hash |= 0
  }
  return `fallback-${Math.abs(hash)}`
}

export function uuidv4(): string {
  if (typeof crypto !== 'undefined' && 'randomUUID' in crypto) {
    return (crypto as any).randomUUID()
  }
  const rnd = (n = 16) =>
    Array.from({ length: n }, () => Math.floor(Math.random() * 16))
  const bytes = rnd(16)
  bytes[6] = (bytes[6] & 0x0f) | 0x40
  bytes[8] = (bytes[8] & 0x3f) | 0x80
  const hex = bytes.map(b => b.toString(16).padStart(2, '0'))
  return `${hex[0]}${hex[1]}${hex[2]}${hex[3]}-${hex[4]}${hex[5]}-${hex[6]}${hex[7]}-${hex[8]}${hex[9]}-${hex[10]}${hex[11]}${hex[12]}${hex[13]}${hex[14]}${hex[15]}`
}

function storageGet(hash: string): string | null {
  const key = STORAGE_PREFIX + hash
  if (hasLocalStorage()) return window.localStorage.getItem(key)
  return inMemoryStore.get(key) || null
}

function storageSet(hash: string, idemKey: string): void {
  const key = STORAGE_PREFIX + hash
  if (hasLocalStorage()) window.localStorage.setItem(key, idemKey)
  else inMemoryStore.set(key, idemKey)
}

export function storageDelete(hash: string): void {
  const key = STORAGE_PREFIX + hash
  if (hasLocalStorage()) window.localStorage.removeItem(key)
  else inMemoryStore.delete(key)
}

export async function getOrCreateIdempotency(
  body: any
): Promise<IdempotencyInfo> {
  const json = stableStringify(body ?? {})
  const hash = await sha256Hex(json)
  const existing = storageGet(hash)
  if (existing) return { hash, key: existing }
  const newKey = uuidv4()
  storageSet(hash, newKey)
  return { hash, key: newKey }
}

export function clearIdempotency(hash: string): void {
  storageDelete(hash)
}

export function isNetworkOrTimeoutError(error: any): boolean {
  if (!error) return false
  if (error.code === 'ECONNABORTED') return true
  if (!error.response) return true // no response => network
  return false
}

export const PaymentPathPattern = /(\/payments\/(charge|pay|refund|qr|group))/
