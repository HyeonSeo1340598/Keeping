import {
  clearIdempotency,
  getOrCreateIdempotency,
  isNetworkOrTimeoutError,
} from './idempotency'

export interface IdempotentFetchOptions extends RequestInit {
  timeoutMs?: number
}

export async function idempotentFetch(
  url: string,
  init: IdempotentFetchOptions = {}
): Promise<Response> {
  const method = (init.method || 'GET').toUpperCase()
  const isMoneyMethod =
    method === 'POST' ||
    method === 'PUT' ||
    method === 'PATCH' ||
    method === 'DELETE'
  const body =
    init.body && typeof init.body !== 'string' ? init.body : undefined

  const headers = new Headers(init.headers || {})
  let idemHash: string | null = null

  if (isMoneyMethod && body) {
    const parsed = typeof body === 'string' ? JSON.parse(body) : body
    const { hash, key } = await getOrCreateIdempotency(parsed)
    idemHash = hash
    headers.set('Idempotency-Key', key)
  }

  const controller = new AbortController()
  const timeout = init.timeoutMs || 15000
  const id = setTimeout(() => controller.abort(), timeout)

  try {
    const res = await fetch(url, {
      ...init,
      headers,
      signal: controller.signal,
    })
    if (res.ok && idemHash) clearIdempotency(idemHash)
    return res
  } catch (error: any) {
    // 네트워크/타임아웃 시 동일 키로 1회 재시도
    if (!isMoneyMethod || !idemHash) throw error
    if (
      !isNetworkOrTimeoutError({
        code: error?.name === 'AbortError' ? 'ECONNABORTED' : undefined,
        response: undefined,
      })
    )
      throw error

    const res2 = await fetch(url, { ...init, headers })
    if (res2.ok) clearIdempotency(idemHash)
    return res2
  } finally {
    clearTimeout(id)
  }
}
