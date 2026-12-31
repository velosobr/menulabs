import assert from 'node:assert/strict'
import { mkdirSync, writeFileSync } from 'node:fs'
import { after, describe, test } from 'node:test'
import { chromium } from 'playwright-core'
import { preview } from 'vite'
import { allChecks, overflow, touchArea } from './catalog/checks.mjs'

const looks = [390, 1280].flatMap((width) => ['light', 'dark'].map((colorScheme) => ({ width, colorScheme, checks: allChecks })))
const tight = [
  { width: 320, checks: { overflow, touchArea } },
  { width: 390, fontSize: 32, checks: { overflow, touchArea } },
  { width: 1280, fontSize: 32, checks: { overflow, touchArea } },
]

const server = await preview({ configFile: 'vite.catalog.config.ts', preview: { port: 0, strictPort: false } })
const address = server.resolvedUrls.local[0]
const browser = await chromium.launch({ channel: 'chrome' })
const browserContext = await browser.newContext({ locale: 'pt-BR', reducedMotion: 'reduce' })
const report = []

after(async () => {
  await browser.close()
  await server.close()
  mkdirSync('dist-screenshots', { recursive: true })
  writeFileSync('dist-screenshots/catalog-accessibility.json', JSON.stringify(report, null, 2))
})

async function open(path) {
  const page = await browserContext.newPage()
  const problems = []
  page.on('pageerror', (error) => problems.push(String(error)))
  page.on('console', (message) => message.type() === 'error' && problems.push(message.text()))
  page.on('request', (request) => {
    if (!request.url().startsWith(address) && !request.url().startsWith('data:')) problems.push(request.url())
  })
  await page.goto(address + path)
  await page.getByRole('heading').first().waitFor()
  await page.waitForFunction("document.fonts.status === 'loaded'", undefined, { polling: 100 })
  return { page, problems }
}

const index = await open('')
const sections = await index.page
  .locator('a')
  .evaluateAll((links) => links.map((link) => new URL(link.href).searchParams.get('section')))
await index.page.close()

test('the catalog has sections', () => assert.ok(sections.length > 1))

describe('catalog', { concurrency: 4 }, () => {
  for (const section of sections) {
    test(section, async (context) => {
      const { page, problems } = await open(`?section=${section}`)
      context.after(() => page.close())
      const session = await browserContext.newCDPSession(page)

      for (const { width, colorScheme = 'light', fontSize = 16, checks } of [...looks, ...tight]) {
        const look = `${width}-${colorScheme}${fontSize === 16 ? '' : '-200%'}`
        await page.setViewportSize({ width, height: 844 })
        await page.emulateMedia({ colorScheme })
        await session.send('Page.setFontSizes', { fontSizes: { standard: fontSize, fixed: fontSize } })
        await page.screenshot({ path: `dist-screenshots/catalog-${section}-${look}.png`, fullPage: true })
        for (const [check, run] of Object.entries(checks)) {
          const found = await run(page)
          report.push({ section, look, check, problems: found.length })
          problems.push(...found.map((problem) => `${look}: ${problem}`))
        }
      }
      assert.deepEqual(problems, [])
    })
  }
})
