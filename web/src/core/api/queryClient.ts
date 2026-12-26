import { QueryClient } from '@tanstack/react-query'
import { ApiError } from './ApiError'

const isTemporary = (error: Error) =>
  error instanceof ApiError && (error.code === 'NETWORK' || error.code === 'SERVICE_UNAVAILABLE')

export function createQueryClient() {
  return new QueryClient({
    defaultOptions: {
      queries: {
        networkMode: 'always',
        staleTime: 30_000,
        retry: (failures, error) => failures < 1 && isTemporary(error),
        retryDelay: (_, error) => ((error instanceof ApiError && error.retryAfterSeconds) || 1) * 1000,
      },
      mutations: { networkMode: 'always' },
    },
  })
}
