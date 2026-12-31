import assert from 'node:assert/strict'
import { describe, test } from 'node:test'
import { browser, open, site, violationsOf } from './site.mjs'

const MINUTE = 60_000

/** Opens the page with a clock that the test moves, and answers the next readings with `change` applied to the real page. */
async function openAndChange(context, address, change) {
  const page = await open(context, 'marmita-da-lu')
  await page.clock.install()
  await page.goto(`${site}/${address}`, { waitUntil: 'networkidle' })
  const readings = []
  const state = { change }
  await page.route(`**/${address}`, async (route) => {
    readings.push(route.request().url())
    if (state.fails) return route.abort()
    const response = await route.fetch()
    return route.fulfill({ response, body: state.change(await response.text()), headers: { ...response.headers(), etag: `W/"${readings.length}"` } })
  })
  const pass = async (milliseconds) => {
    await page.clock.runFor(milliseconds)
    await page.waitForTimeout(300)
  }
  return { page, readings, state, pass }
}

const setHidden = (page, hidden) =>
  page.evaluate((isHidden) => {
    Object.defineProperty(document, 'hidden', { configurable: true, get: () => isHidden })
    document.dispatchEvent(new Event('visibilitychange'))
  }, hidden)

const noticeOfClosed =
  '<div class="notice info"><div><strong>Abre amanhã às 11h</strong><p>Você já pode montar o pedido e enviar quando a loja abrir.</p></div></div>'
const closed = (html) =>
  html
    .replace(/<li class="open">(.*?<\/svg>)[^<]*<\/li>/, '<li class="shut">$1Fechado</li>')
    .replace(/(<div class="store-notice"[^>]*>)/, `$1${noticeOfClosed}`)

const soldOut = (id) => (html) =>
  html.replace(new RegExp(`<article class="product" id="product-${id}">(.*?)<a href="[^"]*" class="add".*?</a></article>`), `<article class="product sold-out" id="product-${id}">$1<span class="tag">Esgotado</span></article>`)

describe('an open page', () => {
  test('shows that the store closed, and keeps the place and the photos', async (context) => {
    const { page, readings, pass } = await openAndChange(context, 'brasa-27', closed)
    const product = page.locator('#product-combo-3')
    await product.evaluate((element) => element.scrollIntoView())
    await page.locator('main').evaluate((main) => (main.dataset.same = 'yes'))
    const before = await product.boundingBox()

    await pass(MINUTE)

    assert.equal(readings.length, 1)
    assert.match(await page.locator('.facts').innerText(), /^Fechado/)
    assert.match(await page.locator('[role=status]').innerText(), /^Abre amanhã às 11h/)
    assert.ok(Math.abs((await product.boundingBox()).y - before.y) < 2, `${before.y} → ${(await product.boundingBox()).y}`)
    assert.equal(await page.locator('main[data-same]').count(), 1)
    assert.deepEqual(await violationsOf(page), [])
  })

  test('shows that a product sold out, and keeps the focus on it', async (context) => {
    const { page, pass } = await openAndChange(context, 'brasa-27', soldOut('combo-3'))
    await page.locator('#product-combo-3 .add').focus()
    await page.locator('#product-combo-4').evaluate((element) => (element.dataset.same = 'yes'))

    await pass(MINUTE)

    assert.equal(await page.locator('#product-combo-3 .tag').innerText(), 'Esgotado')
    assert.equal(await page.locator('#product-combo-3 .add').count(), 0)
    assert.equal(await page.evaluate('document.activeElement.id'), 'product-combo-3')
    assert.equal(await page.locator('#product-combo-4[data-same]').count(), 1)
  })

  test('follows one change after another', async (context) => {
    const { page, state, pass } = await openAndChange(context, 'brasa-27', closed)
    await pass(MINUTE)
    state.change = (html) => html
    await pass(MINUTE)

    assert.match(await page.locator('.facts').innerText(), /^Aberto até 0h/)
    assert.equal(await page.locator('.notice').count(), 0)
  })

  test('removes a category that ended, and its link', async (context) => {
    const withoutDrinks = (html) => html.replace(/<a href="#category-bebidas".*?<\/a>/, '').replace(/<section id="category-bebidas">.*?<\/section>/, '')
    const { page, pass } = await openAndChange(context, 'brasa-27', withoutDrinks)
    assert.equal(await page.locator('.chip').count(), 4)

    await pass(MINUTE)

    assert.deepEqual(await page.locator('.chip').allTextContents(), ['Lanches', 'Combos', 'Acompanhamentos'])
    assert.equal(await page.locator('main section').count(), 3)
    await page.mouse.wheel(0, 50_000)
    await page.clock.runFor(100)
    await page.locator('.chip[aria-current]', { hasText: 'Acompanhamentos' }).waitFor()
  })

  test('asks nothing while it is hidden, and asks at once when the customer returns', async (context) => {
    const { page, readings, pass } = await openAndChange(context, 'brasa-27', closed)
    await setHidden(page, true)
    await pass(5 * MINUTE)
    assert.equal(readings.length, 0)

    await setHidden(page, false)
    await page.getByText('Abre amanhã às 11h').waitFor()
    assert.equal(readings.length, 1)
  })

  test('asks nothing when the customer returns in less than 30 seconds', async (context) => {
    const { page, readings, pass } = await openAndChange(context, 'brasa-27', closed)
    await setHidden(page, true)
    await pass(MINUTE / 3)
    await setHidden(page, false)
    await pass(0)

    assert.equal(readings.length, 0)
  })

  for (const [failure, fail] of Object.entries({ 'without internet': (state) => (state.fails = true), 'with an error page': (state) => (state.isDown = true) })) {
    test(`stays as it was ${failure}, and tries again`, async (context) => {
      const { page, readings, state, pass } = await openAndChange(context, 'brasa-27', closed)
      if (failure === 'with an error page') await page.route('**/brasa-27', (route) => (state.isDown ? route.fulfill({ status: 503, contentType: 'text/html', body: '<p>down</p>' }) : route.fallback()))
      fail(state)

      await pass(MINUTE)
      assert.match(await page.locator('.facts').innerText(), /^Aberto até 0h/)
      assert.equal(await page.locator('article').count(), 52)

      state.fails = state.isDown = false
      await pass(MINUTE)
      assert.match(await page.locator('.facts').innerText(), /^Fechado/)
      assert.ok(readings.length >= 1)
    })
  }

  test('downloads nothing again when nothing changed', async (context) => {
    // Playwright turns the cache off in a page with routes.
    const page = await browser.newPage()
    context.after(() => page.close())
    await page.clock.install()
    await page.goto(`${site}/brasa-27`, { waitUntil: 'networkidle' })
    await page.evaluate(() => (document.body.dataset.same = 'yes'))

    const [request] = await Promise.all([page.waitForEvent('requestfinished'), page.clock.runFor(MINUTE)])

    const { responseBodySize } = await request.sizes()
    assert.equal(request.url(), `${site}/brasa-27`)
    assert.ok(responseBodySize < 100, `${responseBodySize} bytes`)
    assert.equal(await page.locator('body[data-same]').count(), 1)
  })
})
