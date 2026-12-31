import { http, HttpResponse } from 'msw/http'
import account from '../../../api-contract/examples/account.json'
import { createFakeBff, type FakeBff } from './fakeBff'

let refreshCookie: string | undefined
let bff: FakeBff

export function restartFakeBff() {
  refreshCookie = undefined
  bff = createFakeBff()
  return bff
}

restartFakeBff()

export const fakeBffHandler = http.all('/api/*', async ({ request }) => {
  const text = await request.text()
  const response = bff.answer({
    method: request.method,
    path: new URL(request.url).pathname.replace('/api', ''),
    body: text === '' ? undefined : JSON.parse(text),
    accessToken: request.headers.get('Authorization')?.replace('Bearer ', ''),
    refreshToken: refreshCookie,
  })
  if (response.refreshCookie !== undefined) refreshCookie = response.refreshCookie ?? undefined
  const headers = response.retryAfterSeconds ? { 'Retry-After': String(response.retryAfterSeconds) } : undefined
  return response.body === undefined
    ? new HttpResponse(null, { status: response.status, headers })
    : HttpResponse.json(response.body, { status: response.status, headers })
})

export const handlers = [http.get('/api/account', () => HttpResponse.json(account.value))]
