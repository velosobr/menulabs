import assert from 'node:assert/strict'
import { randomInt } from 'node:crypto'
import { test } from 'node:test'
import { chromium } from 'playwright-core'

const site = process.env.MENULABS_BFF_URL ?? 'http://127.0.0.1:8081'
const storeId = 'b0a5a270-0000-4000-8000-000000000027'
const otherStoreId = 'b0a5a270-0000-4000-8000-000000000028'

async function ordersOf(id, customerName) {
  const answer = await fetch(`${site}/api/stores/${id}/queue`)
  assert.equal(answer.status, 200)
  return (await answer.json()).orders.filter(({ customer }) => customer.name === customerName)
}

test('an order made in the browser is saved by the backend, once and only in its store', async (context) => {
  const customerName = `Zulmira Quaresma ${randomInt(1_000_000)}`
  const browser = await chromium.launch({ channel: 'chrome' })
  context.after(() => browser.close())
  const page = await browser.newPage({ viewport: { width: 390, height: 844 } })
  page.setDefaultTimeout(15_000)

  await page.goto(`${site}/brasa-27/checkout`)
  await page.getByLabel('Nome').fill(customerName)
  await page.getByLabel('Celular').fill('(16) 99123-4567')
  await page.getByRole('button', { name: 'Enviar pedido' }).dblclick({ force: true })
  await page.getByRole('heading', { name: 'Pedido recebido' }).waitFor()
  const confirmed = await page.getByRole('heading', { name: /^Pedido \d+$/ }).textContent()

  const saved = await ordersOf(storeId, customerName)
  assert.equal(saved.length, 1)
  const [{ number, status, fulfillment, total, customer, items, payment }] = saved
  assert.equal(confirmed, `Pedido ${number}`)
  assert.deepEqual({ status, fulfillment, total, method: payment.method }, { status: 'RECEIVED', fulfillment: 'PICKUP', total: 2200, method: 'CARD' })
  assert.deepEqual(items.map(({ productName, quantity }) => [productName, quantity]), [['X-salada', 1]])
  assert.equal(customer.phone, '+5516991234567')
  assert.deepEqual(await ordersOf(otherStoreId, customerName), [])
})
