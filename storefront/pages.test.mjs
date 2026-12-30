import assert from 'node:assert/strict'
import { spawn } from 'node:child_process'
import { mkdirSync, readFileSync, writeFileSync } from 'node:fs'
import { createRequire } from 'node:module'
import { after, before, describe, test } from 'node:test'
import { setTimeout as wait } from 'node:timers/promises'
import { fileURLToPath } from 'node:url'
import { chromium } from 'playwright-core'

const MAX_USABLE_MS = 3000
const PHONE = 390
const COMPUTER = 1280

const site = 'http://localhost:8082'
const path = (name) => fileURLToPath(new URL(name, import.meta.url))
const axe = readFileSync(createRequire(import.meta.url).resolve('axe-core/axe.min.js'), 'utf8')
const isRunning = () => fetch(`${site}/marmita-da-lu`).then(({ ok }) => ok, () => false)

let server
let browser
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

const image = '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 200 100"><rect width="200" height="100" fill="#8a2a12"/><circle cx="100" cy="50" r="40" fill="#f2b01e"/></svg>'

async function open(context, address, { width = PHONE, height = 844, failImages = /missing/, ...options } = {}) {
  const page = await browser.newPage({ viewport: { width, height }, ...options })
  context.after(() => page.close())
  await page.route('**/sample-images/**', (route) =>
    failImages.test(route.request().url()) ? route.abort() : route.fulfill({ contentType: 'image/svg+xml', body: image }),
  )
  await page.goto(`${site}/${address}`, { waitUntil: 'networkidle' })
  return page
}

const violationsOf = (page) => page.evaluate(`${axe}; axe.run().then(({ violations }) => violations.map(({ id, nodes }) => id + ' ' + nodes[0].html))`)

const pages = {
  photos: 'forno-da-vila',
  'no-photos': 'marmita-da-lu',
  'no-color': 'sushi-do-porto',
  hostile: 'hostil',
  checkout: 'marmita-da-lu/checkout',
  'checkout-hostile': 'hostil/checkout',
  'not-found': 'loja-que-mudou',
  failure: 'failing-pages/unexpected',
}

for (const width of [PHONE, COMPUTER]) {
  describe(`at ${width} px`, { concurrency: 3 }, () => {
    for (const [name, address] of Object.entries(pages)) {
      test(`${name}: accessible, inside the security policy and without third parties`, async (context) => {
        const problems = []
        const page = await browser.newPage({ viewport: { width, height: 844 } })
        context.after(() => page.close())
        page.on('pageerror', (error) => problems.push(String(error)))
        page.on('console', (message) => {
          if (/Content Security Policy/.test(message.text())) problems.push(message.text())
        })
        page.on('request', (request) => {
          if (!request.url().startsWith(`${site}/`)) problems.push(request.url())
        })
        await page.route('**/sample-images/**', (route) => route.fulfill({ contentType: 'image/svg+xml', body: image }))

        await page.goto(`${site}/${address}`, { waitUntil: 'networkidle' })
        await page.screenshot({ path: path(`dist-pages/${name}-${width}.png`) })

        assert.deepEqual(problems, [])
        assert.notEqual(await page.title(), 'hacked')
        assert.equal(await page.evaluate('performance.getEntriesByName("storefront-ready").length'), 1)
        assert.equal(await page.evaluate('document.documentElement.scrollWidth'), width)
        assert.deepEqual(await violationsOf(page), [])

        await page.evaluate('document.documentElement.style.fontSize = "200%"')
        assert.equal(await page.evaluate('document.documentElement.scrollWidth'), width, 'with letters of twice the size')
      })
    }
  })
}

const current = (page) => page.locator('.chip[aria-current]').allTextContents()

describe('categories', () => {
  test('work as links without scripts', async (context) => {
    const page = await open(context, 'forno-da-vila', { height: 200, javaScriptEnabled: false })

    assert.deepEqual(await page.getByRole('heading', { level: 3 }).allTextContents(), ['Marguerita', 'Quatro queijos', 'Água'])
    await page.getByRole('link', { name: 'Bebidas', exact: true }).click()

    const title = await page.getByRole('heading', { name: 'Bebidas' }).boundingBox()
    const categories = await page.getByRole('navigation').boundingBox()
    assert.ok(title.y >= categories.y + categories.height && title.y < 200, `${title.y}`)
  })

  test('follow the page while it scrolls', async (context) => {
    const page = await open(context, 'forno-da-vila', { height: 400 })
    assert.deepEqual(await current(page), ['Pizzas'])

    await page.mouse.wheel(0, 5000)
    await page.locator('.chip[aria-current]', { hasText: 'Bebidas' }).waitFor()
    assert.deepEqual(await current(page), ['Bebidas'])

    await page.mouse.wheel(0, -5000)
    await page.locator('.chip[aria-current]', { hasText: 'Pizzas' }).waitFor()
    assert.deepEqual(await current(page), ['Pizzas'])
  })

  test('keep the chosen one when the page is too short to reach it', async (context) => {
    const page = await open(context, 'forno-da-vila', { height: 2000 })

    await page.getByRole('link', { name: 'Bebidas', exact: true }).click()
    await wait(200)

    assert.deepEqual(await current(page), ['Bebidas'])
  })
})

test('the checkout can be read without scripts, says why it cannot send, and sends nothing', async (context) => {
  const page = await open(context, 'marmita-da-lu/checkout', { javaScriptEnabled: false })
  const requests = []
  page.on('request', (request) => requests.push(request.url()))

  for (const text of ['1 Tigela da casa', 'Rua das Palmeiras, 100, Centro']) {
    assert.ok(await page.getByText(text).first().isVisible(), text)
  }
  assert.match(await page.locator('.notice:visible').innerText(), /^Ative o JavaScript para enviar/)
  await page.getByLabel('Nome').fill('Cliente Exemplo')
  await page.getByLabel('Celular').fill('11900000001')
  await page.keyboard.press('Enter')
  assert.ok(await page.getByRole('button', { name: 'Enviar pedido' }).isDisabled())
  await page.getByRole('button', { name: 'Enviar pedido' }).click({ force: true })
  await wait(200)

  assert.deepEqual(requests, [])
  assert.equal(page.url(), `${site}/marmita-da-lu/checkout`)
})

describe('images', () => {
  for (const javaScriptEnabled of [true, false]) {
    test(`that fail leave no broken icon and move nothing, ${javaScriptEnabled ? 'with' : 'without'} scripts`, async (context) => {
      const complete = await open(context, 'forno-da-vila', { javaScriptEnabled, failImages: /^$/ })
      const failed = await open(context, 'forno-da-vila', { javaScriptEnabled, failImages: /./ })

      for (const selector of ['.cover', '.logo', 'h1', '.photo >> nth=1', 'footer']) {
        assert.deepEqual(await failed.locator(selector).boundingBox(), await complete.locator(selector).boundingBox(), selector)
      }
      assert.equal(await failed.locator('.missing').first().isVisible(), javaScriptEnabled)
      const cover = failed.locator('.cover')
      const withFailure = await cover.screenshot()
      await cover.evaluate((element) => element.querySelector('img')?.style.setProperty('display', 'none'))
      assert.ok(withFailure.equals(await cover.screenshot()), 'The cover shows more than the color of the store')
    })
  }

  test('the logo is whole inside its plate', async (context) => {
    const page = await open(context, 'forno-da-vila')

    assert.deepEqual(await page.locator('.logo img').boundingBox(), await page.locator('.logo').boundingBox())
    assert.equal(await page.locator('.logo img').evaluate((logo) => getComputedStyle(logo).objectFit), 'contain')
  })
})

const contractExample = (name) => readFileSync(path(`../api-contract/examples/${name}.json`), 'utf8')
const accepted = { status: 201, contentType: 'application/json', body: contractExample('tracked-order-ready-for-pickup') }
const { number: orderNumber } = JSON.parse(accepted.body)
const problem = (status, code, errors) => ({ status, contentType: 'application/problem+json', body: JSON.stringify({ status, title: 'Problem', code, errors }) })
const customer = { name: 'Zulmira Quaresma', phone: '(16) 99123-4567' }

async function openCheckout(context, answers) {
  const page = await open(context, 'marmita-da-lu/checkout')
  page.setDefaultTimeout(15_000)
  const orders = []
  const others = []
  page.on('request', (request) => {
    if (request.method() === 'POST') orders.push({ url: request.url(), key: request.headers()['idempotency-key'], body: request.postDataJSON() })
    else others.push(`${request.url()} ${JSON.stringify(request.headers())}`)
  })
  await page.route('**/api/**', (route) => answers.shift()(route))
  const send = page.getByRole('button', { name: 'Enviar pedido' })
  const fill = async ({ name, phone } = customer) => {
    await page.getByLabel('Nome').fill(name)
    await page.getByLabel('Celular').fill(phone)
  }
  const confirmation = page.getByRole('heading', { name: 'Pedido recebido' })
  return { page, orders, others, send, fill, confirmation }
}

const shortenFirstWait = () => {
  const timeout = AbortSignal.timeout.bind(AbortSignal)
  AbortSignal.timeout = (milliseconds) => {
    AbortSignal.timeout = timeout
    return timeout(milliseconds / 50)
  }
}

const answer = (response) => (route) => route.fulfill(response)

describe('order', { concurrency: 3 }, () => {
  test('is sent as the contract asks, and the page confirms it', async (context) => {
    const { page, orders, send, fill, confirmation } = await openCheckout(context, [answer(accepted)])

    await fill()
    await send.click()
    await confirmation.waitFor()

    assert.equal(orders.length, 1)
    assert.equal(orders[0].url, `${site}/api/storefront/stores/marmita-da-lu/orders`)
    assert.match(orders[0].key, /^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/)
    assert.deepEqual(orders[0].body, {
      items: [{ productId: 'tigela', options: [], quantity: 1 }],
      fulfillment: 'PICKUP',
      payment: { method: 'CARD' },
      expectedTotal: 2400,
      customer: { name: 'Zulmira Quaresma', phone: '+5516991234567' },
    })
    assert.ok(await page.getByRole('heading', { name: `Pedido ${orderNumber}`, exact: true }).isVisible())
    assert.ok(await send.isHidden())
    assert.equal(await page.evaluate('document.activeElement.textContent'), 'Pedido recebido')
    assert.deepEqual(await violationsOf(page), [])
    await page.screenshot({ path: path('dist-pages/confirmation-390.png') })
  })

  test('is sent once, however many times the customer insists', async (context) => {
    let release
    const { page, orders, send, fill, confirmation } = await openCheckout(context, [
      (route) => new Promise((resolve) => (release = resolve)).then(() => route.fulfill(accepted)),
      answer(accepted),
    ])

    await fill()
    await send.dblclick({ force: true })
    await send.click({ force: true })
    await page.getByLabel('Celular').press('Enter')
    assert.equal(await send.getAttribute('aria-busy'), 'true')
    release()
    await confirmation.waitFor()

    assert.equal(orders.length, 1)
  })

  const failures = {
    'the connection drops': { fail: (route) => route.abort('internetdisconnected'), title: 'Você está sem internet' },
    'the server fails': { fail: answer(problem(500, 'INTERNAL_ERROR')), title: 'Não conseguimos confirmar o pedido' },
    'the backend is unavailable': { fail: answer(problem(503, 'SERVICE_UNAVAILABLE')), title: 'Não conseguimos confirmar o pedido' },
    'the answer takes too long': { fail: () => {}, title: 'Não conseguimos confirmar o pedido', isSlow: true },
  }
  for (const [situation, { fail, title, isSlow }] of Object.entries(failures)) {
    test(`may be sent again with the same key when ${situation}, and only by the customer`, async (context) => {
      const { page, orders, send, fill, confirmation } = await openCheckout(context, [fail, answer(accepted)])
      if (isSlow) await page.evaluate(shortenFirstWait)

      await fill()
      await send.click()
      const notice = page.locator('.notice:visible')
      await notice.waitFor()

      assert.match(await notice.innerText(), new RegExp(`^${title}\\s+Não sabemos se o pedido chegou`))
      assert.ok(await notice.evaluate((element) => element === document.activeElement))
      assert.equal(await page.getByLabel('Nome').inputValue(), customer.name)
      assert.equal(await page.getByLabel('Celular').inputValue(), customer.phone)
      await wait(500)
      assert.equal(orders.length, 1)
      assert.deepEqual(await violationsOf(page), [])

      await notice.getByRole('button', { name: 'Tentar de novo' }).click()
      await confirmation.waitFor()
      assert.equal(orders.length, 2)
      assert.deepEqual(orders[1], orders[0])
    })
  }

  test('that breaks a rule was not sent, and the page says so', async (context) => {
    const { page, send, fill } = await openCheckout(context, [answer(problem(422, 'RULE_VIOLATION', [{ code: 'TOTAL_CHANGED', path: 'expectedTotal' }]))])

    await fill()
    await send.click()

    await page.locator('.notice:visible').waitFor()
    assert.match(await page.locator('.notice:visible').innerText(), /^O pedido não foi enviado/)
  })

  test('with a phone that the backend refuses shows the problem in the field', async (context) => {
    const { page, send, fill } = await openCheckout(context, [answer(problem(400, 'VALIDATION_FAILED', [{ code: 'INVALID_FIELD', path: 'customer.phone' }]))])

    await fill()
    await send.click()

    await page.getByText('Informe o DDD e os 9 números.').waitFor()
    assert.ok(await page.getByText('Informe seu nome.').isHidden())
    assert.equal(await page.locator('.notice:visible').count(), 0)
  })

  test('is not sent while a field is wrong, and each field says why', async (context) => {
    const { page, orders, send, fill, confirmation } = await openCheckout(context, [answer(accepted)])

    await fill({ name: '   ', phone: '(16) 9912' })
    await send.click()

    assert.ok(await page.getByText('Informe seu nome.').isVisible())
    assert.ok(await page.getByText('Informe o DDD e os 9 números.').isVisible())
    assert.ok(await page.getByText('A loja usa este número').isHidden())
    assert.equal(await page.evaluate('document.activeElement.id'), 'name')
    assert.deepEqual(await violationsOf(page), [])
    await page.screenshot({ path: path('dist-pages/checkout-errors-390.png') })
    assert.deepEqual(orders, [])

    await fill()
    await send.click()
    await confirmation.waitFor()
  })

  test('accepts the phone as people write it', async (context) => {
    const written = ['16991234567', '(16) 99123-4567', '+55 16 99123-4567', '55 (16) 99123.4567']
    const wrong = ['', '99123-4567', '(16) 3123-4567', '(06) 99123-4567', '+1 415 555 2671', '169912345678']
    const refuse = answer(problem(422, 'RULE_VIOLATION'))
    const { page, orders, send, fill } = await openCheckout(context, written.map(() => refuse))

    for (const phone of [...written, ...wrong]) {
      await fill({ name: customer.name, phone })
      const isWrong = wrong.includes(phone)
      await send.click()
      if (!isWrong) await page.locator('.notice:visible').waitFor()
      assert.equal(await page.getByLabel('Celular').getAttribute('aria-invalid'), isWrong ? 'true' : null, phone)
    }

    assert.deepEqual(orders.map(({ body }) => body.customer.phone), written.map(() => '+5516991234567'))
  })

  test('is the only place where the name and the phone go', async (context) => {
    const { page, others, send, fill, confirmation } = await openCheckout(context, [(route) => route.abort(), answer(accepted)])
    const messages = []
    page.on('console', (message) => messages.push(message.text()))

    await fill()
    await send.click()
    await page.locator('.notice:visible').getByRole('button').click()
    await confirmation.waitFor()
    await page.getByRole('link', { name: 'Feito com MenuLabs' }).evaluate((link) => (link.href = '/marmita-da-lu'))
    await page.getByRole('link', { name: 'Feito com MenuLabs' }).click()
    await page.waitForURL('**/marmita-da-lu')

    const stored = await page.evaluate(async () => {
      const databases = await indexedDB.databases()
      return JSON.stringify([{ ...localStorage }, { ...sessionStorage }, document.cookie, databases, await caches.keys(), history.state])
    })
    assert.equal(stored, '[{},{},"",[],[],null]')
    assert.ok(others.length > 0)
    const seen = decodeURIComponent([...others, ...messages, page.url()].join('\n'))
    for (const value of ['Zulmira', 'Quaresma', '99123', '991234567']) assert.ok(!seen.includes(value), `${value} in ${seen}`)
  })
})

test('the keyboard skips to the menu, and the focus is always visible', async (context) => {
  const page = await open(context, 'marmita-da-lu')
  const focused = () =>
    page.evaluate(() => {
      const { outlineStyle, outlineWidth } = getComputedStyle(document.activeElement)
      const { width, height } = document.activeElement.getBoundingClientRect()
      return { className: document.activeElement.className, outline: `${outlineStyle} ${outlineWidth}`, visible: width > 20 && height > 20 }
    })

  await page.keyboard.press('Tab')
  assert.deepEqual(await focused(), { className: 'skip', outline: 'solid 2px', visible: true })
  await page.keyboard.press('Enter')
  for (let product = 0; product < 3; product++) {
    await page.keyboard.press('Tab')
    assert.deepEqual(await focused(), { className: 'add', outline: 'solid 2px', visible: true })
  }
})

test('the second visit downloads only the page', async (context) => {
  const page = await browser.newPage()
  context.after(() => page.close())
  const downloads = () => page.evaluate(() => performance.getEntriesByType('resource').filter(({ transferSize }) => transferSize > 0).length)

  await page.goto(`${site}/marmita-da-lu`, { waitUntil: 'networkidle' })
  assert.ok((await downloads()) >= 5)
  await page.goto(`${site}/marmita-da-lu`, { waitUntil: 'networkidle' })
  assert.equal(await downloads(), 0)
})

// The values that Lighthouse applies to simulate a mid-range phone on slow 4G.
const slow4g = { offline: false, latency: 562.5, downloadThroughput: (1474.56 * 1024) / 8, uploadThroughput: (675 * 1024) / 8 }
const CPU_SLOWDOWN = 4

async function measureFirstVisit(address) {
  const context = await browser.newContext({ viewport: { width: PHONE, height: 844 }, deviceScaleFactor: 2, isMobile: true, hasTouch: true })
  const page = await context.newPage()
  const session = await context.newCDPSession(page)
  await session.send('Network.enable')
  await session.send('Network.emulateNetworkConditions', slow4g)
  await session.send('Emulation.setCPUThrottlingRate', { rate: CPU_SLOWDOWN })
  await page.addInitScript(() => {
    window.measured = { largestPaint: 0, shift: 0 }
    new PerformanceObserver((list) => (window.measured.largestPaint = list.getEntries().at(-1).startTime)).observe({ type: 'largest-contentful-paint', buffered: true })
    new PerformanceObserver((list) => list.getEntries().forEach(({ value }) => (window.measured.shift += value))).observe({ type: 'layout-shift', buffered: true })
  })
  await page.goto(`${site}/${address}`, { waitUntil: 'networkidle' })
  const result = await page.evaluate(() => {
    const files = [...performance.getEntriesByType('navigation'), ...performance.getEntriesByType('resource')]
    return {
      ...window.measured,
      firstPaint: performance.getEntriesByName('first-contentful-paint')[0].startTime,
      ready: performance.getEntriesByName('storefront-ready')[0].startTime,
      kilobytes: files.reduce((total, { transferSize }) => total + transferSize, 0) / 1024,
      requests: files.length,
    }
  })
  await context.close()
  return { ...result, usable: Math.max(result.largestPaint, result.ready) }
}

const reports = { performance: 'marmita-da-lu', 'performance-checkout': 'marmita-da-lu/checkout' }
for (const [report, address] of Object.entries(reports)) {
  test(`the first visit to ${address} is usable in ${MAX_USABLE_MS} ms on simulated 4G`, async (context) => {
    const visits = []
    for (let visit = 0; visit < 3; visit++) visits.push(await measureFirstVisit(address))
    const { firstPaint, largestPaint, ready, usable, shift, kilobytes, requests } = visits.toSorted((a, b) => a.usable - b.usable)[1]

    const table = [
      '| Measure | Result |',
      '|---|---|',
      `| First content | ${Math.round(firstPaint)} ms |`,
      `| Largest content | ${Math.round(largestPaint)} ms |`,
      `| Script ready | ${Math.round(ready)} ms |`,
      `| **Usable** | **${Math.round(usable)} ms** of ${MAX_USABLE_MS} ms |`,
      `| Layout shift | ${shift.toFixed(3)} |`,
      `| Downloaded | ${kilobytes.toFixed(1)} KB in ${requests} requests |`,
      '',
    ].join('\n')
    writeFileSync(path(`dist-pages/${report}.md`), table)
    context.diagnostic(`usable in ${Math.round(usable)} ms, shift ${shift.toFixed(3)}, ${kilobytes.toFixed(1)} KB`)

    assert.ok(usable <= MAX_USABLE_MS, table)
    assert.ok(shift < 0.1, table)
  })
}
