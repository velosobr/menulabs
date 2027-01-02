import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { describe, test } from 'node:test'
import { setTimeout as wait } from 'node:timers/promises'
import { answer, assertFollowsContract, centsOf, checkoutOf, customer, line, problem, received, textOf } from './checkout-tools.mjs'
import { open, path, PHONE, site, violationsOf } from './site.mjs'

const STORE = 'forno-da-vila'
const pizza = line('pizza', 'pizza-da-casa', 5800, {
  variantId: 'grande',
  options: [{ groupId: 'sabores', optionId: 'queijos', quantity: 1 }],
  quantity: 2,
  note: 'sem azeitona',
})
const lines = [line('marguerita', 'marguerita', 4200), line('water', 'agua', 400, { quantity: 3 })]
const { number: orderNumber } = received

const shortenFirstWait = () => {
  const timeout = AbortSignal.timeout.bind(AbortSignal)
  AbortSignal.timeout = (milliseconds) => {
    AbortSignal.timeout = timeout
    return timeout(milliseconds / 50)
  }
}

describe('checkout', { concurrency: 3 }, () => {
  test('opens from the cart, with what was chosen and the total', async (context) => {
    const { page, cartOf } = await checkoutOf(context, { store: STORE, lines })
    await page.goto(`${site}/${STORE}/cart`)
    await page.getByRole('button', { name: 'Continuar' }).click()
    await page.waitForURL(`**/${STORE}/checkout`)

    assert.equal(await textOf(page.locator('#order-items')), '1 Marguerita R$ 42,00 3 Água R$ 12,00')
    assert.equal(await textOf(page.locator('#order-sum')), 'Subtotal R$ 54,00 Entrega R$ 5,00 Total R$ 59,00')
    assert.equal(await textOf(page.locator('.send button')), 'Enviar pedido R$ 59,00')
    assert.equal((await cartOf(STORE)).length, 2)
    assert.deepEqual(await violationsOf(page), [])
  })

  test('without items leads to the menu, and shows no form', async (context) => {
    const { page } = await checkoutOf(context, { store: STORE, lines: [] })

    assert.match(await textOf(page.locator('#empty-cart')), /^Seu pedido começa no cardápio/)
    assert.ok(await page.locator('#order').isHidden())
    assert.ok(await page.locator('#confirmation').isHidden())
  })

  for (const [situation, { store, lines: invalid }] of Object.entries({
    'whose items all ended': { store: 'roxo-gelado-aberta-sem-acai', lines: [line('cup', 'acai-no-copo', 1600, { variantId: 'small' })] },
    'of a closed store': { store: 'brasa-27-fechada', lines: [line('juice', 'bebida-0', 1000)] },
    'with too many lines': { store: STORE, lines: Array.from({ length: 51 }, (_, index) => ({ ...line(`water-${index}`, 'agua', 400), hasNote: true })) },
  })) {
    test(`a cart ${situation} goes back to the cart, which says why`, async (context) => {
      const { page } = await checkoutOf(context, { store, lines: invalid, isReady: false })

      await page.waitForURL(`**/${store}/cart`)
      assert.ok(await page.locator('#send button').isDisabled())
    })
  }

  test('sends the items as the contract asks, with sizes, options and notes, and empties the cart', async (context) => {
    const { page, orders, send, fill, confirmation, cartOf } = await checkoutOf(context, { store: STORE, lines: [pizza, ...lines], answers: [answer(received.response)] })

    await fill()
    const shownTotal = centsOf(await page.locator('#order-sum .total dd').innerText())
    await send.click()
    await confirmation.waitFor()

    assert.equal(orders.length, 1)
    assert.equal(orders[0].url, `${site}/api/storefront/stores/${STORE}/orders`)
    assert.match(orders[0].key, /^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/)
    const { items, expectedTotal, ...others } = orders[0].body
    assert.deepEqual(items, [pizza, ...lines].map(({ item }) => item))
    assert.equal(expectedTotal, shownTotal)
    assert.deepEqual(others, { fulfillment: 'PICKUP', payment: { method: 'PIX' }, customer: { name: 'Zulmira Quaresma', phone: '+5516991234567' } })
    assertFollowsContract(orders[0].body)
    assert.ok(await page.getByRole('heading', { name: `Pedido ${orderNumber}`, exact: true }).isVisible())
    assert.ok(await send.isHidden())
    assert.equal(await page.evaluate('document.activeElement.textContent'), 'Pedido recebido')
    assert.deepEqual(await cartOf(STORE), [])
    assert.deepEqual(await violationsOf(page), [])
    await page.screenshot({ path: path('dist-pages/confirmation-390.png') })
  })

  test('has the total that the server accepts for each order of the examples', async (context) => {
    const { cases } = JSON.parse(readFileSync(path('../domain-examples/order-total.json'), 'utf8'))
    const examples = cases.filter(({ input, expected }) => input.fulfillment === 'PICKUP' && !expected.errors && input.store.pickupEnabled)
    assert.ok(examples.length > 0)
    for (const { id, input, expected } of examples) {
      const { page } = await checkoutOf(context, { store: 'exemplos', lines: input.items.map((item, index) => line(String(index), item.productId, 1, item)) })
      await page.getByRole('radio', { name: 'Retirada' }).check()
      assert.equal(centsOf(await page.locator('#order-sum .total dd').innerText()), expected.total, id)
    }
  })

  test('sells only what is in the cart of its store, and leaves the cart of the other', async (context) => {
    const { page, orders, send, fill, confirmation, keep, cartOf } = await checkoutOf(context, { store: STORE, lines: [lines[1]], answers: [answer(received.response)] })
    await keep('sabor-da-serra', [line('cup', 'copinho', 1000)])
    await page.reload({ waitUntil: 'networkidle' })

    await fill()
    await send.click()
    await confirmation.waitFor()

    assert.deepEqual(orders[0].body.items.map(({ productId }) => productId), ['agua'])
    assert.deepEqual((await cartOf('sabor-da-serra')).map(({ item }) => item.productId), ['copinho'])
  })

  test('is sent once, however many times the customer insists', async (context) => {
    let release
    const { page, orders, send, fill, confirmation } = await checkoutOf(context, {
      store: STORE,
      lines,
      answers: [(route) => new Promise((resolve) => (release = resolve)).then(() => route.fulfill(received.response)), answer(received.response)],
    })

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
    test(`keeps everything and may be sent again with the same key when ${situation}, and only by the customer`, async (context) => {
      const { page, orders, send, fill, confirmation, cartOf } = await checkoutOf(context, { store: STORE, lines, answers: [fail, answer(received.response)] })
      if (isSlow) await page.evaluate(shortenFirstWait)

      await fill()
      await send.click()
      const notice = page.locator('.notice:visible')
      await notice.waitFor()

      assert.match(await notice.innerText(), new RegExp(`^${title}\\s+Não sabemos se o pedido chegou\\. Tente de novo: ele não será duplicado\\.`))
      assert.ok(await notice.evaluate((element) => element === document.activeElement))
      assert.equal(await page.getByLabel('Nome').inputValue(), customer.name)
      assert.equal(await page.getByLabel('Celular').inputValue(), customer.phone)
      assert.deepEqual((await cartOf(STORE)).map(({ id }) => id), lines.map(({ id }) => id))
      await wait(500)
      assert.equal(orders.length, 1)
      assert.deepEqual(await violationsOf(page), [])

      await notice.getByRole('button', { name: 'Tentar de novo' }).click()
      await confirmation.waitFor()
      assert.equal(orders.length, 2)
      assert.deepEqual(orders[1], orders[0])
    })
  }

  test('that breaks a rule was not sent, the page says so, and the cart stays', async (context) => {
    const { page, send, fill, cartOf } = await checkoutOf(context, { store: STORE, lines, answers: [answer(problem(422, 'RULE_VIOLATION', [{ code: 'PAYMENT_METHOD_NOT_AVAILABLE', path: 'payment.method' }]))] })

    await fill()
    await send.click()

    await page.locator('.notice:visible').waitFor()
    assert.match(await page.locator('.notice:visible').innerText(), /^O pedido não foi enviado/)
    assert.equal((await cartOf(STORE)).length, 2)
  })

  test('with a phone that the backend refuses shows the problem in the field', async (context) => {
    const { page, send, fill } = await checkoutOf(context, { store: STORE, lines, answers: [answer(problem(400, 'VALIDATION_FAILED', [{ code: 'INVALID_FIELD', path: 'customer.phone' }]))] })

    await fill()
    await send.click()

    await page.getByText('Informe o DDD e os 9 números.').waitFor()
    assert.ok(await page.getByText('Informe seu nome.').isHidden())
    assert.equal(await textOf(page.locator('.notice:visible')), 'Corrija 1 campo para enviar Celular')
  })

  test('is not sent while a field is wrong, and each field says why', async (context) => {
    const { page, orders, send, fill, confirmation } = await checkoutOf(context, { store: STORE, lines, answers: [answer(received.response)] })

    await fill({ name: '   ', phone: '(16) 9912' })
    await send.click()

    assert.ok(await page.getByText('Informe seu nome.').isVisible())
    assert.ok(await page.getByText('Informe o DDD e os 9 números.').isVisible())
    assert.ok(await page.getByText('A loja usa este número').isHidden())
    assert.equal(await page.evaluate('document.activeElement.id'), 'field-errors')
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
    const { page, orders, send, fill } = await checkoutOf(context, { store: STORE, lines, answers: written.map(() => refuse) })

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
    const { page, others, send, fill, confirmation } = await checkoutOf(context, { store: STORE, lines, answers: [(route) => route.abort(), answer(received.response)] })
    const messages = []
    page.on('console', (message) => messages.push(message.text()))
    const storedNow = () =>
      page.evaluate(async () => JSON.stringify([{ ...localStorage }, { ...sessionStorage }, document.cookie, await indexedDB.databases(), await caches.keys(), history.state]))

    await fill()
    await send.click()
    await page.locator('.notice:visible').waitFor()
    const stored = [await storedNow()]
    await page.locator('.notice:visible').getByRole('button').click()
    await confirmation.waitFor()
    stored.push(await storedNow())
    await page.goto(`${site}/${STORE}`)
    stored.push(await storedNow())

    assert.ok(others.length > 0)
    const seen = decodeURIComponent([...others, ...messages, ...stored, page.url()].join('\n'))
    for (const value of ['Zulmira', 'Quaresma', '99123', '991234567']) assert.ok(!seen.includes(value), `${value} in ${seen}`)
  })

  test('keeps the confirmation after a reload, without sending again, until something else is in the cart', async (context) => {
    const { page, orders, send, fill, confirmation, keep } = await checkoutOf(context, { store: STORE, lines, answers: [answer(received.response)] })
    await fill()
    await send.click()
    await confirmation.waitFor()
    const shown = await textOf(page.locator('#confirmation'))
    assert.match(shown, new RegExp(`Pedido ${orderNumber} .*Total`))

    await page.reload({ waitUntil: 'networkidle' })
    assert.equal(await textOf(page.locator('#confirmation')), shown)
    assert.equal(orders.length, 1)

    await keep(STORE, lines)
    await page.reload({ waitUntil: 'networkidle' })
    assert.ok(await confirmation.isHidden())
    assert.ok(await send.isVisible())
  })

  test('follows a cart that another tab changed or emptied', async (context) => {
    const { page } = await checkoutOf(context, { store: STORE, lines })
    const other = await page.context().newPage()
    await other.goto(`${site}/${STORE}/cart`, { waitUntil: 'networkidle' })

    await other.getByRole('button', { name: 'Aumentar Água' }).click()
    await page.locator('#order-sum').getByText('R$ 63,00').first().waitFor()
    for (const name of ['Marguerita', 'Água']) await other.getByRole('button', { name: `Remover ${name}` }).click()
    await page.locator('#empty-cart').waitFor()
    assert.ok(await page.locator('#order').isHidden())
  })

  test('without scripts says why it cannot send, leads to the menu, and sends nothing', async (context) => {
    const page = await open(context, `${STORE}/checkout`, { javaScriptEnabled: false })

    assert.match(await textOf(page.locator('main:visible')), /^Ative o JavaScript para enviar .* Ver cardápio$/)
    assert.equal(await page.getByRole('button').count(), 0)
  })
})

for (const width of [PHONE, 1280]) {
  test(`the checkout fits the screen at ${width} px, also with letters of twice the size`, async (context) => {
    const { page, send } = await checkoutOf(context, { store: STORE, lines, width })
    await page.getByRole('radio', { name: 'Dinheiro' }).check()

    await page.screenshot({ path: path(`dist-pages/checkout-${width}.png`) })
    const { y, height } = await send.boundingBox()
    assert.ok(y + height <= 844)
    assert.deepEqual(await violationsOf(page), [])
    await page.evaluate('document.documentElement.style.fontSize = "200%"')
    assert.equal(await page.evaluate('document.documentElement.scrollWidth'), width)
  })
}
