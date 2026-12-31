import { chromium } from 'playwright-core'
import { preview } from 'vite'

export async function openCatalog() {
  const server = await preview({ configFile: 'vite.catalog.config.ts', preview: { port: 0, strictPort: false } })
  const address = server.resolvedUrls.local[0]
  const browser = await chromium.launch({ channel: 'chrome' })
  const context = await browser.newContext({ locale: 'pt-BR', reducedMotion: 'reduce', viewport: { width: 390, height: 844 } })
  context.setDefaultTimeout(15000)

  async function open(path = '') {
    const page = await context.newPage()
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

  async function close() {
    await browser.close()
    await server.close()
  }

  return { context, open, close }
}
