import { texts } from '../texts'
import { ApiError, type ApiErrorCode } from './ApiError'

const messages: Partial<Record<ApiErrorCode, string>> = {
  NETWORK: texts.errors.network,
  SERVICE_UNAVAILABLE: texts.errors.serviceUnavailable,
  TOO_MANY_REQUESTS: texts.errors.tooManyRequests,
  UNAUTHORIZED: texts.errors.unauthorized,
  FORBIDDEN: texts.errors.forbidden,
  STORE_BLOCKED: texts.errors.storeBlocked,
  NOT_FOUND: texts.errors.notFound,
}

export function errorMessage(error: unknown): string {
  return (error instanceof ApiError && messages[error.code]) || texts.errors.unknown
}
