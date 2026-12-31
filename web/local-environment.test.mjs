import assert from 'node:assert/strict'
import { randomUUID } from 'node:crypto'
import { after, test } from 'node:test'
import { chromium } from 'playwright-core'
import { preview } from 'vite'

const bff = `http://localhost:${process.env.MENULABS_BFF_PORT ?? 8081}`
const owner = { email: 'dono@example.com', password: 'example-password' }

const server = await preview({ preview: { port: 5173, strictPort: true } })
const browser = await chromium.launch({ channel: 'chrome' })
after(async () => {
  await browser.close()
  await server.close()
})

const home = (page) => page.getByRole('heading', { name: 'Suas lojas' })
const entrance = (page) => page.getByRole('heading', { name: 'Entrar' })

async function newPage(context) {
  const person = await browser.newContext({ baseURL: 'http://localhost:5173', locale: 'pt-BR', viewport: { width: 390, height: 844 } })
  context.after(() => person.close())
  person.setDefaultTimeout(10_000)
  return person.newPage()
}

async function signIn(page, { email, password } = owner) {
  await page.getByLabel('E-mail').fill(email)
  await page.getByLabel('Senha', { exact: true }).fill(password)
  await page.getByRole('button', { name: 'Entrar' }).click()
}

test('the published dashboard signs in, reloads and signs out', async (context) => {
  const page = await newPage(context)
  const sessions = []
  page.on('response', async (answer) => {
    if (/\/auth\/(sessions|refresh)$/.test(answer.url()) && answer.ok()) sessions.push(await answer.json())
  })

  await page.goto('/')
  await signIn(page)
  await home(page).waitFor()
  await page.getByText('Brasa 27').waitFor()

  const [cookie, ...others] = await page.context().cookies()
  assert.deepEqual(others, [])
  const { name, path, httpOnly, secure, sameSite, domain } = cookie
  assert.deepEqual(
    { name, path, httpOnly, secure, sameSite, domain },
    { name: '__Secure-menulabs-session', path: '/api/auth', httpOnly: true, secure: true, sameSite: 'Strict', domain: 'localhost' },
  )
  assert.equal(await page.evaluate('document.cookie'), '')

  await page.reload()
  await page.getByText('Brasa 27').waitFor()
  const [renewed] = await page.context().cookies()
  assert.notEqual(renewed.value, cookie.value)
  assert.deepEqual(sessions.map(({ refreshToken }) => refreshToken), [null, null])

  await page.getByRole('button', { name: 'Sair' }).click()
  await entrance(page).waitFor()
  assert.deepEqual(await page.context().cookies(), [])
  await page.reload()
  await entrance(page).waitFor()
})

test('the page of a store cannot use the session of the dashboard', async (context) => {
  const page = await newPage(context)
  await page.goto('/')
  await signIn(page)
  await home(page).waitFor()

  const store = await page.context().newPage()
  await store.goto(`${bff}/brasa-27`)
  const sent = store.waitForRequest('**/api/auth/refresh')
  const status = await store.evaluate(async () => {
    const init = { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: '{}' }
    return (await fetch('/api/auth/refresh', init)).status
  })

  assert.ok((await (await sent).allHeaders()).cookie?.startsWith('__Secure-menulabs-session='), 'The browser did not send the cookie')
  assert.equal(status, 403)
  await page.reload()
  await home(page).waitFor()
})

test('too many wrong passwords show how long to wait', async (context) => {
  const page = await newPage(context)
  const email = `${randomUUID()}@example.com`
  await page.goto('/sign-in')

  for (let attempt = 1; attempt <= 5; attempt++) {
    const answer = page.waitForResponse('**/api/auth/sessions')
    await signIn(page, { email, password: `senha errada ${attempt}` })
    assert.equal((await answer).status(), 422)
    await page.getByText('E-mail ou senha não conferem').waitFor()
  }
  await signIn(page, { email, password: 'senha errada 6' })

  await page.getByText('Espere 1 minuto para tentar').waitFor()
})
