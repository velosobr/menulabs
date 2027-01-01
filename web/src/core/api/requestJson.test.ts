import { http, HttpResponse } from 'msw/http'
import { expect, test, vi } from 'vitest'
import * as z from 'zod'
import { server } from '@/mocks/server'
import serviceUnavailable from '../../../../api-contract/examples/problem-service-unavailable.json'
import storeBlocked from '../../../../api-contract/examples/problem-store-blocked.json'
import { texts } from '../texts'
import { errorMessage } from './errorMessage'
import { requestJson } from './requestJson'

const answer = (response: () => Response) => server.use(http.get('/api/thing', response))
const failureOf = (init?: RequestInit) => requestJson('/thing', z.object({ id: z.string() }), init).catch((error) => error)

test('reads the problem of the contract and the time to wait', async () => {
  answer(() => HttpResponse.json(serviceUnavailable.value, { status: 503, headers: { 'Retry-After': '5' } }))

  expect(await failureOf()).toMatchObject({ code: 'SERVICE_UNAVAILABLE', retryAfterSeconds: 5 })
})

test('says that the store is blocked', async () => {
  answer(() => HttpResponse.json(storeBlocked.value, { status: 403 }))

  expect(errorMessage(await failureOf())).toBe(texts.errors.storeBlocked)
})

test.each([
  ['a code that this version does not know', () => HttpResponse.json({ status: 409, title: 'Conflict', code: 'NEW_CODE' }, { status: 409 }), 'UNKNOWN'],
  ['a proxy page instead of the API', () => new HttpResponse('<html>', { status: 502 }), 'SERVICE_UNAVAILABLE'],
  ['an error without a body', () => new HttpResponse(null, { status: 500 }), 'UNKNOWN'],
  ['a success with the wrong shape', () => HttpResponse.json({ id: 7 }), 'INVALID_RESPONSE'],
  ['no connection', () => HttpResponse.error(), 'NETWORK'],
])('turns %s into a known failure', async (_, response, code) => {
  answer(response)

  const failure = await failureOf()

  expect(failure).toMatchObject({ name: 'ApiError', code })
  expect(errorMessage(failure)).toMatch(/[Tt]ente de novo/)
})

test('does not quote the response in the error', async () => {
  answer(() => new HttpResponse('Maria, +5511900000001'))

  const failure = await failureOf()

  expect(`${failure} ${failure.cause}`).not.toContain('Maria')
})

test('lets a cancelled request through, so it is not shown as a failure', async () => {
  answer(() => HttpResponse.json({ id: 'a' }))

  expect(await failureOf({ signal: AbortSignal.abort() })).toMatchObject({ name: 'AbortError' })
})

test('gives up on a server that takes too long', async () => {
  answer(() => HttpResponse.json({ id: 'a' }))
  const timeout = vi.spyOn(AbortSignal, 'timeout').mockReturnValue(AbortSignal.abort())

  expect(await failureOf({ signal: new AbortController().signal })).toMatchObject({ code: 'NETWORK' })

  timeout.mockRestore()
})
