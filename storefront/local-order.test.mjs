import assert from 'node:assert/strict'
import { randomInt } from 'node:crypto'
import { test } from 'node:test'
import { chromium } from 'playwright-core'
import { placeOrder, site } from './customer.mjs'

const storeId = 'b0a5a270-0000-4000-8000-000000000027'
const otherStoreId = 'b0a5a270-0000-4000-8000-000000000028'

async function signIn() {
  const answer = await fetch(`${site}/api/auth/sessions`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email: 'dono@example.com', password: 'example-password', refreshTokenDelivery: 'BODY' }),
  })
  assert.equal(answer.status, 200)
  return (await answer.json()).accessToken
}

async function ordersOf(id, customerName, accessToken) {
  const answer = await fetch(`${site}/api/stores/${id}/queue`, { headers: { Authorization: `Bearer ${accessToken}` } })
  assert.equal(answer.status, 200)
  return (await answer.json()).orders.filter(({ customer }) => customer.name === customerName)
}

test('an order made in the browser is saved by the backend, once and only in its store', async (context) => {
  const customerName = `Zulmira Quaresma ${randomInt(1_000_000)}`
  const browser = await chromium.launch({ channel: 'chrome' })
  context.after(() => browser.close())

  const confirmed = await placeOrder(browser, { store: 'brasa-27', name: customerName })

  const accessToken = await signIn()
  const saved = await ordersOf(storeId, customerName, accessToken)
  assert.equal(saved.length, 1)
  const [{ number, status, fulfillment, total, customer, items, payment }] = saved
  assert.equal(confirmed.number, number)
  assert.deepEqual({ status, fulfillment, total, method: payment.method }, { status: 'RECEIVED', fulfillment: 'PICKUP', total: 2200, method: 'CARD' })
  assert.deepEqual(items.map(({ productName, quantity }) => [productName, quantity]), [['X-salada', 1]])
  assert.equal(customer.phone, '+5516991234567')
  assert.deepEqual(await ordersOf(otherStoreId, customerName, accessToken), [])
})
