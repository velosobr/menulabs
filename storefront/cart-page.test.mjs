import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { describe, test } from 'node:test'
import { browser, image, open, path, PHONE, site, violationsOf } from './site.mjs'

const CUP = 'roxo-gelado-aberta/products/acai-no-copo'
const readJson = (name) => JSON.parse(readFileSync(path(name), 'utf8'))
const plain = (text) => text.replaceAll('\u00a0', ' ')
const textOf = async (locator) => plain(await locator.innerText()).replace(/\s+/g, ' ')
const lines = (page) => page.locator('.line')
const button = (page, name) => page.getByRole('button', { name, exact: true })
const goOn = (page) => page.locator('#send button')
const bar = (page) => page.locator('#cart-bar')
const sumOf = (page) => textOf(page.locator('#sum'))

const collectOrders = () => {
  window.orders = []
  document.addEventListener('order-ready', (event) => {
    event.preventDefault()
    window.orders.push(event.detail)
  })
}
const ordersOf = (page) => page.evaluate(() => window.orders)

const add = async (page) => {
  await page.locator('.add-bar .button').click()
  await page.waitForURL('**/cart')
}

/** Goes from the products to the cart, as a customer. */
async function fill(page, store, products) {
  for (const [product, units = 1, note] of products) {
    await page.goto(`${site}/${store}/products/${product}`)
    for (let unit = 1; unit < units; unit++) await button(page, 'Aumentar quantidade').click()
    if (note) await page.getByLabel('Alguma observação?').fill(note)
    await add(page)
  }
}

async function openCart(context, store, products, options) {
  const page = await open(context, `${store}/cart`, options)
  await fill(page, store, products)
  await page.evaluate(collectOrders)
  return page
}

async function newTab(context, page, address) {
  const tab = await page.context().newPage()
  context.after(() => tab.close())
  await tab.route('**/sample-images/**', (route) => route.fulfill({ contentType: 'image/svg+xml', body: image }))
  await tab.goto(`${site}/${address}`, { waitUntil: 'networkidle' })
  return tab
}

describe('cart', { concurrency: 3 }, () => {
  test('shows what was assembled, with the choices, the note and the total', async (context) => {
    const page = await open(context, CUP)
    await page.getByRole('radio', { name: '500 ml' }).click()
    for (const name of ['Granola', 'Banana', 'Morango', 'Kiwi']) await page.getByRole('checkbox', { name }).click()
    await button(page, 'Aumentar quantidade').click()
    await page.getByLabel('Alguma observação?').fill('pouco gelo')
    await add(page)

    assert.equal(await textOf(lines(page)), 'Açaí no copo 500 ml, Granola, Banana, Morango, Kiwi. Observação: pouco gelo R$ 44,00 2')
    assert.equal(await sumOf(page), 'Subtotal R$ 44,00 Entrega R$ 5,00 Total R$ 49,00')
    assert.equal(await textOf(goOn(page)), 'Continuar R$ 49,00')
    assert.equal(plain(await page.locator('.spoken').textContent()), 'Total R$ 49,00')
    assert.ok((await lines(page).locator('img').evaluate((photo) => photo.decode().then(() => photo.naturalWidth))) > 0)
    assert.deepEqual(await violationsOf(page), [])
  })

  test('survives the reload, and the browser that closes and opens again', async (context) => {
    const page = await openCart(context, 'forno-da-vila', [['marguerita', 2, 'sem manjericão'], ['agua']])
    const before = await textOf(page.locator('#lines'))
    assert.match(before, /^Marguerita Observação: sem manjericão R\$ 84,00 2 Água R\$ 4,00 1$/)

    await page.reload({ waitUntil: 'networkidle' })
    assert.equal(await textOf(page.locator('#lines')), before)

    const other = await newTab(context, page, 'forno-da-vila/cart')
    assert.equal(await lines(other).count(), 2)
    assert.equal(await sumOf(other), 'Subtotal R$ 88,00 Entrega R$ 5,00 Total R$ 93,00')
  })

  test('of a store has nothing of another', async (context) => {
    const page = await openCart(context, 'forno-da-vila', [['marguerita']])

    await page.goto(`${site}/roxo-gelado-aberta/cart`, { waitUntil: 'networkidle' })
    assert.equal(await lines(page).count(), 0)
    assert.match(await textOf(page.locator('#empty-cart')), /^Seu pedido começa no cardápio Escolha um produto e ele aparece aqui\. Ver cardápio$/)
    assert.ok(await page.locator('#cart').isHidden())
    assert.deepEqual(await violationsOf(page), [])

    await page.goto(`${site}/roxo-gelado-aberta`)
    assert.ok(await bar(page).isHidden())
    await page.goto(`${site}/forno-da-vila/cart`)
    assert.equal(await lines(page).count(), 1)
  })

  test('follows the other tabs', async (context) => {
    const page = await openCart(context, 'forno-da-vila', [['agua']])
    const store = await newTab(context, page, 'forno-da-vila')
    const other = await newTab(context, page, 'forno-da-vila/cart')

    await button(other, 'Aumentar Água').click()

    await page.locator('.stepper b', { hasText: '2' }).waitFor()
    await bar(store).getByText('R$ 8,00').waitFor()
    await button(page, 'Aumentar Água').click()
    await other.locator('.stepper b', { hasText: '3' }).waitFor()
  })

  test('changes the units from 1 to 50 with the keyboard, and keeps the focus on the button', async (context) => {
    const page = await openCart(context, 'forno-da-vila', [['agua', 2]])

    await button(page, 'Diminuir Água').focus()
    await page.keyboard.press('Enter')
    assert.equal(await sumOf(page), 'Subtotal R$ 4,00 Entrega R$ 5,00 Total R$ 9,00')
    assert.equal(await button(page, 'Diminuir Água').getAttribute('aria-disabled'), 'true')
    await page.keyboard.press('Enter')
    assert.equal(await lines(page).locator('.stepper b').innerText(), '1')

    await page.keyboard.press('Tab')
    for (let unit = 1; unit < 53; unit++) await page.keyboard.press('Enter')
    assert.equal(await lines(page).locator('.stepper b').innerText(), '50')
    assert.equal(await sumOf(page), 'Subtotal R$ 200,00 Entrega R$ 5,00 Total R$ 205,00')
    assert.equal(await page.evaluate('document.activeElement.getAttribute("aria-label")'), 'Aumentar Água')
    assert.equal(await page.evaluate('document.activeElement.tabIndex'), 0)
  })

  test('below the minimum says how much is missing, and goes on because the store has pickup', async (context) => {
    const page = await openCart(context, 'forno-da-vila', [['agua', 4]])

    assert.equal(await textOf(page.locator('#notices')), 'Faltam R$ 4,00 para a entrega O mínimo é R$ 20,00 em produtos. Para retirar na loja, não há mínimo.')
    assert.equal(await sumOf(page), 'Subtotal R$ 16,00 Entrega R$ 5,00 Total R$ 21,00')
    assert.ok(await goOn(page).isEnabled())
    assert.deepEqual(await violationsOf(page), [])
    await page.screenshot({ path: path('dist-pages/cart-minimum-390.png') })

    await button(page, 'Aumentar Água').click()
    assert.equal(await page.locator('#notices .notice').count(), 0)
  })

  test('of a store that only has pickup has no fee and no minimum', async (context) => {
    const page = await openCart(context, 'sabor-da-serra', [['copinho']])

    assert.equal(await sumOf(page), 'Subtotal R$ 10,00 Retirada Grátis Total R$ 10,00')
    assert.equal(await page.locator('#notices .notice').count(), 0)
    assert.ok(await goOn(page).isEnabled())
  })

  test('hands over the order in the format of the contract, as many times as the customer asks', async (context) => {
    const page = await openCart(context, 'forno-da-vila', [['marguerita', 2, 'sem manjericão'], ['agua']])

    await goOn(page).click()

    const [order] = await ordersOf(page)
    assert.deepEqual(order, {
      items: [{ productId: 'marguerita', options: [], quantity: 2, note: 'sem manjericão' }, { productId: 'agua', options: [], quantity: 1 }],
      subtotal: 8800,
    })
    const [, schema] = /\n {4}OrderRequestItem:\n([^]*?)\n {4}\w/.exec(readFileSync(path('../api-contract/openapi.yaml'), 'utf8'))
    const allowed = Array.from(schema.matchAll(/^ {8}(\w+):/gm), ([, name]) => name)
    assert.deepEqual(allowed, ['productId', 'variantId', 'options', 'quantity', 'note'])
    for (const item of order.items) assert.deepEqual(Object.keys(item).filter((name) => !allowed.includes(name)), [])
  })

  test('leaves an icon in the place of a photo that fails, and shows the others', async (context) => {
    const page = await open(context, 'forno-da-vila/cart')
    await fill(page, 'forno-da-vila', [['quatro-queijos'], ['marguerita'], ['agua']])

    await page.waitForFunction(() => document.querySelectorAll('.line img').length === 1 && document.querySelector('.line img').naturalWidth > 0)
    assert.deepEqual(await lines(page).evaluateAll((all) => all.map((line) => line.querySelector('.photo svg').classList.value)), ['icon missing', 'icon missing', 'icon no-photo'])
    assert.ok(await lines(page).first().locator('.missing').isVisible())
  })

  test('shows the texts of the customer and of the store as text', async (context) => {
    const note = '<img src=x onerror="document.title=1">{price}'
    const page = await openCart(context, 'hostil', [['hostil', 1, note]])

    assert.ok((await lines(page).innerText()).includes(note))
    assert.ok((await lines(page).locator('h2').innerText()).startsWith('<script>'))
    assert.equal(await page.title(), 'Seu pedido')
  })

  test('keeps the note only in the tab, and never sends or prints it', async (context) => {
    const page = await open(context, 'forno-da-vila')
    const seen = []
    page.on('request', (request) => seen.push(`${request.url()} ${JSON.stringify(request.headers())} ${request.postData()}`))
    page.on('console', (message) => seen.push(message.text()))
    await fill(page, 'forno-da-vila', [['marguerita', 1, 'sou alérgica a camarão']])
    await goOn(page).click()
    await page.waitForURL('**/checkout')
    await page.goto(`${site}/forno-da-vila`)

    const kept = await page.evaluate(async () =>
      JSON.stringify([{ ...localStorage }, document.cookie, await indexedDB.databases(), await caches.keys(), history.state, location.href]),
    )
    assert.ok(kept.includes('marguerita'))
    assert.ok(seen.length > 0)
    assert.ok(!decodeURIComponent([kept, ...seen].join('\n')).includes('camarão'))
  })

  test('has the total that the server accepts for each order of the examples', async (context) => {
    const { cases } = readJson('../domain-examples/order-total.json')
    const orders = cases.filter(({ id }) => ['delivery-with-fixed-fee', 'several-lines', 'equal-to-minimum', 'quantity-at-the-limit'].includes(id))
    assert.equal(orders.length, 4)
    const page = await open(context, 'exemplos/cart')
    for (const { id, input, expected } of orders) {
      await page.evaluate((items) => {
        const saved = items.map((item, index) => ({ id: String(index), item, unitPrice: 1, names: {}, hasNote: false }))
        localStorage.setItem('menulabs-cart:exemplos', JSON.stringify({ version: 1, savedAt: Date.now(), lines: saved }))
      }, input.items)
      await page.reload()
      await lines(page).first().waitFor()
      const { settings } = JSON.parse(await page.locator('#cart-data').getAttribute('data-menu'))
      assert.equal(settings.delivery.fee, input.store.delivery.fee, id)
      const cents = plain(await page.locator('#sum .total dd').innerText()).replace(/\D/g, '')
      assert.equal(Number(cents), expected.total, id)
    }
  })
})

for (const width of [PHONE, 1280]) {
  test(`the full cart fits the screen at ${width} px, also with letters of twice the size`, async (context) => {
    const page = await openCart(context, 'brasa-27', [['lanche-0'], ['acompanhamento-0', 2], ['bebida-0', 1, 'sem gelo, com o canudo separado']], { width })
    await page.waitForFunction(() => [...document.querySelectorAll('.line img')].filter(({ naturalWidth }) => naturalWidth > 0).length === 3)
    await page.screenshot({ path: path(`dist-pages/cart-${width}.png`) })
    assert.deepEqual(await violationsOf(page), [])
    const send = await goOn(page).boundingBox()
    assert.ok(send.y + send.height <= 844)

    await page.evaluate('document.documentElement.style.fontSize = "200%"')
    assert.equal(await page.evaluate('document.documentElement.scrollWidth'), width)
  })
}

describe('bar of the cart', () => {
  test('shows the units and the subtotal, leads to the cart, and is right when the customer comes back', async (context) => {
    const page = await open(context, 'forno-da-vila')
    assert.ok(await bar(page).isHidden())

    await fill(page, 'forno-da-vila', [['marguerita', 2], ['agua']])
    await page.goto(`${site}/forno-da-vila`)
    assert.equal(await textOf(bar(page)), '3 Ver carrinho R$ 88,00')
    const { y, height } = await bar(page).boundingBox()
    assert.equal(y + height, 844)
    assert.deepEqual(await violationsOf(page), [])
    await page.screenshot({ path: path('dist-pages/cart-bar-390.png') })

    await bar(page).getByRole('link').click()
    await page.waitForURL('**/forno-da-vila/cart')
    await button(page, 'Diminuir Marguerita').click()
    await page.goBack()
    await bar(page).getByText('R$ 46,00').waitFor()

    await page.evaluate(() => {
      localStorage.clear()
      window.dispatchEvent(new PageTransitionEvent('pageshow', { persisted: true }))
    })
    assert.ok(await bar(page).isHidden(), 'A page that the browser kept in memory is old')
  })

  test('stays at the bottom of a menu that is shorter than the screen', async (context) => {
    const page = await open(context, 'sabor-da-serra', { height: 1600 })
    await fill(page, 'sabor-da-serra', [['copinho']])
    await page.goto(`${site}/sabor-da-serra`)

    const { y, height } = await bar(page).boundingBox()
    assert.equal(y + height, 1600)
  })
})

test('an open cart follows the menu without losing what the customer did', async (context) => {
  const page = await browser.newPage({ viewport: { width: PHONE, height: 844 } })
  context.after(() => page.close())
  await page.clock.install()
  await fill(page, 'roxo-gelado-aberta', [['acai-no-copo', 1, 'pouco gelo']])
  await button(page, 'Aumentar Açaí no copo').click()
  await page.route('**/roxo-gelado-aberta/cart', async (route) => {
    const changed = await route.fetch({ url: `${site}/roxo-gelado-aberta-fechada/cart` })
    return route.fulfill({ response: changed, body: (await changed.text()).replaceAll('roxo-gelado-aberta-fechada', 'roxo-gelado-aberta') })
  })

  await page.clock.runFor(60_000)
  await goOn(page).getByText('Envio quando abrir').waitFor()

  assert.ok(await goOn(page).isDisabled())
  assert.equal(await textOf(lines(page)), 'Açaí no copo 300 ml. Observação: pouco gelo R$ 32,00 2')
  assert.equal(await textOf(goOn(page)), 'Envio quando abrir R$ 37,00')
  assert.equal(await page.evaluate('document.activeElement.getAttribute("aria-label")'), 'Aumentar Açaí no copo')
})
