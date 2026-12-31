import * as z from 'zod'
import { ApiError, type ApiErrorCode } from './ApiError'
import { zProblem } from './generated/zod.gen'

const TIMEOUT_MS = 10_000

export async function requestJson<T>(path: string, schema: z.ZodType<T>, init: RequestInit = {}): Promise<T> {
  const timeout = AbortSignal.timeout(TIMEOUT_MS)
  const signal = init.signal ? AbortSignal.any([init.signal, timeout]) : timeout
  let response: Response
  let body: unknown
  try {
    response = await fetch(new URL(`/api${path}`, location.origin), { ...init, signal })
    body = parseJson(await response.text())
  } catch (cause) {
    if (init.signal?.aborted) throw cause
    throw new ApiError('NETWORK', { cause })
  }

  if (!response.ok) {
    throw new ApiError(problemCode(response.status, body), {
      retryAfterSeconds: Number(response.headers.get('Retry-After')) || undefined,
    })
  }
  const result = schema.safeParse(body)
  if (!result.success) throw new ApiError('INVALID_RESPONSE', { cause: result.error })
  return result.data
}

export function postJson<T>(path: string, body: object, schema: z.ZodType<T>): Promise<T> {
  return requestJson(path, schema, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })
}

function problemCode(status: number, body: unknown): ApiErrorCode {
  const problem = zProblem.safeParse(body)
  if (problem.success) return problem.data.code
  return [502, 503, 504].includes(status) ? 'SERVICE_UNAVAILABLE' : 'UNKNOWN'
}

// The message of a SyntaxError quotes the body, which may carry personal data.
function parseJson(text: string): unknown {
  try {
    return JSON.parse(text)
  } catch {
    return undefined
  }
}
