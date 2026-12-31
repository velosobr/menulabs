import assert from 'node:assert/strict'
import { after, test } from 'node:test'
import { allChecks, overflow, touchArea } from './catalog/checks.mjs'
import { openDashboard, owner } from './openDashboard.mjs'

const dashboard = await openDashboard()
after(() => dashboard.close())

const widths = [
  { viewport: { width: 390, height: 844 }, tight: [{ width: 320 }, { width: 390, fontSize: 32 }] },
  { viewport: { width: 1280, height: 800 }, tight: [{ width: 1280, fontSize: 32 }] },
]

async function signUp(page, { name = 'Beatriz Dias', email = 'nova@brasa27.example', password = '12345678' } = {}) {
  await page.goto('/sign-up')
  await page.getByLabel('Seu nome').fill(name)
  await page.getByLabel('E-mail').fill(email)
  await page.getByLabel('Senha', { exact: true }).fill(password)
  await page.getByRole('button', { name: 'Criar conta' }).click()
}

async function changePassword(page, token) {
  await page.goto(`/reset-password#token=${token}`)
  await page.getByLabel('Nova senha').fill('pão na chapa cedo')
  await page.getByRole('button', { name: 'Salvar senha' }).click()
}

const situations = {
  entrar: async (page) => {
    await page.goto('/')
    await page.getByLabel('E-mail').fill(owner.email)
    await page.getByLabel('Senha', { exact: true }).fill('12345678')
  },
  credenciais: async (page) => {
    await page.goto('/sign-in')
    await dashboard.signIn(page, { password: '12345678' })
    await page.getByText('E-mail ou senha não conferem').waitFor()
  },
  tentativas: async (page) => {
    await page.goto('/sign-in')
    for (let attempt = 0; attempt < 6; attempt++) {
      const answer = page.waitForResponse('**/api/auth/sessions')
      await dashboard.signIn(page, { password: '12345678' })
      await (await answer).finished()
      await page.locator('button[type=submit]:not([aria-busy])').waitFor()
    }
    await page.getByText('Espere 5 minutos para tentar').waitFor()
  },
  entrando: async (page) => {
    dashboard.delay('/auth/sessions', 30_000)
    await page.goto('/sign-in')
    await dashboard.signIn(page, { password: '12345678' })
    await page.locator('button[aria-busy]').waitFor()
  },
  sessao: async (page) => {
    await page.clock.install()
    await page.goto('/')
    await dashboard.signIn(page)
    await page.getByText('Brasa 27').waitFor()
    dashboard.endSessions()
    await page.clock.fastForward(60_000)
    await page.evaluate(() => window.dispatchEvent(new Event('visibilitychange')))
    await page.getByText('Entre de novo').waitFor()
    await page.getByLabel('E-mail').fill(owner.email)
    await page.getByLabel('Senha', { exact: true }).fill('12345678')
  },
  criar: async (page) => {
    await page.goto('/sign-up')
    await page.getByLabel('Seu nome').fill(owner.name)
    await page.getByLabel('E-mail').fill(owner.email)
    await page.getByLabel('Senha', { exact: true }).fill('12345678')
  },
  'criar-erros': async (page) => {
    await signUp(page, { name: '', email: 'beatriz@', password: '123' })
    await page.getByText('Informe seu nome.').waitFor()
  },
  'em-uso': async (page) => {
    await signUp(page, { email: owner.email, password: owner.password })
    await page.getByText('Não foi possível usar este e-mail').waitFor()
  },
  recuperar: async (page) => {
    await page.goto('/recover-password')
    await page.getByLabel('E-mail').fill(owner.email)
  },
  enviado: async (page) => {
    await page.goto('/recover-password')
    await page.getByLabel('E-mail').fill(owner.email)
    await page.getByRole('button', { name: 'Enviar link' }).click()
    await page.getByText('Confira o seu e-mail').waitFor()
  },
  nova: async (page) => {
    await page.goto('/reset-password#token=example-reset-token')
    await page.getByLabel('Nova senha').fill('12345678')
  },
  vencido: async (page) => {
    await changePassword(page, 'used')
    await page.getByText('Este link não vale mais').waitFor()
  },
  'senha-trocada': async (page) => {
    await changePassword(page, 'example-reset-token')
    await page.getByText('Senha trocada').waitFor()
  },
  'conta-pronta': async (page) => {
    await signUp(page, { password: owner.password })
    await page.getByText('Sua conta está pronta').waitFor()
  },
}

for (const [name, reach] of Object.entries(situations)) {
  test(name, async (context) => {
    const problems = []
    const check = async (page, look, checks) => {
      for (const run of Object.values(checks)) problems.push(...(await run(page)).map((problem) => `${look}: ${problem}`))
    }

    for (const { viewport, tight } of widths) {
      dashboard.restart()
      const person = await dashboard.newPerson({ reducedMotion: 'reduce', viewport })
      context.after(() => person.close())
      const page = await person.newPage()
      await reach(page)
      await page.waitForFunction("document.fonts.status === 'loaded'", undefined, { polling: 100 })
      await page.mouse.move(0, 0)

      for (const colorScheme of ['light', 'dark']) {
        const look = `${viewport.width}-${colorScheme}`
        await page.emulateMedia({ colorScheme })
        await page.evaluate(() => document.activeElement.blur())
        await page.screenshot({ path: `dist-screenshots/access-${name}-${look}.png` })
        await check(page, look, allChecks)
      }

      const session = await person.newCDPSession(page)
      for (const { width, fontSize = 16 } of tight) {
        await page.setViewportSize({ width, height: 844 })
        await session.send('Page.setFontSizes', { fontSizes: { standard: fontSize, fixed: fontSize } })
        await check(page, `${width} px, letters of ${fontSize} px`, { overflow, touchArea })
      }
    }
    assert.deepEqual(problems, [])
  })
}
