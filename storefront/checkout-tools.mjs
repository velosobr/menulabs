import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { open, path, site } from './site.mjs'

export const plain = (text) => text.replaceAll('\u00a0', ' ')
export const textOf = async (locator) => plain(await locator.innerText()).replace(/\s+/g, ' ').trim()

export const centsOf = (text) => Number(text.replace(/\D/g, ''))

const contract = readFileSync(path('../api-contract/openapi.yaml'), 'utf8')
const parts = { PlaceOrderRequest: { address: 'DeliveryAddress', payment: 'PaymentRequest', customer: 'Customer', items: 'OrderRequestItem' }, OrderRequestItem: { options: 'SelectedOption' } }

/** Fails when an order has a field that the contract does not know, or misses a required one. */
export function assertFollowsContract(value, schema = 'PlaceOrderRequest') {
  const [, text] = new RegExp(`\\n {4}${schema}:\\n([^]*?)\\n {4}\\w`).exec(contract)
  const known = Array.from(text.matchAll(/^ {8}(\w+):/gm), ([, name]) => name)
  const required = /^ {6}required: \[ (.*) \]/m.exec(text)[1].split(', ')
  assert.deepEqual(required.filter((name) => value[name] === undefined), [], `missing in ${schema}`)
  for (const [name, content] of Object.entries(value)) {
    assert.ok(known.includes(name), `${schema}.${name} is not in the contract`)
    const part = parts[schema]?.[name]
    if (part) for (const item of [content].flat()) assertFollowsContract(item, part)
  }
}

const contractExample = (name) => JSON.parse(readFileSync(path(`../api-contract/examples/${name}.json`), 'utf8')).value
export const answer = (response) => (route) => route.fulfill(response)
export const problem = (status, code, errors, headers) => ({ status, headers, contentType: 'application/problem+json', body: JSON.stringify({ status, title: 'Problem', code, errors }) })

const order = contractExample('tracked-order-ready-for-pickup')
export const received = { number: order.number, response: { status: 201, contentType: 'application/json', body: JSON.stringify(order) } }

export const customer = { name: 'Zulmira Quaresma', phone: '(16) 99123-4567' }

export const line = (id, productId, unitPrice, { note, ...item } = {}) => ({
  id,
  item: { productId, options: [], quantity: 1, ...item, ...(note && { note }) },
  unitPrice,
  names: {},
  hasNote: Boolean(note),
})

/** Runs in the page. */
function keepCart([store, lines]) {
  const notes = Object.fromEntries(lines.filter(({ item }) => item.note).map(({ id, item }) => [id, item.note]))
  const saved = lines.map((line) => ({ ...line, item: { ...line.item, note: undefined } }))
  localStorage.setItem(`menulabs-cart:${store}`, JSON.stringify({ version: 1, savedAt: Date.now(), lines: saved }))
  sessionStorage.setItem(`menulabs-notes:${store}`, JSON.stringify(notes))
}

/** Opens the checkout of a store with these lines in the cart. Each request of an order takes the next answer. */
export async function checkoutOf(context, { store, lines, answers = [], isReady = true, isPickup = true, ...options }) {
  const page = await open(context, `${store}/cart`, options)
  page.setDefaultTimeout(15_000)
  const keep = (slug, content) => page.evaluate(keepCart, [slug, content])
  await keep(store, lines)
  const orders = []
  const others = []
  page.on('request', (request) => {
    if (request.method() === 'POST') orders.push({ url: request.url(), key: request.headers()['idempotency-key'], body: request.postDataJSON() })
    else others.push(`${request.url()} ${JSON.stringify(request.headers())}`)
  })
  await page.route('**/api/**', (route) => answers.shift()(route))
  await page.goto(`${site}/${store}/checkout`, { waitUntil: isReady ? 'networkidle' : 'commit' })
  const send = page.getByRole('button', { name: 'Enviar pedido' })
  const fill = async ({ name, phone } = customer) => {
    const pickup = page.getByRole('radio', { name: 'Retirada' })
    if (isPickup && (await pickup.count())) await pickup.check()
    await page.getByLabel('Nome').fill(name)
    await page.getByLabel('Celular').fill(phone)
  }
  const cartOf = (slug) => page.evaluate((key) => JSON.parse(localStorage.getItem(key) ?? '{"lines":[]}').lines, `menulabs-cart:${slug}`)
  return { page, orders, others, send, fill, keep, cartOf, confirmation: page.getByRole('heading', { name: 'Pedido recebido' }) }
}
