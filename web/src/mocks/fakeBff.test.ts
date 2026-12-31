import { beforeEach, expect, test } from 'vitest'
import account from '../../../api-contract/examples/account.json'
import registration from '../../../api-contract/examples/register-request.json'
import { createFakeBff, type FakeBff } from './fakeBff'

const email = account.value.email
const password = registration.value.password

let bff: FakeBff
beforeEach(() => void (bff = createFakeBff()))

const post = (path: string, body?: object, refreshToken?: string) => bff.answer({ method: 'POST', path, body, refreshToken })
const signIn = () => post('/auth/sessions', { email, password }).refreshCookie!
const renew = (token: string) => post('/auth/refresh', {}, token)

test('a lost answer can be asked again with the same token', () => {
  const first = signIn()
  renew(first)

  expect(renew(first).status).toBe(200)
})

test('an old token ends the session after its successor was used', () => {
  const first = signIn()
  const second = renew(first).refreshCookie!
  const third = renew(second).refreshCookie!

  expect(renew(first)).toMatchObject({ status: 401, refreshCookie: null })
  expect(renew(third).status).toBe(401)
})

test('the refresh token is never in the body', () => {
  expect(post('/auth/sessions', { email, password }).body).toMatchObject({ refreshToken: null })
})

test('asks for a pause after five wrong passwords, with or without an account', () => {
  for (const who of [email, 'nobody@example.com']) {
    const attempt = () => post('/auth/sessions', { email: who, password: 'wrong' }).status
    expect(Array.from({ length: 6 }, attempt)).toEqual([422, 422, 422, 422, 422, 429])
  }
})
