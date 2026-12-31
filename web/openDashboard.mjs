import { createServer } from 'node:http'
import { setTimeout as wait } from 'node:timers/promises'
import { chromium } from 'playwright-core'
import { preview } from 'vite'
import { createFakeBff } from './src/mocks/fakeBff.ts'
import { fakeBffListener } from './src/mocks/fakeBffServer.ts'

export const owner = {
  name: 'Beatriz Dias',
  email: 'beatriz@brasa27.example',
  password: 'costela na brasa',
  stores: [{ id: 'store-1', name: 'Brasa 27', role: 'OWNER' }],
}

export async function openDashboard() {
  let bff
  let delays
  const traffic = { requests: [], tokens: new Set(), renewalsNow: 0, mostRenewals: 0 }

  function restart() {
    bff = createFakeBff([owner])
    delays = {}
    Object.assign(traffic, { requests: [], tokens: new Set(), renewalsNow: 0, mostRenewals: 0 })
  }
  restart()

  const api = createServer((request, response) =>
    fakeBffListener(bff, async (call, answer) => {
      const isRenewal = call.path === '/auth/refresh'
      traffic.requests.push(call)
      if (isRenewal) traffic.mostRenewals = Math.max(traffic.mostRenewals, ++traffic.renewalsNow)
      const delay = delays[call.path]
      await wait(Array.isArray(delay) ? (delay.shift() ?? 0) : (delay ?? 0), undefined, { ref: false })
      const result = answer()
      if (isRenewal) traffic.renewalsNow--
      for (const token of [result.refreshCookie, result.body?.accessToken]) if (token) traffic.tokens.add(token)
      return result
    })(request, response),
  )
  await new Promise((resolve) => api.listen(0, '127.0.0.1', resolve))
  const target = `http://127.0.0.1:${api.address().port}`
  const server = await preview({ preview: { port: 0, strictPort: false, proxy: { '/api': { target } } } })
  const address = `http://localhost:${new URL(server.resolvedUrls.local[0]).port}`
  const browser = await chromium.launch({ channel: 'chrome' })

  async function newPerson(options = {}) {
    const context = await browser.newContext({ baseURL: address, locale: 'pt-BR', viewport: { width: 390, height: 844 }, ...options })
    context.setDefaultTimeout(10000)
    return context
  }

  async function signIn(page, { email = owner.email, password = owner.password } = {}) {
    await page.getByLabel('E-mail').fill(email)
    await page.getByLabel('Senha', { exact: true }).fill(password)
    await page.getByRole('button', { name: 'Entrar' }).click()
  }

  async function close() {
    await browser.close()
    await server.close()
    api.closeAllConnections()
    await new Promise((resolve) => api.close(resolve))
  }

  return {
    traffic,
    restart,
    newPerson,
    signIn,
    close,
    delay: (path, time) => void (delays[path] = time),
    endSessions: () => bff.endSessions(),
    sent: (path) => traffic.requests.filter((request) => request.path === path).length,
  }
}
