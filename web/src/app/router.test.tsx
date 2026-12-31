import { QueryClientProvider } from '@tanstack/react-query'
import { createMemoryHistory, RouterProvider } from '@tanstack/react-router'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { http, HttpResponse } from 'msw/http'
import { beforeEach, expect, test } from 'vitest'
import { createQueryClient } from '@/core/api/queryClient'
import { session } from '@/core/session/session'
import { server } from '@/mocks/server'
import account from '../../../api-contract/examples/account.json'
import accountWithoutStore from '../../../api-contract/examples/account-without-store.json'
import notFound from '../../../api-contract/examples/problem-not-found.json'
import registration from '../../../api-contract/examples/register-request.json'
import { createAppRouter } from './router'

// jsdom does not implement it, and the router calls it.
window.scrollTo = () => {}

function openApp(path: string) {
  const queryClient = createQueryClient()
  const router = createAppRouter(queryClient, createMemoryHistory({ initialEntries: [path] }))
  render(
    <QueryClientProvider client={queryClient}>
      <RouterProvider router={router} />
    </QueryClientProvider>,
  )
}

beforeEach(() => session.signIn({ email: account.value.email, password: registration.value.password }))

const answerAccount = (body: object, status = 200) =>
  server.use(http.get('/api/account', () => HttpResponse.json(body, { status })))

test('shows the stores of the account', async () => {
  openApp('/')

  expect(await screen.findByRole('heading', { name: 'Suas lojas' })).toBeTruthy()
  expect(screen.getByText('Açaí do Brunão')).toBeTruthy()
  expect(screen.getByText('Responsável')).toBeTruthy()
})

test('tells an account without stores what is missing', async () => {
  answerAccount(accountWithoutStore.value)

  openApp('/')

  expect(await screen.findByRole('heading', { name: 'Sua conta está pronta' })).toBeTruthy()
})

test('keeps working when the API gains a field and an enum value', async () => {
  const [store] = account.value.stores
  answerAccount({ ...account.value, plan: 'NEW', stores: [{ ...store, role: 'MANAGER', color: '#000000' }] })

  openApp('/')

  expect(await screen.findByText('Açaí do Brunão')).toBeTruthy()
  expect(screen.queryByText(/MANAGER|UNKNOWN|Responsável/)).toBeNull()
})

test('explains a failure and recovers when the user tries again', async () => {
  answerAccount(notFound.value, 404)
  openApp('/')
  const alert = await screen.findByRole('alert')
  expect(alert.textContent).toContain('Não encontramos o que você procura.')
  server.resetHandlers()

  await userEvent.click(screen.getByRole('button', { name: 'Tentar de novo' }))

  expect(await screen.findByText('Açaí do Brunão')).toBeTruthy()
})

test('shows a page for an address that does not exist', async () => {
  openApp('/nope')

  expect(await screen.findByRole('heading', { name: 'Página não encontrada' })).toBeTruthy()
})
