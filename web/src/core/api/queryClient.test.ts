import { onlineManager } from '@tanstack/react-query'
import { afterEach, beforeEach, expect, test, vi } from 'vitest'
import { ApiError } from './ApiError'
import { createQueryClient } from './queryClient'

beforeEach(() => void vi.useFakeTimers())
afterEach(() => {
  vi.useRealTimers()
  onlineManager.setOnline(true)
})

function failWith(error: Error) {
  const queryFn = vi.fn<() => Promise<unknown>>().mockRejectedValue(error)
  createQueryClient().fetchQuery({ queryKey: ['x'], queryFn }).catch(() => {})
  return queryFn
}

test('repeats a temporary failure once, after the time the API asked for', async () => {
  const queryFn = failWith(new ApiError('SERVICE_UNAVAILABLE', { retryAfterSeconds: 5 }))

  await vi.advanceTimersByTimeAsync(4_900)
  expect(queryFn).toHaveBeenCalledTimes(1)
  await vi.advanceTimersByTimeAsync(60_000)
  expect(queryFn).toHaveBeenCalledTimes(2)
})

test.each([new ApiError('NOT_FOUND'), new ApiError('TOO_MANY_REQUESTS', { retryAfterSeconds: 1 }), new TypeError('bug')])(
  'does not repeat %s',
  async (error) => {
    const queryFn = failWith(error)

    await vi.advanceTimersByTimeAsync(60_000)

    expect(queryFn).toHaveBeenCalledTimes(1)
  },
)

test('fails without a connection, instead of waiting forever', async () => {
  onlineManager.setOnline(false)

  const queryFn = failWith(new ApiError('NETWORK'))
  await vi.advanceTimersByTimeAsync(60_000)

  expect(queryFn).toHaveBeenCalledTimes(2)
})
