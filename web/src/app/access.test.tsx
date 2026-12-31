import { QueryClientProvider } from '@tanstack/react-query'
import { createMemoryHistory, RouterProvider } from '@tanstack/react-router'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { delay } from 'msw'
import { http, HttpResponse } from 'msw/http'
import { afterEach, beforeEach, expect, test, vi } from 'vitest'
import { createQueryClient } from '@/core/api/queryClient'
import { session } from '@/core/session/session'
import type { FakeBff } from '@/mocks/fakeBff'
import { restartFakeBff } from '@/mocks/handlers'
import { server } from '@/mocks/server'
import account from '../../../api-contract/examples/account.json'
import notFound from '../../../api-contract/examples/problem-not-found.json'
import registration from '../../../api-contract/examples/register-request.json'
import { followSession } from './followSession'
import { createAppRouter } from './router'
import { internalPath } from './sessionGuards'

// jsdom does not implement it, and the router calls it.
window.scrollTo = () => {}

const credentials = { email: account.value.email, password: registration.value.password }

let bff: FakeBff
let leave = () => {}
beforeEach(() => void (bff = restartFakeBff()))
afterEach(() => leave())

function openApp(path: string) {
  const queryClient = createQueryClient()
  const router = createAppRouter(queryClient, createMemoryHistory({ initialEntries: [path] }))
  leave = followSession(router, queryClient)
  render(
    <QueryClientProvider client={queryClient}>
      <RouterProvider router={router} />
    </QueryClientProvider>,
  )
  return { router, queryClient }
}

async function signIn({ email = credentials.email, password = credentials.password } = {}) {
  await userEvent.type(await screen.findByLabelText('E-mail'), email)
  await userEvent.type(screen.getByLabelText('Senha'), password)
  await userEvent.click(screen.getByRole('button', { name: 'Entrar' }))
}

const findHome = () => screen.findByRole('heading', { name: 'Suas lojas' })
const findSignIn = () => screen.findByRole('heading', { name: 'Entrar' })

test('a page opened without a session asks to sign in, and opens after that', async () => {
  const asked = vi.fn<() => void>()
  server.use(http.get('/api/account', () => asked()))
  const { router } = openApp('/?from=whatsapp')
  await findSignIn()
  expect(asked).not.toHaveBeenCalled()
  expect(screen.queryByText('Entre de novo')).toBeNull()

  await signIn()

  expect(await findHome()).toBeTruthy()
  expect(router.state.location.href).toBe('/?from=whatsapp')
})

test('the destination is not in the address, so a link cannot choose it', async () => {
  const { router } = openApp('/sign-in?returnTo=https://evil.example&redirect=//evil.example')

  await signIn()

  expect(await findHome()).toBeTruthy()
  expect(router.state.location.href).toBe('/')
})

test.each(['https://evil.example/', '//evil.example', '/\\evil.example', '/.//evil.example', '\t//evil.example', 'javascript:alert(1)', 'orders', undefined, 7])(
  'does not return to %s',
  (address) => {
    expect(internalPath(address)).toBe('/')
  },
)

test('returns to a page of the dashboard', () => {
  expect(internalPath('/orders/148?tab=log#end')).toBe('/orders/148?tab=log#end')
})

test('someone with a session does not see the sign-in page', async () => {
  await session.signIn(credentials)

  openApp('/sign-in')

  expect(await findHome()).toBeTruthy()
})

test('a wrong password and an e-mail without an account look the same', async () => {
  openApp('/sign-in')
  const seen: (string | null)[] = []

  for (const attempt of [{ password: 'wrong' }, { email: 'nobody@example.com' }]) {
    await signIn(attempt)
    seen.push((await screen.findByRole('alert')).textContent)
    expect(screen.getByLabelText<HTMLInputElement>('E-mail').value).not.toBe('')
    await userEvent.clear(screen.getByLabelText('E-mail'))
    await userEvent.clear(screen.getByLabelText('Senha'))
  }

  expect(seen[0]).toBe('E-mail ou senha não conferemConfira os dois e tente de novo.')
  expect(seen[1]).toBe(seen[0])
})

test('an answer that says "not found" does not reach the person', async () => {
  server.use(http.post('/api/auth/sessions', () => HttpResponse.json(notFound.value, { status: 404 })))
  openApp('/sign-in')

  await signIn()

  expect((await screen.findByRole('alert')).textContent).toBe('Não foi possível entrarAlgo deu errado do nosso lado. Tente de novo.')
})

test.each([
  ['300', 'Espere 5 minutos para tentar'],
  ['61', 'Espere 2 minutos para tentar'],
  ['20', 'Espere 1 minuto para tentar'],
  [undefined, 'Espere um pouco para tentar'],
])('after too many attempts, a pause of %s s is explained', async (seconds, title) => {
  server.use(
    http.post('/api/auth/sessions', () =>
      HttpResponse.json({ status: 429, title: 'x', code: 'TOO_MANY_REQUESTS' }, { status: 429, headers: seconds ? { 'Retry-After': seconds } : {} }),
    ),
  )
  openApp('/sign-in')

  await signIn()

  expect(await screen.findByText(title)).toBeTruthy()
})

test('empty fields are explained and nothing is sent', async () => {
  const sent = vi.fn<() => void>()
  server.use(http.post('/api/auth/sessions', () => sent()))
  openApp('/sign-in')

  await userEvent.click(await screen.findByRole('button', { name: 'Entrar' }))

  expect(screen.getByText('Informe seu e-mail.')).toBeTruthy()
  expect(screen.getByText('Informe sua senha.')).toBeTruthy()
  expect(document.activeElement).toBe(screen.getByLabelText('E-mail'))
  expect(sent).not.toHaveBeenCalled()
})

test('two taps and several Enters send once', async () => {
  const sent = vi.fn<() => void>()
  server.use(
    http.post('/api/auth/sessions', async () => {
      sent()
      await delay(100)
    }),
  )
  openApp('/sign-in')
  await userEvent.type(await screen.findByLabelText('E-mail'), credentials.email)
  await userEvent.type(screen.getByLabelText('Senha'), credentials.password)
  const button = screen.getByRole('button', { name: 'Entrar' })

  button.click()
  button.click()
  await userEvent.type(screen.getByLabelText('Senha'), '{Enter}{Enter}')

  await findHome()
  expect(sent).toHaveBeenCalledTimes(1)
})

test('when the session ends, the page explains it and comes back after signing in', async () => {
  await session.signIn(credentials)
  const { router, queryClient } = openApp('/?from=whatsapp')
  await findHome()
  bff.expireAccess()
  bff.endSessions()

  void queryClient.invalidateQueries()

  expect(await screen.findByText('Entre de novo')).toBeTruthy()
  expect(queryClient.getQueryCache().getAll()).toEqual([])
  await signIn()
  await findHome()
  expect(router.state.location.href).toBe('/?from=whatsapp')
})

test('signing out goes to the sign-in page, without a warning, and the next person starts at the home page', async () => {
  await session.signIn(credentials)
  const { router } = openApp('/?from=whatsapp')

  await userEvent.click(await screen.findByRole('button', { name: 'Sair' }))

  await findSignIn()
  expect(screen.queryByText('Entre de novo')).toBeNull()
  await signIn()
  await findHome()
  expect(router.state.location.href).toBe('/')
})

test('signing out without a connection says so and keeps the session', async () => {
  await session.signIn(credentials)
  server.use(http.post('/api/auth/sign-out', () => HttpResponse.error()))
  openApp('/')

  await userEvent.click(await screen.findByRole('button', { name: 'Sair' }))

  expect(await screen.findByText('Não foi possível sair. Confira sua internet.')).toBeTruthy()
  expect(screen.getByRole('heading', { name: 'Suas lojas' })).toBeTruthy()
})

test('without an answer about the session, the page explains the failure and recovers', async () => {
  await session.signIn(credentials)
  session.recheck()
  server.use(http.post('/api/auth/refresh', () => HttpResponse.error()))
  openApp('/')
  expect((await screen.findByRole('alert')).textContent).toContain('Sem resposta do servidor')
  server.resetHandlers()

  await userEvent.click(screen.getByRole('button', { name: 'Tentar de novo' }))

  await waitFor(findHome)
})
