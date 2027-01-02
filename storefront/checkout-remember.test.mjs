import assert from 'node:assert/strict'
import { describe, test } from 'node:test'
import { answer, checkoutOf, customer, line, problem, received, textOf } from './checkout-tools.mjs'
import { path, site, violationsOf } from './site.mjs'

const STORE = 'marmita-da-lu-aberta'
const lines = [line('bowl', 'tigela', 2400)]
const DAY = 24 * 60 * 60 * 1000
const remembered = { name: customer.name, phone: customer.phone, neighborhood: 'jardim', street: 'Rua das Acácias', number: '120', complement: 'Apto 32' }
const delivered = answer({ ...received.response, body: JSON.stringify({ ...JSON.parse(received.response.body), fulfillment: 'DELIVERY' }) })

const option = (page) => page.getByLabel('Lembrar meus dados neste aparelho')
const notice = (page) => page.locator('#remembered')
const storedIn = (page, store = STORE) => page.evaluate((key) => JSON.parse(localStorage.getItem(key)), `menulabs-customer:${store}`)
const everything = (page) => page.evaluate(() => JSON.stringify([{ ...localStorage }, { ...sessionStorage }, document.cookie, location.href, history.state]))

async function filled(context, { isPickup = false, ...options } = {}) {
  const checkout = await checkoutOf(context, { store: STORE, lines, isPickup, answers: [delivered, delivered], ...options })
  const { page, fill } = checkout
  await fill()
  if (!isPickup) {
    await page.getByLabel('Bairro').selectOption('Jardim')
    for (const [label, text] of [['Rua', remembered.street], ['Número', remembered.number], ['Complemento (opcional)', remembered.complement]]) await page.getByLabel(label, { exact: true }).fill(text)
  }
  const sendAll = async () => {
    await checkout.send.click()
    await checkout.confirmation.waitFor()
  }
  const comeBack = async (store = STORE) => {
    await checkout.keep(store, lines)
    await page.goto(`${site}/${store}/checkout`, { waitUntil: 'networkidle' })
  }
  return { ...checkout, sendAll, comeBack }
}

/** Keeps the data of an order that was sent `age` milliseconds ago. */
const keepData = (page, fields, age = 0) => page.evaluate(([key, saved]) => localStorage.setItem(key, JSON.stringify(saved)), [`menulabs-customer:${STORE}`, { savedAt: Date.now() - age, fields }])

describe('remembered data', { concurrency: 3 }, () => {
  test('does not exist without asking', async (context) => {
    const { page, sendAll, comeBack } = await filled(context)
    assert.equal(await option(page).isChecked(), false)
    await sendAll()

    const kept = await everything(page)
    for (const value of ['Zulmira', '99123', 'Acácias', 'Apto 32']) assert.ok(!kept.includes(value), value)
    await comeBack()
    assert.equal(await page.getByLabel('Nome').inputValue(), '')
    assert.ok(await notice(page).isHidden())
  })

  test('comes back in the next order, with a notice, and never has the payment', async (context) => {
    const { page, orders, sendAll, comeBack } = await filled(context)
    await option(page).check()
    await page.getByRole('radio', { name: 'Dinheiro' }).check()
    await page.getByLabel('Troco para quanto?').fill('777')
    await sendAll()
    assert.deepEqual((await storedIn(page)).fields, remembered)
    assert.ok(!(await everything(page)).includes('777'))

    await comeBack()
    assert.equal(await textOf(notice(page)), 'Dados lembrados neste aparelho Confira se continuam certos. Apagar deste aparelho')
    assert.ok(await option(page).isChecked())
    assert.match(await textOf(page.locator('#order-sum')), /Entrega R\$ 7,00 Total R\$ 31,00$/)
    assert.deepEqual(await violationsOf(page), [])
    await page.screenshot({ path: path('dist-pages/checkout-remembered-390.png') })
    await sendAll()
    assert.deepEqual(orders[1].body.address, orders[0].body.address)
    assert.deepEqual(orders[1].body.customer, orders[0].body.customer)
  })

  for (const [situation, fail] of Object.entries({ 'was refused': answer(problem(400, 'VALIDATION_FAILED', [{ code: 'INVALID_FIELD', path: 'customer.phone' }])), 'did not arrive': (route) => route.abort() })) {
    test(`is not kept when the order ${situation}`, async (context) => {
      const { page, send } = await filled(context, { answers: [fail] })
      await option(page).check()
      await send.click()
      await page.locator('.notice.error:visible').first().waitFor()
      assert.equal(await storedIn(page), null)
    })
  }

  test('that does not fit in the device never hides the confirmation', async (context) => {
    const { page, sendAll } = await filled(context)
    await option(page).check()
    await page.evaluate(() => {
      const keep = Storage.prototype.setItem
      Storage.prototype.setItem = function (key, value) {
        if (key.startsWith('menulabs-customer:')) throw new DOMException('Full', 'QuotaExceededError')
        keep.call(this, key, value)
      }
    })
    await sendAll()
    assert.equal(await storedIn(page), null)
  })

  test('is erased at once, also from the fields', async (context) => {
    const { page, comeBack } = await filled(context)
    await keepData(page, remembered)
    await comeBack()
    await page.getByRole('button', { name: 'Apagar deste aparelho' }).click()

    assert.equal(await storedIn(page), null)
    for (const field of Object.keys(remembered)) assert.equal(await page.locator(`#${field}`).inputValue(), '', field)
    assert.equal(await option(page).isChecked(), false)
    assert.ok(await notice(page).isHidden())
    assert.equal(await page.evaluate('document.activeElement.id'), 'name')
    assert.match(await textOf(page.locator('#order-sum')), /A partir de R\$ 28,00$/)
  })

  test('is erased when the customer turns the option off, and what is in the fields stays for this order', async (context) => {
    const { page, comeBack, sendAll } = await filled(context)
    await keepData(page, remembered)
    await comeBack()
    await option(page).uncheck()

    assert.equal(await storedIn(page), null)
    assert.equal(await page.getByLabel('Nome').inputValue(), customer.name)
    await sendAll()
    assert.equal(await storedIn(page), null)
  })

  test('of a store is not in another', async (context) => {
    const { page, keep } = await filled(context)
    await keepData(page, remembered)
    await keep('sabor-da-serra', [line('cup', 'copinho', 1000)])
    await page.goto(`${site}/sabor-da-serra/checkout`, { waitUntil: 'networkidle' })
    assert.equal(await page.getByLabel('Nome').inputValue(), '')
    assert.ok(await notice(page).isHidden())
  })

  test('lasts 90 days, and then leaves the device on any page', async (context) => {
    const { page, comeBack } = await filled(context)
    await keepData(page, remembered, 89 * DAY)
    await comeBack()
    assert.equal(await page.getByLabel('Nome').inputValue(), customer.name)

    await keepData(page, remembered, 91 * DAY)
    await page.goto(`${site}/forno-da-vila`, { waitUntil: 'networkidle' })
    assert.equal(await storedIn(page), null)
  })

  test('that cannot be read is ignored, and a neighborhood that left is asked again', async (context) => {
    const { page, comeBack } = await filled(context)
    for (const broken of ['{', '[]', '{"savedAt":1}', '{"savedAt":9999999999999,"fields":null}', '{"savedAt":9999999999999,"fields":{"name":{"a":1},"payment":"CASH"}}']) {
      await page.evaluate(([key, text]) => localStorage.setItem(key, text), [`menulabs-customer:${STORE}`, broken])
      await comeBack()
      assert.equal(await page.getByLabel('Nome').inputValue(), '', broken)
      assert.ok(await page.locator('#order').isVisible())
    }
    await keepData(page, { ...remembered, neighborhood: 'vila-nova' })
    await comeBack()
    assert.equal(await page.getByLabel('Bairro').inputValue(), '')
    assert.equal(await page.getByLabel('Rua').inputValue(), remembered.street)
  })

  test('keeps the address when the next order is a pickup, and a new address that was not sent stays out', async (context) => {
    const { page, comeBack, sendAll } = await filled(context, { answers: [answer(received.response)] })
    await keepData(page, remembered)
    await comeBack()
    await page.getByLabel('Rua').fill('Outra rua')
    await page.getByRole('radio', { name: 'Retirada' }).check()
    await page.getByLabel('Nome').fill('Zulmira Q.')
    await sendAll()
    assert.deepEqual((await storedIn(page)).fields, { ...remembered, name: 'Zulmira Q.' })
  })
})
