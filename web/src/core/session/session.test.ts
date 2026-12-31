import { locks } from 'node:worker_threads'
import { delay } from 'msw'
import { http, HttpResponse } from 'msw/http'
import { afterEach, beforeEach, expect, test, vi } from 'vitest'
import type { FakeBff } from '@/mocks/fakeBff'
import { fakeBffHandler, restartFakeBff } from '@/mocks/handlers'
import { server } from '@/mocks/server'
import account from '../../../../api-contract/examples/account.json'
import registration from '../../../../api-contract/examples/register-request.json'
import { zAccount } from '../api/generated/zod.gen'
import { createSession } from './session'

const credentials = { email: account.value.email, password: registration.value.password }

let bff: FakeBff
let renewals: { total: number; now: number; most: number }

beforeEach(() => {
  Object.defineProperty(navigator, 'locks', { value: locks, configurable: true })
  bff = restartFakeBff()
  renewals = { total: 0, now: 0, most: 0 }
  server.use(
    http.post('/api/auth/refresh', async () => {
      renewals.total++
      renewals.most = Math.max(renewals.most, ++renewals.now)
      await delay(20)
      renewals.now--
    }),
    fakeBffHandler,
  )
})

afterEach(() => void vi.restoreAllMocks())

type Tab = ReturnType<typeof createSession>
const readAccount = (tab: Tab) => tab.request('/account', zAccount)

async function openTab() {
  const tab = createSession()
  await tab.isActive()
  return tab
}

test('a new tab continues the session without a password', async () => {
  await createSession().signIn(credentials)

  expect(await readAccount(createSession())).toMatchObject({ email: credentials.email })
})

test('without a session, nothing is asked for', async () => {
  const asked = vi.fn<() => void>()
  server.use(http.get('/api/account', () => asked()))

  await expect(readAccount(createSession())).rejects.toMatchObject({ code: 'UNAUTHORIZED' })
  expect(asked).not.toHaveBeenCalled()
})

test('five requests that fail together renew once and are all repeated', async () => {
  const tab = createSession()
  await tab.signIn(credentials)
  bff.expireAccess()

  const answers = await Promise.all(Array.from({ length: 5 }, () => readAccount(tab)))

  expect(answers).toHaveLength(5)
  expect(renewals.total).toBe(1)
})

test('a browser without locks still renews once in each tab', async () => {
  Reflect.deleteProperty(navigator, 'locks')
  const tab = createSession()
  await tab.signIn(credentials)
  bff.expireAccess()

  await Promise.all(Array.from({ length: 5 }, () => readAccount(tab)))

  expect(renewals.total).toBe(1)
})

test('a late 401 uses the access that was already renewed', async () => {
  const tab = createSession()
  await tab.signIn(credentials)
  bff.expireAccess()
  let slow = true
  server.use(
    http.get('/api/account', async () => {
      if (!slow) return
      slow = false
      await delay(150)
      return HttpResponse.json({ status: 401, title: 'Unauthorized', code: 'UNAUTHORIZED' }, { status: 401 })
    }),
  )

  await Promise.all([readAccount(tab), delay(10).then(() => readAccount(tab))])

  expect(renewals.total).toBe(1)
})

test('several tabs renew one after the other, and none loses the session', async () => {
  await createSession().signIn(credentials)
  const tabs = await Promise.all([openTab(), openTab(), openTab()])
  bff.expireAccess()

  await Promise.all(tabs.map(readAccount))
  bff.expireAccess()
  await Promise.all(tabs.map(readAccount))

  expect(renewals.most).toBe(1)
})

test('a failed connection during the renewal keeps the session', async () => {
  const tab = createSession()
  await tab.signIn(credentials)
  bff.expireAccess()
  server.use(http.post('/api/auth/refresh', () => HttpResponse.error(), { once: true }))

  await expect(readAccount(tab)).rejects.toMatchObject({ code: 'NETWORK' })
  expect(await readAccount(tab)).toMatchObject({ email: credentials.email })
})

test('gives up waiting for a tab that never finishes', async () => {
  let release = () => {}
  void locks.request('menulabs-session', () => new Promise<void>((resolve) => void (release = resolve)))
  vi.spyOn(AbortSignal, 'timeout').mockReturnValue(AbortSignal.abort(new DOMException('late', 'TimeoutError')))

  await expect(createSession().signIn(credentials)).rejects.toMatchObject({ code: 'NETWORK' })
  release()
})

test('tells the page when the server ends the session', async () => {
  const tab = createSession()
  await tab.signIn(credentials)
  const changed = vi.fn<() => void>()
  tab.subscribe(changed)
  bff.expireAccess()
  bff.endSessions()

  await expect(readAccount(tab)).rejects.toMatchObject({ code: 'UNAUTHORIZED' })

  expect(changed).toHaveBeenCalledTimes(1)
  expect(tab.hasExpired()).toBe(true)
})

test('ends the session when even the new access is refused', async () => {
  const tab = createSession()
  await tab.signIn(credentials)
  server.use(http.get('/api/account', () => HttpResponse.json({ status: 401, title: 'x', code: 'UNAUTHORIZED' }, { status: 401 })))

  await expect(readAccount(tab)).rejects.toMatchObject({ code: 'UNAUTHORIZED' })

  expect(renewals.total).toBe(1)
  expect(tab.hasExpired()).toBe(true)
})

test('signing out reaches the other tabs, without a warning', async () => {
  const tab = createSession()
  await tab.signIn(credentials)
  const other = await openTab()
  const changed = vi.fn<() => void>()
  other.subscribe(changed)

  await tab.signOut()

  await vi.waitFor(() => expect(changed).toHaveBeenCalledTimes(1))
  expect(await other.isActive()).toBe(false)
  expect(other.hasExpired()).toBe(false)
})

test('signing out without an answer keeps the session', async () => {
  const tab = createSession()
  await tab.signIn(credentials)
  server.use(http.post('/api/auth/sign-out', () => HttpResponse.error()))

  await expect(tab.signOut()).rejects.toMatchObject({ code: 'NETWORK' })

  expect(await tab.isActive()).toBe(true)
})

test('the other tabs follow the account that signed in last', async () => {
  const tab = createSession()
  await tab.signIn(credentials)
  const other = await openTab()
  const changed = vi.fn<() => void>()
  other.subscribe(changed)

  await tab.register({ name: 'Beatriz Dias', email: 'beatriz@brasa27.example', password: 'costela na brasa' })

  await vi.waitFor(() => expect(changed).toHaveBeenCalled())
  expect(await readAccount(other)).toMatchObject({ email: 'beatriz@brasa27.example' })
})

test('changing the password ends the session of this browser too', async () => {
  const tab = createSession()
  await tab.signIn(credentials)

  await tab.resetPassword({ token: 'example-reset-token', newPassword: 'costela na brasa' })

  expect(await tab.isActive()).toBe(false)
  await tab.signIn({ ...credentials, password: 'costela na brasa' })
  expect(await tab.isActive()).toBe(true)
})

test('nothing about the session is written in the browser, even when the refresh token comes in the body', async () => {
  const sent = vi.spyOn(BroadcastChannel.prototype, 'postMessage')
  server.use(
    http.post('/api/auth/sessions', async ({ request }) => {
      expect(await request.json()).toMatchObject({ refreshTokenDelivery: 'COOKIE' })
      return HttpResponse.json({ accessToken: 'secret-access', expiresInSeconds: 900, refreshToken: 'secret-refresh' })
    }),
  )
  const tab = createSession()

  await tab.signIn(credentials)

  const visible = JSON.stringify([{ ...window.localStorage }, { ...window.sessionStorage }, document.cookie, location.href, sent.mock.calls, tab])
  expect(visible).not.toMatch(/secret|example-password/)
})
