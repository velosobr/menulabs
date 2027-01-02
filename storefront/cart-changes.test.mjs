import assert from 'node:assert/strict'
import { describe, test } from 'node:test'
import { open, path, PHONE, site, violationsOf } from './site.mjs'

const CUP = 'roxo-gelado-aberta/products/acai-no-copo'
const BURGER = 'brasa-27/products/duplo-bacon'
const plain = (text) => text.replaceAll('\u00a0', ' ')
const textOf = async (locator) => plain(await locator.innerText()).replace(/\s+/g, ' ').trim()
const lines = (page) => page.locator('.line')
const notices = (page) => page.locator('#notices')
const undo = (page) => page.locator('#undo')
const button = (page, name) => page.getByRole('button', { name, exact: true })
const edit = (page, name) => page.getByRole('link', { name: `Editar ${name}`, exact: true })
const goOn = (page) => page.locator('#send button')
const save = (page) => page.locator('.add-bar .button')
const totalOf = async (page) => plain(await page.locator('#sum .total dd').innerText())
const summaryOf = (page) => lines(page).evaluateAll((all) => all.map((line) => `${line.querySelector('h2').textContent} ${line.querySelector('.stepper b')?.textContent ?? 'out'}`))
const focusedOf = (page) => page.evaluate('document.activeElement.getAttribute("aria-label") ?? document.activeElement.textContent')

const option = (groupId, optionId, quantity = 1) => ({ groupId, optionId, quantity })
const line = (id, productId, unitPrice, changes = {}) => {
  const { names = {}, hasNote = false, ...item } = changes
  return { id, item: { productId, options: [], quantity: 1, ...item }, unitPrice, names, hasNote }
}
const water = (changes) => line('water', 'agua', 400, changes)
const pizza = (changes) => line('pizza', 'marguerita', 4200, changes)

/** Opens the cart of a store with what a customer chose before. */
async function openCart(context, store, saved, options) {
  const page = await open(context, `${store}/cart`, options)
  await page.evaluate(([key, lines]) => localStorage.setItem(key, JSON.stringify({ version: 1, savedAt: Date.now(), lines })), [`menulabs-cart:${store}`, saved])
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

const orderedBy = async (page) => (await page.evaluate(() => window.orders)).map(({ items }) => items.map(({ productId }) => productId))

describe('an item that leaves the cart', { concurrency: 3 }, () => {
  test('comes back with "Desfazer", in the same place, with the units and the note', async (context) => {
    const page = await open(context, 'forno-da-vila/products/marguerita')
    await button(page, 'Aumentar quantidade').click()
    await page.getByLabel('Alguma observação?').fill('sem manjericão')
    await save(page).click()
    await page.waitForURL('**/cart')
    await page.goto(`${site}/forno-da-vila/products/agua`)
    await save(page).click()
    await page.waitForURL('**/cart')
    const before = await textOf(page.locator('#lines'))

    await button(page, 'Remover Marguerita').focus()
    await page.keyboard.press('Enter')

    assert.deepEqual(await summaryOf(page), ['Água 1'])
    assert.equal(await totalOf(page), 'R$ 9,00')
    assert.equal(await textOf(undo(page)), 'Marguerita saiu do pedido Desfazer')
    assert.equal(await focusedOf(page), 'Desfazer')
    assert.deepEqual(await violationsOf(page), [])

    await page.keyboard.press('Enter')
    assert.equal(await textOf(page.locator('#lines')), before)
    assert.equal(await focusedOf(page), 'Remover Marguerita')
    assert.equal(await textOf(undo(page)), '')
  })

  test('is out for good after the reload', async (context) => {
    const page = await openCart(context, 'forno-da-vila', [pizza(), water()])
    await button(page, 'Remover Marguerita').click()
    await page.screenshot({ path: path('dist-pages/cart-removed-390.png') })
    const [notice, send] = [await page.locator('.snackbar').boundingBox(), await page.locator('#send').boundingBox()]
    assert.ok(notice.y + notice.height <= send.y)

    await page.reload({ waitUntil: 'networkidle' })
    assert.deepEqual(await summaryOf(page), ['Água 1'])
  })

  test('leaves the cart empty when it is the last, and still can come back', async (context) => {
    const page = await openCart(context, 'forno-da-vila', [water()])

    await button(page, 'Remover Água').click()

    assert.ok(await page.getByText('Seu pedido começa no cardápio').isVisible())
    assert.ok(await page.locator('#cart').isHidden())
    await button(page, 'Desfazer').click()
    assert.deepEqual(await summaryOf(page), ['Água 1'])
    assert.ok(await page.getByText('Seu pedido começa no cardápio').isHidden())
  })

  test('can come back for 10 seconds, and for longer while the keyboard is there', async (context) => {
    const page = await open(context, 'forno-da-vila/cart')
    await page.clock.install()
    await page.evaluate((saved) => localStorage.setItem('menulabs-cart:forno-da-vila', JSON.stringify({ version: 1, savedAt: Date.now(), lines: saved })), [pizza(), water()])
    await page.reload({ waitUntil: 'networkidle' })

    await button(page, 'Remover Marguerita').click()
    await page.clock.runFor(9_000)
    assert.ok(await button(page, 'Desfazer').isVisible())
    await page.clock.runFor(1_500)
    assert.equal(await undo(page).locator('button').count(), 0)

    await button(page, 'Remover Água').focus()
    await page.keyboard.press('Enter')
    await page.clock.runFor(30_000)
    assert.equal(await focusedOf(page), 'Desfazer')
  })
})

describe('an item that is edited', { concurrency: 3 }, () => {
  test('opens with everything that was chosen, and changes in its own line', async (context) => {
    const chosen = { options: [option('ponto', 'bem-passada'), option('adicionais', 'ovo'), option('molhos', 'casa', 2)], quantity: 2 }
    const page = await openCart(context, 'brasa-27', [line('burger', 'duplo-bacon', 4190, chosen), line('fries', 'acompanhamento-0', 1290)])

    await edit(page, 'Duplo bacon').click()
    await page.waitForURL('**/products/duplo-bacon?item=burger')
    assert.ok(await page.getByRole('radio', { name: 'Bem passada' }).isChecked())
    assert.ok(await page.getByRole('checkbox', { name: 'Ovo' }).isChecked())
    assert.equal(await page.locator('#option-molhos-casa .stepper b').innerText(), '2')
    assert.equal(await textOf(save(page)), 'Salvar R$ 83,80')
    assert.equal(await page.locator('.add-bar .stepper b').innerText(), '2')
    assert.equal(await page.locator('.topbar a').getAttribute('href'), '/brasa-27/cart')
    assert.ok(await page.locator('#lost-choices .notice').isHidden())
    await page.screenshot({ path: path('dist-pages/cart-edit-390.png') })

    await page.getByRole('checkbox', { name: 'Ovo' }).click()
    await page.getByRole('checkbox', { name: 'Bacon extra' }).click()
    await save(page).click()
    await page.waitForURL('**/brasa-27/cart')

    assert.equal(await textOf(lines(page).first()), 'Duplo bacon Bem passada, Bacon extra, 2 Molho da casa R$ 87,80 2')
    assert.deepEqual(await summaryOf(page), ['Duplo bacon 2', 'Fritas da casa 1'])
  })

  test('keeps its note, and stays as it was when the customer gives up', async (context) => {
    const page = await open(context, CUP)
    await page.getByLabel('Alguma observação?').fill('pouco gelo')
    await save(page).click()
    await page.waitForURL('**/cart')

    await edit(page, 'Açaí no copo').click()
    await page.waitForURL('**item=**')
    assert.equal(await page.getByLabel('Alguma observação?').inputValue(), 'pouco gelo')
    assert.equal(await page.locator('#note-length').innerText(), '10/200')
    await page.getByRole('radio', { name: '700 ml' }).click()
    await page.getByRole('link', { name: 'Voltar' }).click()
    await page.waitForURL('**/cart')

    assert.equal(await textOf(lines(page)), 'Açaí no copo 300 ml. Observação: pouco gelo R$ 16,00 1')
  })

  test('joins another when they become equal', async (context) => {
    const cup = (id, variantId, unitPrice) => line(id, 'acai-no-copo', unitPrice, { variantId })
    const page = await openCart(context, 'roxo-gelado-aberta', [cup('one', 'small', 1600), cup('two', 'medium', 2000)])

    await edit(page, 'Açaí no copo').first().click()
    await page.getByRole('radio', { name: '500 ml' }).click()
    await save(page).click()
    await page.waitForURL('**/cart')

    assert.equal(await textOf(page.locator('#lines')), 'Açaí no copo 500 ml R$ 40,00 2')
  })

  test('says the names of the choices that ended or left the menu', async (context) => {
    const options = [option('toppings', 'granola'), option('toppings', 'banana'), option('toppings', 'gone')]
    const names = { 'toppings banana': 'Banana', 'toppings gone': 'Cupuaçu' }
    const store = 'roxo-gelado-aberta-sem-banana'
    const page = await openCart(context, store, [line('cup', 'acai-no-copo', 1600, { variantId: 'small', options, names })])

    await page.goto(`${site}/${store}/products/acai-no-copo?item=cup`, { waitUntil: 'networkidle' })

    assert.match(await textOf(page.locator('#lost-choices')), /Tiramos Banana, Cupuaçu\./)
    assert.ok(await page.getByRole('checkbox', { name: 'Granola' }).isChecked())
    assert.ok(await page.getByRole('radio', { name: '300 ml' }).isChecked())
  })

  test('opens as a new one when it is not in the cart, or is of another product', async (context) => {
    const page = await openCart(context, 'brasa-27', [line('fries', 'acompanhamento-0', 1290)])

    for (const id of ['unknown', 'fries']) {
      await page.goto(`${site}/${BURGER}?item=${id}`, { waitUntil: 'networkidle' })
      assert.equal(await textOf(save(page)), 'Adicionar R$ 36,90', id)
    }
  })
})

describe('a cart whose menu changed', { concurrency: 3 }, () => {
  /** The next readings of the open cart are the cart of another sample store. */
  async function follow(context, store, saved) {
    const page = await openCart(context, store, saved)
    await page.clock.install()
    await page.reload({ waitUntil: 'networkidle' })
    const changeTo = async (other) => {
      await page.unrouteAll()
      await page.route(`**/${store}/cart`, async (route) => {
        const changed = await route.fetch({ url: `${site}/${other}/cart` })
        return route.fulfill({ response: changed, body: (await changed.text()).replaceAll(other, store), headers: { ...changed.headers(), etag: `W/"${other}"` } })
      })
      await Promise.all([page.waitForResponse(`**/${store}/cart`), page.clock.runFor(60_000)])
      await page.waitForTimeout(300)
    }
    return { page, changeTo }
  }

  test('says what sold out, takes it from the total, and counts it again when it comes back', async (context) => {
    const store = 'roxo-gelado-aberta'
    const { page, changeTo } = await follow(context, store, [line('cup', 'acai-no-copo', 1600, { variantId: 'small' })])
    assert.equal(await totalOf(page), 'R$ 21,00')

    await changeTo(`${store}-sem-acai`)
    assert.equal(await textOf(notices(page)), 'Um item acabou Açaí no copo saiu do total e não vai no pedido.')
    assert.equal(await textOf(lines(page)), 'Açaí no copo 300 ml Acabou agora R$ 16,00')
    assert.equal(await lines(page).locator('button, a').count(), 1)
    assert.ok(await goOn(page).isDisabled())
    assert.equal(await textOf(page.locator('#sum')), '')

    await changeTo(`${store}-granola-mais-cara`)
    assert.equal(await textOf(notices(page)), 'Faltam R$ 4,00 para a entrega O mínimo é R$ 20,00 em produtos. Para retirar na loja, não há mínimo.')
    assert.equal(await totalOf(page), 'R$ 21,00')
  })

  test('never sends what sold out or left the menu, and still says its name', async (context) => {
    const gone = line('gone', 'calzone', 3900, { names: { product: 'Calzone' }, quantity: 2 })
    const page = await openCart(context, 'forno-da-vila', [gone, pizza(), line('soup', 'sopa', 900, { names: { product: 'Sopa' } })])

    assert.deepEqual(await summaryOf(page), ['Calzone out', 'Marguerita 1', 'Sopa out'])
    assert.equal(await textOf(notices(page)), 'Alguns itens acabaram Calzone, Sopa saíram do total e não vão no pedido.')
    assert.equal(await totalOf(page), 'R$ 47,00')
    assert.deepEqual(await violationsOf(page), [])
    await goOn(page).click()
    assert.deepEqual(await orderedBy(page), [['marguerita']])
  })

  test('shows the new price, the old one and the difference until the customer goes on', async (context) => {
    const page = await openCart(context, 'forno-da-vila', [pizza({ quantity: 2 }), water()])
    await page.evaluate(() => {
      const key = 'menulabs-cart:forno-da-vila'
      localStorage.setItem(key, localStorage.getItem(key).replace('"unitPrice":4200', '"unitPrice":4000'))
    })

    for (let visit = 0; visit < 2; visit++) {
      await page.reload({ waitUntil: 'networkidle' })
      assert.equal(await textOf(notices(page)), 'Um preço mudou Marguerita subiu R$ 4,00. O total já está atualizado.')
      assert.equal(await textOf(lines(page).first()), 'Marguerita Antes: R$ 80,00 R$ 84,00 2')
      assert.equal(await totalOf(page), 'R$ 93,00')
    }
    assert.deepEqual(await violationsOf(page), [])

    await goOn(page).click()
    await page.waitForURL('**/checkout')
    await page.goto(`${site}/forno-da-vila/cart`, { waitUntil: 'networkidle' })
    assert.equal(await textOf(notices(page)), '')
    assert.equal(await textOf(lines(page).first()), 'Marguerita R$ 84,00 2')
  })

  test('says when a price goes down, and when more than one changes', async (context) => {
    const cheaper = await openCart(context, 'forno-da-vila', [pizza({}), { ...water(), unitPrice: 500 }])
    assert.equal(await textOf(notices(cheaper)), 'Um preço mudou Água desceu R$ 1,00. O total já está atualizado.')

    const both = await openCart(context, 'forno-da-vila', [{ ...pizza(), unitPrice: 4000 }, { ...water(), unitPrice: 500 }])
    assert.equal(await textOf(notices(both)), 'Alguns preços mudaram O total já está atualizado.')
    assert.equal(await both.locator('.price-flag').count(), 2)
  })

  test('accepts the new price of an item that is edited', async (context) => {
    const page = await openCart(context, 'forno-da-vila', [{ ...pizza(), unitPrice: 4000 }])

    await edit(page, 'Marguerita').click()
    await page.waitForURL('**item=pizza')
    await save(page).click()
    await page.waitForURL('**/cart')

    assert.equal(await textOf(notices(page)), '')
    assert.equal(await textOf(lines(page)), 'Marguerita R$ 42,00 1')
  })

  test('stays when the store closes, says when it opens, and can still be edited', async (context) => {
    const store = 'roxo-gelado-aberta'
    const { page, changeTo } = await follow(context, store, [line('cup', 'acai-no-copo', 1600, { variantId: 'small', quantity: 2 })])

    await changeTo(`${store}-fechada`)

    assert.equal(await textOf(page.locator('#store-notice')), 'A loja fechou Abre amanhã às 11h. Seu pedido fica guardado neste aparelho.')
    assert.equal(await textOf(goOn(page)), 'Envio quando abrir R$ 37,00')
    assert.ok(await goOn(page).isDisabled())
    await button(page, 'Aumentar Açaí no copo').click()
    assert.equal(await totalOf(page), 'R$ 53,00')
    assert.deepEqual(await violationsOf(page), [])
  })
})

for (const width of [PHONE, 1280]) {
  test(`long names, many units and every notice fit the screen at ${width} px`, async (context) => {
    const saved = [
      line('long', 'pizza-da-casa', 9000, { variantId: 'familia', options: [option('sabores', 'frango'), option('borda', 'requeijao')], quantity: 50 }),
      line('gone', 'calzone', 3900, { names: { product: 'Calzone' } }),
      water({ quantity: 12 }),
    ]
    const page = await openCart(context, 'forno-da-vila', saved, { width })

    await page.screenshot({ path: path(`dist-pages/cart-long-${width}.png`), fullPage: true })
    assert.equal(await notices(page).locator('.notice').count(), 2)
    assert.equal(await page.evaluate('document.documentElement.scrollWidth'), width)
    await page.evaluate('document.documentElement.style.fontSize = "200%"')
    assert.equal(await page.evaluate('document.documentElement.scrollWidth'), width)
  })
}
