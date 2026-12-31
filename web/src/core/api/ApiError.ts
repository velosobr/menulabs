import type { ErrorCode, ProblemCode } from './generated'

export type ApiErrorCode = ProblemCode | 'NETWORK' | 'INVALID_RESPONSE' | 'UNKNOWN'

export interface FieldProblem {
  code: ErrorCode | 'UNKNOWN'
  path?: string
}

export class ApiError extends Error {
  readonly code: ApiErrorCode
  readonly retryAfterSeconds: number | undefined
  readonly fields: FieldProblem[]

  constructor(code: ApiErrorCode, options: { retryAfterSeconds?: number; fields?: FieldProblem[]; cause?: unknown } = {}) {
    super(code, { cause: options.cause })
    this.name = 'ApiError'
    this.code = code
    this.retryAfterSeconds = options.retryAfterSeconds
    this.fields = options.fields ?? []
  }
}
