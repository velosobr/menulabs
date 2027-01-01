import assert from 'node:assert/strict'
import { spawn } from 'node:child_process'
import { mkdirSync, readFileSync } from 'node:fs'
import { createRequire } from 'node:module'
import { after, before } from 'node:test'
import { setTimeout as wait } from 'node:timers/promises'
import { fileURLToPath } from 'node:url'
import { chromium } from 'playwright-core'

export const PHONE = 390

export const site = 'http://localhost:8082'
export const path = (name) => fileURLToPath(new URL(name, import.meta.url))
const axe = readFileSync(createRequire(import.meta.url).resolve('axe-core/axe.min.js'), 'utf8')
const isRunning = () => fetch(`${site}/marmita-da-lu`).then(({ ok }) => ok, () => false)

let server
export let browser
before(async () => {
  mkdirSync(path('dist-pages'), { recursive: true })
  if (!(await isRunning())) {
    server = spawn('./gradlew', ['--quiet', ':bff:bootTestRun'], { cwd: path('..'), stdio: ['ignore', 'ignore', 'inherit'] })
    while (!(await isRunning())) {
      assert.equal(server.exitCode, null, 'The BFF did not start')
      await wait(500)
    }
  }
  browser = await chromium.launch({ channel: 'chrome' })
})
after(async () => {
  await browser?.close()
  server?.kill()
})

export const image = '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 200 100"><rect width="200" height="100" fill="#8a2a12"/><circle cx="100" cy="50" r="40" fill="#f2b01e"/></svg>'

export async function open(context, address, { width = PHONE, height = 844, failImages = /missing/, ...options } = {}) {
  const visitor = await browser.newContext({ viewport: { width, height }, ...options })
  context.after(() => visitor.close())
  const page = await visitor.newPage()
  await page.route('**/sample-images/**', (route) =>
    failImages.test(route.request().url()) ? route.abort() : route.fulfill({ contentType: 'image/svg+xml', body: image }),
  )
  await page.goto(`${site}/${address}`, { waitUntil: 'networkidle' })
  return page
}

export const violationsOf = (page) => page.evaluate(`${axe}; axe.run().then(({ violations }) => violations.map(({ id, nodes }) => id + ' ' + nodes[0].html))`)
