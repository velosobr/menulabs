import type { ProblemCode } from './generated'

export type ApiErrorCode = ProblemCode | 'NETWORK' | 'INVALID_RESPONSE' | 'UNKNOWN'

export class ApiError extends Error {
  readonly code: ApiErrorCode
  readonly retryAfterSeconds: number | undefined

  constructor(code: ApiErrorCode, options: { retryAfterSeconds?: number; cause?: unknown } = {}) {
    super(code, { cause: options.cause })
    this.name = 'ApiError'
    this.code = code
    this.retryAfterSeconds = options.retryAfterSeconds
  }
}
