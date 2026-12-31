import { ApiError, type ApiErrorCode } from '@/core/api/ApiError'
import { errorMessage } from '@/core/api/errorMessage'
import { texts } from '@/core/texts'

export const isFailure = (error: unknown, code: ApiErrorCode): error is ApiError => error instanceof ApiError && error.code === code

const aboutTheConnection: ApiErrorCode[] = ['NETWORK', 'SERVICE_UNAVAILABLE', 'TOO_MANY_REQUESTS']

export const failureThatRevealsNothing = (error: unknown) =>
  aboutTheConnection.some((code) => isFailure(error, code)) ? errorMessage(error) : texts.errors.unknown
