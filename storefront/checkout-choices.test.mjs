import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { describe, test } from 'node:test'
import { answer, assertFollowsContract, centsOf, checkoutOf, customer, line, problem, received, textOf } from './checkout-tools.mjs'
import { path, PHONE, violationsOf } from './site.mjs'

const FIXED = 'forno-da-vila'
const BY_NEIGHBORHOOD = 'marmita-da-lu-aberta'
const pizzas = [line('marguerita', 'marguerita', 4200)]
const bowls = [line('bowl', 'tigela', 2400, { quantity: 2 })]
const address = { street: 'Rua das Acácias', number: '120', complement: 'Apto 32', reference: 'Perto da praça' }
const labels = { street: 'Rua', number: 'Número', complement: 'Complemento (opcional)', reference: 'Ponto de referência (opcional)' }

const sumOf = (page) => textOf(page.locator('#order-sum'))
const choose = (page, name) => page.getByRole('radio', { name }).check()
const messageOf = (page, field) => textOf(page.locator(`#${field}-message`))
const fillAddress = async (page, content = address) => {
  for (const [field, text] of Object.entries(content)) await page.getByLabel(labels[field], { exact: true }).fill(text)
}
const openDelivery = (context, store, lines, options) => checkoutOf(context, { store, lines, isPickup: false, answers: [answer(received.response)], ...options })

describe('delivery', { concurrency: 3 }, () => {
  test('in a neighborhood of the list has its fee, and sends the address as the contract asks', async (context) => {
    const { page, orders, send, fill, confirmation } = await openDelivery(context, BY_NEIGHBORHOOD, bowls)
    assert.equal(await sumOf(page), 'Subtotal R$ 48,00 Entrega A partir de R$ 4,00 Total A partir de R$ 52,00')

    await page.getByLabel('Bairro').selectOption('Jardim')
    assert.equal(await sumOf(page), 'Subtotal R$ 48,00 Entrega R$ 7,00 Total R$ 55,00')
    assert.equal(await textOf(send), 'Enviar pedido R$ 55,00')
    assert.equal(await messageOf(page, 'neighborhood'), 'Entrega neste bairro: R$ 7,00')
    await fillAddress(page)
    await fill()
    assert.deepEqual(await violationsOf(page), [])
    await page.screenshot({ path: path('dist-pages/checkout-delivery-390.png') })
    await send.click()
    await confirmation.waitFor()

    const [{ body }] = orders
    assert.deepEqual(body, {
      items: bowls.map(({ item }) => item),
      fulfillment: 'DELIVERY',
      neighborhoodId: 'jardim',
      address,
      payment: { method: 'PIX' },
      expectedTotal: 5500,
      customer: { name: 'Zulmira Quaresma', phone: '+5516991234567' },
    })
    assertFollowsContract(body)
  })

  test('with one fee asks for the name of the neighborhood, and leaves out what was not typed', async (context) => {
    const { page, orders, send, fill, confirmation } = await openDelivery(context, FIXED, pizzas)
    assert.equal(await sumOf(page), 'Subtotal R$ 42,00 Entrega R$ 5,00 Total R$ 47,00')

    await page.getByLabel('Bairro').fill(' Jardim América ')
    await fillAddress(page, { street: 'Rua das Acácias', number: 's/n' })
    await fill()
    await send.click()
    await confirmation.waitFor()

    assert.deepEqual(orders[0].body.address, { street: 'Rua das Acácias', number: 's/n', neighborhood: 'Jardim América' })
    assert.ok(!('neighborhoodId' in orders[0].body))
    assertFollowsContract(orders[0].body)
  })

  test('with one fee is not sent without the name of the neighborhood', async (context) => {
    const { page, orders, send, fill } = await openDelivery(context, FIXED, pizzas)
    await page.getByLabel('Bairro').fill('  ')
    await fillAddress(page)
    await fill()
    await send.click()

    assert.equal(await textOf(page.locator('#field-errors')), 'Corrija 1 campo para enviar Bairro')
    assert.equal(await messageOf(page, 'neighborhood'), 'Informe o bairro.')
    assert.deepEqual(orders, [])
  })

  test('that becomes a pickup has no fee and sends no address, and keeps what was typed', async (context) => {
    const { page, orders, send, fill, confirmation } = await openDelivery(context, FIXED, pizzas)
    await page.getByLabel('Bairro').fill('Centro')
    await fillAddress(page)

    await choose(page, 'Retirada')
    assert.equal(await sumOf(page), 'Subtotal R$ 42,00 Retirada Grátis Total R$ 42,00')
    assert.ok(await page.getByLabel('Rua').isHidden())
    assert.ok(await page.getByText('Rua das Palmeiras, 100, Centro').first().isVisible())
    await choose(page, 'Entrega')
    assert.equal(await page.getByLabel('Rua').inputValue(), address.street)

    await choose(page, 'Retirada')
    await fill()
    await send.click()
    await confirmation.waitFor()
    assert.equal(orders[0].body.fulfillment, 'PICKUP')
    assert.equal(orders[0].body.expectedTotal, 4200)
    assert.ok(!('address' in orders[0].body) && !('neighborhoodId' in orders[0].body))
  })

  test('has the total that the server accepts for each order of the examples', async (context) => {
    const { cases } = JSON.parse(readFileSync(path('../domain-examples/order-total.json'), 'utf8'))
    const examples = cases.filter(({ input, expected }) => input.fulfillment === 'DELIVERY' && !expected.errors && input.store.delivery?.fee === 500 && input.store.minimumOrder === 2000)
    assert.ok(examples.length > 2)
    for (const { id, input, expected } of examples) {
      const { page } = await checkoutOf(context, { store: 'exemplos', lines: input.items.map((item, index) => line(String(index), item.productId, 1, item)) })
      assert.equal(centsOf(await page.locator('#order-sum .total dd').innerText()), expected.total, id)
    }
  })

  test('below the minimum starts as a pickup, and is never sent', async (context) => {
    const { page, orders, send, fill } = await openDelivery(context, FIXED, [line('water', 'agua', 400)])
    assert.ok(await page.getByRole('radio', { name: 'Retirada' }).isChecked())

    await choose(page, 'Entrega')
    await page.getByLabel('Bairro').fill('Centro')
    await fillAddress(page)
    await fill()
    await send.click()
    await page.waitForFunction(() => document.activeElement.id === 'cart-notices')
    assert.deepEqual(orders, [])
  })

  test('is chosen with the keyboard, and the focus is visible', async (context) => {
    const { page } = await openDelivery(context, FIXED, pizzas)

    await page.getByRole('radio', { name: 'Entrega' }).focus()
    await page.keyboard.press('ArrowRight')
    assert.ok(await page.getByRole('radio', { name: 'Retirada' }).isChecked())
    assert.ok(await page.locator('#pickup').isVisible())
    assert.equal(await page.locator('.segmented label').last().evaluate((label) => `${getComputedStyle(label).outlineStyle} ${getComputedStyle(label).outlineWidth}`), 'solid 2px')
  })
})

describe('payment', { concurrency: 3 }, () => {
  test('in cash says the change, and sends the value', async (context) => {
    const { page, orders, send, fill, confirmation } = await checkoutOf(context, { store: FIXED, lines: pizzas, answers: [answer(received.response)] })
    await fill()
    assert.ok(await page.getByLabel('Troco para quanto?').isHidden())

    await choose(page, 'Dinheiro')
    await page.getByLabel('Troco para quanto?').fill('100')
    assert.equal(await messageOf(page, 'change'), 'Seu troco será R$ 58,00.')
    assert.deepEqual(await violationsOf(page), [])
    await send.click()
    await confirmation.waitFor()

    assert.deepEqual(orders[0].body.payment, { method: 'CASH', changeFor: 10000 })
    assertFollowsContract(orders[0].body)
  })

  test('in cash without a value sends no change', async (context) => {
    const { page, orders, send, fill, confirmation } = await checkoutOf(context, { store: FIXED, lines: pizzas, answers: [answer(received.response)] })
    await fill()
    await choose(page, 'Dinheiro')
    await send.click()
    await confirmation.waitFor()

    assert.deepEqual(orders[0].body.payment, { method: 'CASH' })
  })

  test('with a change below the total, or that is not a number, is not sent', async (context) => {
    const { page, orders, send, fill } = await checkoutOf(context, { store: FIXED, lines: pizzas, isPickup: true })
    await fill()
    await choose(page, 'Dinheiro')

    for (const value of ['41,99', 'cem', '0']) {
      await page.getByLabel('Troco para quanto?').fill(value)
      await send.click()
      assert.equal(await messageOf(page, 'change'), 'Informe R$ 42,00 ou mais.', value)
      assert.equal(await textOf(page.locator('#field-errors')), 'Corrija 1 campo para enviar Troco para quanto? (opcional)')
    }

    await page.getByLabel('Troco para quanto?').fill('45')
    await choose(page, 'Entrega')
    await page.getByLabel('Bairro').fill('Centro')
    await fillAddress(page)
    await send.click()
    assert.equal(await messageOf(page, 'change'), 'Informe R$ 47,00 ou mais.', 'the fee made the total higher')
    assert.deepEqual(orders, [])
  })

  test('by card forgets the change that was typed', async (context) => {
    const { page, orders, send, fill, confirmation } = await checkoutOf(context, { store: FIXED, lines: pizzas, answers: [answer(received.response)] })
    await fill()
    await choose(page, 'Dinheiro')
    await page.getByLabel('Troco para quanto?').fill('10')
    await choose(page, 'Cartão')
    await send.click()
    await confirmation.waitFor()

    assert.deepEqual(orders[0].body.payment, { method: 'CARD' })
  })

  test('appears in the confirmation, with how the order arrives', async (context) => {
    const order = JSON.parse(received.response.body)
    const sent = { ...order, fulfillment: 'DELIVERY', deliveryFee: 500, total: order.total + 500, payment: { ...order.payment, method: 'CARD' } }
    const { page, send, fill, confirmation } = await checkoutOf(context, { store: FIXED, lines: pizzas, answers: [answer({ ...received.response, body: JSON.stringify(sent) })] })
    await fill()
    await send.click()
    await confirmation.waitFor()

    assert.deepEqual((await page.locator('[data-sent]:visible').allInnerTexts()).map((text) => text.trim()), ['Entrega no endereço que você informou', 'Cartão na entrega'])
    assert.match(await textOf(page.locator('#sent-sum')), /Entrega R\$ 5,00 Total/)
  })
})

describe('wrong fields', { concurrency: 3 }, () => {
  test('are all said at once, with a link to each, and nothing is sent', async (context) => {
    const { page, orders, send } = await openDelivery(context, BY_NEIGHBORHOOD, bowls)
    await page.getByLabel('Celular').fill('(16) 9912')
    await send.click()

    const summary = page.locator('#field-errors')
    assert.equal(await textOf(summary), 'Corrija 5 campos para enviar Bairro Rua Número Nome Celular')
    assert.ok(await summary.evaluate((element) => element === document.activeElement))
    const messages = { neighborhood: 'Informe o bairro.', street: 'Informe a rua.', number: 'Informe o número, ou s/n.', name: 'Informe seu nome.', phone: 'Informe o DDD e os 9 números.' }
    for (const [field, message] of Object.entries(messages)) {
      assert.equal(await messageOf(page, field), message)
      assert.equal(await page.locator(`#${field}`).getAttribute('aria-invalid'), 'true')
    }
    assert.deepEqual(await violationsOf(page), [])
    await page.screenshot({ path: path('dist-pages/checkout-wrong-390.png') })
    assert.deepEqual(orders, [])

    await summary.getByRole('link', { name: 'Número' }).click()
    assert.equal(await page.evaluate('document.activeElement.id'), 'number')
    const { y } = await page.locator('#number').boundingBox()
    assert.ok(y >= 56 && y < 750, `${y}`)
    assert.ok(!page.url().includes('#'))
  })

  test('of the address that the server refuses appear in their fields', async (context) => {
    const refusal = problem(400, 'VALIDATION_FAILED', [{ code: 'INVALID_FIELD', path: 'address.street' }, { code: 'INVALID_FIELD', path: 'customer.phone' }])
    const { page, send, fill } = await openDelivery(context, BY_NEIGHBORHOOD, bowls, { answers: [answer(refusal)] })
    await page.getByLabel('Bairro').selectOption('Centro')
    await fillAddress(page)
    await fill(customer)
    await send.click()

    await page.locator('#field-errors .notice').waitFor()
    assert.equal(await textOf(page.locator('#field-errors')), 'Corrija 2 campos para enviar Rua Celular')
    assert.equal(await page.getByLabel('Rua').inputValue(), address.street)
  })
})

test('the delivery fits a phone with letters of twice the size', async (context) => {
  const { page } = await openDelivery(context, BY_NEIGHBORHOOD, bowls)
  await page.evaluate('document.documentElement.style.fontSize = "200%"')
  assert.equal(await page.evaluate('document.documentElement.scrollWidth'), PHONE)
})
