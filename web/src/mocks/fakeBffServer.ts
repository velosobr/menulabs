import type { IncomingMessage, ServerResponse } from 'node:http'
import type { FakeBff, FakeRequest, FakeResponse } from './fakeBff.ts'

const cookieName = '__Secure-menulabs-session'
const cookieRules = 'HttpOnly; Secure; SameSite=Strict; Path=/api/auth'
const sixtyDays = 60 * 24 * 60 * 60

async function readBody(request: IncomingMessage): Promise<unknown> {
  const parts: Uint8Array[] = []
  for await (const part of request) parts.push(part as Uint8Array)
  const text = Buffer.concat(parts).toString()
  return text === '' ? undefined : JSON.parse(text)
}

export type Intercept = (request: FakeRequest, answer: () => FakeResponse) => Promise<FakeResponse> | FakeResponse

export function fakeBffListener(bff: FakeBff, intercept: Intercept = (_, answer) => answer()) {
  return async (incoming: IncomingMessage, outgoing: ServerResponse) => {
    const cookies = (incoming.headers.cookie ?? '').split('; ').map((cookie) => cookie.split('='))
    const request: FakeRequest = {
      method: incoming.method ?? 'GET',
      path: (incoming.url ?? '').replace(/^\/api/, ''),
      body: await readBody(incoming),
      accessToken: incoming.headers.authorization?.replace('Bearer ', ''),
      refreshToken: cookies.find(([name]) => name === cookieName)?.[1],
    }
    const { status, body, retryAfterSeconds, refreshCookie } = await intercept(request, () => bff.answer(request))
    outgoing.statusCode = status
    outgoing.setHeader('Cache-Control', 'no-store')
    if (retryAfterSeconds) outgoing.setHeader('Retry-After', retryAfterSeconds)
    if (refreshCookie !== undefined) {
      outgoing.setHeader('Set-Cookie', `${cookieName}=${refreshCookie ?? ''}; Max-Age=${refreshCookie ? sixtyDays : 0}; ${cookieRules}`)
    }
    if (body === undefined) return outgoing.end()
    outgoing.setHeader('Content-Type', status < 400 ? 'application/json' : 'application/problem+json')
    outgoing.end(JSON.stringify(body))
  }
}
