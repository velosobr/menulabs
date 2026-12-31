import assert from 'node:assert/strict'
import { mkdirSync, writeFileSync } from 'node:fs'
import { after, describe, test } from 'node:test'
import { allChecks, overflow, touchArea } from './catalog/checks.mjs'
import { openCatalog } from './catalog/open.mjs'

const looks = [390, 1280].flatMap((width) => ['light', 'dark'].map((colorScheme) => ({ width, colorScheme, checks: allChecks })))
const tight = [
  { width: 320, checks: { overflow, touchArea } },
  { width: 390, fontSize: 32, checks: { overflow, touchArea } },
  { width: 1280, fontSize: 32, checks: { overflow, touchArea } },
]

const catalog = await openCatalog()
const report = []

after(async () => {
  await catalog.close()
  mkdirSync('dist-screenshots', { recursive: true })
  writeFileSync('dist-screenshots/catalog-accessibility.json', JSON.stringify(report, null, 2))
})

const index = await catalog.open()
const sections = await index.page
  .locator('a')
  .evaluateAll((links) => links.map((link) => new URL(link.href).searchParams.get('section')))
await index.page.close()

test('the catalog has sections', () => assert.ok(sections.length > 1))

describe('catalog', { concurrency: 4 }, () => {
  for (const section of sections) {
    test(section, async (context) => {
      const { page, problems } = await catalog.open(`?section=${section}`)
      context.after(() => page.close())
      const session = await catalog.context.newCDPSession(page)

      for (const { width, colorScheme = 'light', fontSize = 16, checks } of [...looks, ...tight]) {
        const look = `${width}-${colorScheme}${fontSize === 16 ? '' : '-200%'}`
        await page.setViewportSize({ width, height: 844 })
        await page.emulateMedia({ colorScheme })
        await session.send('Page.setFontSizes', { fontSizes: { standard: fontSize, fixed: fontSize } })
        if (fontSize === 16) {
          const height = await page.evaluate('Math.max(document.documentElement.scrollHeight, innerHeight)')
          await catalog.picture(`?section=${section}`, { viewport: { width, height }, colorScheme }, `dist-screenshots/catalog-${section}-${look}.png`)
        }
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
