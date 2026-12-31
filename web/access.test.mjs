import assert from 'node:assert/strict'
import { after, beforeEach, test } from 'node:test'
import { openDashboard, owner } from './openDashboard.mjs'

const dashboard = await openDashboard()
after(() => dashboard.close())
beforeEach(() => dashboard.restart())

const home = (page) => page.getByRole('heading', { name: 'Suas lojas' })
const entrance = (page) => page.getByRole('heading', { name: 'Entrar' })

async function personAtHome(context) {
  const person = await dashboard.newPerson()
  context.after(() => person.close())
  const page = await person.newPage()
  await page.goto('/')
  await dashboard.signIn(page)
  await home(page).waitFor()
  return { person, page }
}

function traceOf(page) {
  return page.evaluate(async () => {
    const databases = await indexedDB.databases()
    const caches = await window.caches.keys()
    return JSON.stringify([{ ...localStorage }, { ...sessionStorage }, document.cookie, databases, caches, location.href, history.state])
  })
}

function leftNothing(seen, secrets) {
  assert.ok(secrets.length >= 5)
  for (const secret of secrets) {
    for (const form of [secret, encodeURIComponent(secret), secret.replaceAll(' ', '+')]) {
      assert.ok(!seen.join('\n').includes(form), `${form} was left in the browser`)
    }
  }
}

test('reloading keeps the session, in a cookie that the page cannot read', async (context) => {
  const { person, page } = await personAtHome(context)

  await page.reload()

  await home(page).waitFor()
  const [cookie, ...others] = await person.cookies()
  assert.deepEqual(others, [])
  assert.ok(cookie.httpOnly && cookie.secure)
  assert.equal(cookie.sameSite, 'Strict')
  assert.equal(await page.evaluate('document.cookie'), '')
})

test('no token or password is in the storage, in the address, in the history or in the console', async (context) => {
  const person = await dashboard.newPerson()
  context.after(() => person.close())
  const page = await person.newPage()
  const seen = []
  page.on('console', (message) => seen.push(message.text()))
  page.on('request', (request) => seen.push(request.url()))
  await page.goto('/')

  await dashboard.signIn(page, { password: 'uma senha errada' })
  await page.getByRole('alert').waitFor()
  seen.push(await traceOf(page))
  await dashboard.signIn(page)
  await home(page).waitFor()
  seen.push(await traceOf(page))
  await page.reload()
  await home(page).waitFor()
  dashboard.endSessions()
  await page.getByRole('button', { name: 'Sair' }).click()
  await entrance(page).waitFor()
  seen.push(await traceOf(page))

  leftNothing(seen, [...dashboard.traffic.tokens, owner.password, 'uma senha errada'])
})

test('creating an account and changing the password leave nothing in the browser', async (context) => {
  const person = await dashboard.newPerson()
  context.after(() => person.close())
  const page = await person.newPage()
  const seen = []
  page.on('console', (message) => seen.push(message.text()))
  page.on('request', (request) => seen.push(request.url()))

  await page.goto('/sign-up')
  await page.getByLabel('Seu nome').fill('Rafael Torres')
  await page.getByLabel('E-mail').fill('rafael@massadapraca.example')
  await page.getByLabel('Senha', { exact: true }).fill('nhoque de domingo')
  await page.getByRole('button', { name: 'Criar conta' }).click()
  await page.getByRole('heading', { name: 'Sua conta está pronta' }).waitFor()
  seen.push(await traceOf(page))

  await page.goto('/reset-password#token=example-reset-token')
  await page.waitForURL((url) => url.hash === '')
  seen.push(await traceOf(page))
  await page.getByLabel('Nova senha').fill('pão na chapa cedo')
  await page.getByRole('button', { name: 'Salvar senha' }).click()
  await page.getByText('Senha trocada').waitFor()
  seen.push(await traceOf(page))

  leftNothing(seen, [...dashboard.traffic.tokens, 'nhoque de domingo', 'pão na chapa cedo', 'example-reset-token'])
})

test('several tabs renew one after the other, even when one answer is late', async (context) => {
  const { person, page } = await personAtHome(context)
  const tabs = [page, await person.newPage(), await person.newPage()]
  for (const tab of tabs.slice(1)) await tab.goto('/')
  await Promise.all(tabs.map((tab) => home(tab).waitFor()))
  dashboard.delay('/auth/refresh', [0, 500, 500])

  await Promise.all(tabs.map((tab) => tab.reload()))
  const first = await Promise.race(tabs.map((tab) => home(tab).waitFor().then(() => tab)))
  await first.reload()
  await Promise.all(tabs.map((tab) => home(tab).waitFor()))
  await tabs[0].reload()

  await home(tabs[0]).waitFor()
  assert.equal(dashboard.traffic.mostRenewals, 1)
})

test('signing out reaches the other tabs, and Back does not show the account', async (context) => {
  const { person, page } = await personAtHome(context)
  const other = await person.newPage()
  await other.goto('/')
  await home(other).waitFor()

  await page.getByRole('button', { name: 'Sair' }).click()

  await Promise.all([entrance(page).waitFor(), entrance(other).waitFor()])
  await page.goBack().catch(() => {})
  assert.equal(await page.getByText('Brasa 27').count(), 0)
  assert.deepEqual(await person.cookies(), [])
})

test('a page opened without a session shows nothing and asks for nothing', async (context) => {
  const person = await dashboard.newPerson()
  context.after(() => person.close())
  const page = await person.newPage()

  await page.goto('/?from=whatsapp')

  await entrance(page).waitFor()
  assert.equal(dashboard.sent('/account'), 0)
  await dashboard.signIn(page)
  await home(page).waitFor()
  assert.equal(new URL(page.url()).search, '?from=whatsapp')
})

test('a link cannot send the person to another site after signing in', async (context) => {
  const person = await dashboard.newPerson()
  context.after(() => person.close())
  const page = await person.newPage()
  const outside = []
  page.on('request', (request) => new URL(request.url()).hostname === 'localhost' || outside.push(request.url()))

  await page.goto('/sign-in?returnTo=https%3A%2F%2Fevil.example&redirect=%2F%2Fevil.example#https://evil.example')
  await dashboard.signIn(page)

  await home(page).waitFor()
  assert.equal(new URL(page.url()).pathname, '/')
  assert.deepEqual(outside, [])
})

test('a double click sends once', async (context) => {
  const person = await dashboard.newPerson()
  context.after(() => person.close())
  const page = await person.newPage()
  dashboard.delay('/auth/sessions', 300)
  await page.goto('/sign-in')
  await page.getByLabel('E-mail').fill(owner.email)
  await page.getByLabel('Senha', { exact: true }).fill(owner.password)

  await page.getByRole('button', { name: 'Entrar' }).dblclick()

  await home(page).waitFor()
  assert.equal(dashboard.sent('/auth/sessions'), 1)
})
