import assert from 'node:assert/strict'
import { readdirSync, readFileSync } from 'node:fs'
import { createRequire } from 'node:module'
import { after, before, describe, test } from 'node:test'
import { gzipSync } from 'node:zlib'
import { chromium } from 'playwright-core'
import { preview } from 'vite'

const MAX_SCRIPT_KB = 160

const example = (name) => JSON.parse(readFileSync(new URL(`../api-contract/examples/${name}.json`, import.meta.url))).value
const account = example('account')
const session = example('session-cookie')
const files = readdirSync(new URL('dist/assets/', import.meta.url)).map((name) => ({
  name,
  text: readFileSync(new URL(`dist/assets/${name}`, import.meta.url), 'utf8'),
}))

test('no stub reaches production', () => {
  assert.deepEqual(readdirSync(new URL('dist/', import.meta.url)).sort(), ['assets', 'index.html'])
  for (const { name, text } of files) {
    assert.doesNotMatch(text, /mockServiceWorker|\bmsw\b|menulabs-stub|fake-/, name)
    assert.ok(!text.includes(account.email), name)
  }
})

test('no part of the catalog reaches production', () => {
  for (const { name, text } of files) assert.doesNotMatch(text, /menulabs-catalog|Brasa 27|61\.5rem/, name)
})

test(`the scripts have at most ${MAX_SCRIPT_KB} KB compressed`, () => {
  const scripts = files.filter(({ name }) => name.endsWith('.js'))
  const size = scripts.reduce((total, { text }) => total + gzipSync(text).length, 0) / 1024
  assert.ok(size > 0 && size <= MAX_SCRIPT_KB, `${size.toFixed(1)} KB`)
})

let server
let browser
before(async () => {
  server = await preview()
  browser = await chromium.launch({ channel: 'chrome' })
})
after(async () => {
  await browser?.close()
  await server?.close()
})

const axe = readFileSync(createRequire(import.meta.url).resolve('axe-core/axe.min.js'), 'utf8')
const pages = [
  ['stores', '/', 'Suas lojas', { json: account }],
  ['failure', '/', 'Não foi possível abrir esta página', { status: 404, json: example('problem-not-found') }],
  ['not-found', '/a/b', 'Página não encontrada', { json: account }],
]

const backgrounds = { light: 'rgb(246, 248, 245)', dark: 'rgb(15, 22, 17)' }

describe('published pages', { concurrency: 4 }, () => {
  for (const width of [1280, 390]) {
    for (const colorScheme of ['light', 'dark']) {
      for (const [name, path, title, answer] of pages) {
        test(`${name} works at ${width} px, ${colorScheme}, under the security policy`, async (context) => {
          const page = await browser.newPage({ viewport: { width, height: 800 }, colorScheme, locale: 'pt-BR' })
          context.after(() => page.close())
          const problems = []
          page.on('pageerror', (error) => problems.push(String(error)))
          await page.exposeFunction('reportViolation', (violation) => problems.push(violation))
          await page.addInitScript(() => {
            document.addEventListener('securitypolicyviolation', ({ violatedDirective, blockedURI }) =>
              window.reportViolation(`${violatedDirective} ${blockedURI}`),
            )
          })
          page.on('request', (request) => {
            if (!request.url().startsWith('http://localhost:4173/')) problems.push(request.url())
          })
          await page.route('**/api/auth/refresh', (route) => route.fulfill({ json: session }))
          await page.route('**/api/account', (route) => route.fulfill(answer))

          await page.goto(`http://localhost:4173${path}`)
          await page.getByRole('heading', { name: title }).waitFor()
          await page.screenshot({ path: `dist-screenshots/${name}-${width}-${colorScheme}.png` })

          assert.deepEqual(problems, [])
          assert.equal(await page.evaluate('document.documentElement.scrollWidth'), width)
          assert.equal(await page.evaluate('getComputedStyle(document.body).backgroundColor'), backgrounds[colorScheme])
          const violations = await page.evaluate(`${axe}; axe.run().then(({ violations }) => violations.map(({ id, nodes }) => id + ' ' + nodes[0].html))`)
          assert.deepEqual(violations, [])
        })
      }
    }
  }
})
