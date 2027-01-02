import assert from 'node:assert/strict'
import { describe, test } from 'node:test'
import { open, path, site, violationsOf } from './site.mjs'

const CUP = 'roxo-gelado-aberta/products/acai-no-copo'
const plain = (text) => text.replaceAll('\u00a0', ' ')
const textOf = async (locator) => plain(await locator.innerText()).replace(/\s+/g, ' ').trim()
const lines = (page) => page.locator('.line')
const notices = (page) => page.locator('#notices')
const goOn = (page) => page.locator('#send button')
const add = (page) => page.locator('.add-bar .button')
const line = (id, productId, unitPrice, item = {}) => ({ id, item: { productId, options: [], quantity: 1, ...item }, unitPrice, names: {}, hasNote: false })

async function openCart(context, store, saved, options) {
  const page = await open(context, `${store}/cart`, options)
  await page.evaluate(([key, all]) => localStorage.setItem(key, JSON.stringify({ version: 1, savedAt: Date.now(), lines: all })), [`menulabs-cart:${store}`, saved])
  await page.reload({ waitUntil: 'networkidle' })
  await page.evaluate(() => {
    window.orders = []
    document.addEventListener('order-ready', (event) => {
    event.preventDefault()
    window.orders.push(event.detail)
  })
  })
  return page
}
const ordersOf = (page) => page.evaluate(() => window.orders)

/** Presses the button even when it is off, and sends the form as the keyboard would. */
async function insist(page) {
  await goOn(page).click({ force: true })
  await page.evaluate(() => document.getElementById('cart').dispatchEvent(new SubmitEvent('submit', { cancelable: true, bubbles: true })))
}

describe('cart, in a situation that the design does not have', { concurrency: 3 }, () => {
  test('an item whose choice ended stays out of the order until it is edited', async (context) => {
    const toppings = ['banana', 'granola'].map((optionId) => ({ groupId: 'toppings', optionId, quantity: 1 }))
    const store = 'roxo-gelado-aberta-sem-banana'
    const page = await openCart(context, store, [{ ...line('cup', 'acai-no-copo', 1600, { variantId: 'small', options: toppings }), names: { 'toppings banana': 'Banana' } }, line('other', 'acai-no-copo', 2600, { variantId: 'large' })])

    assert.equal(await textOf(notices(page)), 'Falta rever uma escolha Edite para incluir no pedido: Açaí no copo.')
    assert.equal(await textOf(lines(page).first()), 'Açaí no copo 300 ml, Banana, Granola Esta escolha não vale mais R$ 16,00')
    assert.equal(await textOf(goOn(page)), 'Continuar R$ 31,00')
    assert.deepEqual(await violationsOf(page), [])
    await page.screenshot({ path: path('dist-pages/cart-choice-390.png') })
    await goOn(page).click()
    assert.deepEqual((await ordersOf(page)).map(({ items }) => items.map(({ variantId }) => variantId)), [['large']])

    await page.getByRole('link', { name: 'Editar Açaí no copo' }).first().click()
    await page.waitForURL('**item=cup')
    assert.match(await textOf(page.locator('#lost-choices')), /Tiramos Banana\./)
    await add(page).click()
    await page.waitForURL('**/cart')
    assert.equal(await textOf(lines(page).first()), 'Açaí no copo 300 ml, Granola R$ 16,00 1')
    assert.equal(await textOf(goOn(page)), 'Continuar R$ 47,00')
  })

  test('a note that was lost with its tab says so, and can be written again', async (context) => {
    const page = await open(context, CUP)
    await page.getByLabel('Alguma observação?').fill('sem amendoim')
    await add(page).click()
    await page.waitForURL('**/cart')
    assert.equal(await page.locator('.note-flag').count(), 0)

    const tab = await page.context().newPage()
    await tab.goto(`${site}/roxo-gelado-aberta/cart`, { waitUntil: 'networkidle' })
    assert.equal(await textOf(tab.locator('.note-flag')), 'A observação não ficou guardada. Edite para escrever de novo.')
    assert.deepEqual(await violationsOf(tab), [])
    await tab.screenshot({ path: path('dist-pages/cart-note-390.png') })
    await tab.getByRole('link', { name: 'Editar Açaí no copo' }).click()
    await tab.getByLabel('Alguma observação?').fill('sem amendoim')
    await add(tab).click()
    await tab.waitForURL('**/cart')
    assert.equal(await tab.locator('.note-flag').count(), 0)
    assert.ok((await textOf(lines(tab))).includes('Observação: sem amendoim'))
  })

  test('a fee that depends on the neighborhood starts at the lowest', async (context) => {
    const page = await openCart(context, 'marmita-da-lu', [line('juice', 'suco', 800, { quantity: 2 })])

    assert.equal(await textOf(page.locator('#sum')), 'Subtotal R$ 16,00 Entrega A partir de R$ 4,00 Total A partir de R$ 20,00')
    assert.equal(await textOf(goOn(page)), 'Envio quando abrir A partir de R$ 20,00')
    assert.equal(plain(await page.locator('.spoken').textContent()), 'Total A partir de R$ 20,00')
  })

  test('below the minimum of a store that only delivers, the order does not go on', async (context) => {
    const page = await openCart(context, 'forno-da-vila-so-entrega', [line('water', 'agua', 400, { quantity: 4 })])

    assert.equal(await textOf(notices(page)), 'Faltam R$ 4,00 para a entrega O mínimo é R$ 20,00 em produtos.')
    assert.ok(await goOn(page).isDisabled())
    await insist(page)
    assert.deepEqual(await ordersOf(page), [])
    await page.screenshot({ path: path('dist-pages/cart-only-delivery-390.png') })

    await page.getByRole('button', { name: 'Aumentar Água' }).click()
    assert.equal(await textOf(notices(page)), '')
    await goOn(page).click()
    assert.equal((await ordersOf(page)).length, 1)
  })

  test('a paused store keeps the order, and does not take it', async (context) => {
    const page = await openCart(context, 'roxo-gelado', [line('shake', 'shake', 1900, { quantity: 2 })])

    assert.equal(await textOf(page.locator('#store-notice')), 'A loja pausou os pedidos O envio volta quando a loja retomar. Seu pedido fica guardado neste aparelho.')
    assert.equal(await textOf(goOn(page)), 'Envio quando a loja voltar R$ 43,00')
    await insist(page)
    assert.deepEqual(await ordersOf(page), [])
    assert.deepEqual(await violationsOf(page), [])
  })

  test('with more lines than an order accepts says how many to remove', async (context) => {
    const saved = Array.from({ length: 52 }, (_, index) => ({ ...line(`water-${index}`, 'agua', 400), hasNote: true }))
    const page = await openCart(context, 'forno-da-vila', saved)

    assert.equal(await textOf(notices(page)), 'Seu pedido tem itens demais O limite é de 50 itens diferentes. Retire 2 para continuar.')
    await insist(page)
    assert.deepEqual(await ordersOf(page), [])

    for (let extra = 0; extra < 2; extra++) await page.getByRole('button', { name: 'Remover Água' }).first().click()
    assert.equal(await textOf(notices(page)), '')
    assert.equal(await textOf(goOn(page)), 'Continuar R$ 205,00')
  })

  test('a browser that keeps nothing says so, and the choices stay', async (context) => {
    const page = await open(context, CUP)
    await page.evaluate(() => {
      Storage.prototype.setItem = () => {
        throw new DOMException('Blocked', 'QuotaExceededError')
      }
    })
    await page.getByRole('radio', { name: '500 ml' }).click()
    await add(page).click()

    const notice = page.locator('#not-kept .notice')
    assert.match(await textOf(notice), /^Não conseguimos guardar o item Este navegador bloqueia o armazenamento\./)
    const { y, height } = await notice.boundingBox()
    assert.ok(y >= 0 && y + height <= 844)
    assert.ok(page.url().endsWith(CUP))
    assert.ok(await page.getByRole('radio', { name: '500 ml' }).isChecked())
    assert.deepEqual(await violationsOf(page), [])
    await page.screenshot({ path: path('dist-pages/cart-blocked-390.png') })
  })

  test('without scripts, the page says why it shows nothing, and never that the cart is empty', async (context) => {
    const page = await open(context, 'forno-da-vila/cart', { javaScriptEnabled: false })

    assert.equal(await textOf(page.locator('main')), 'Ative o JavaScript para ver seu pedido Sem ele, esta página não mostra o que você escolheu. Ver cardápio')
    await page.getByRole('link', { name: 'Ver cardápio' }).click()
    await page.waitForURL('**/forno-da-vila')
  })
})
