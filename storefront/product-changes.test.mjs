import assert from 'node:assert/strict'
import { describe, test } from 'node:test'
import { open, path, site, violationsOf } from './site.mjs'

const MINUTE = 60_000
const CUP = 'roxo-gelado-aberta/products/acai-no-copo'
const BURGER = 'brasa-27/products/duplo-bacon'

/** Opens a product with a clock that the test moves. The next readings are the page of the store called `change`. */
async function openAndChange(context, address) {
  const page = await open(context, 'marmita-da-lu')
  const [slug] = address.split('/')
  const state = { change: undefined }
  await page.clock.install()
  await page.goto(`${site}/${address}`, { waitUntil: 'networkidle' })
  await page.route(`**/${address}`, async (route) => {
    if (!state.change) return route.fallback()
    const changed = await route.fetch({ url: `${site}/${address.replace(slug, `${slug}-${state.change}`)}` })
    assert.equal(changed.status(), 200, state.change)
    return route.fulfill({ response: changed, body: (await changed.text()).replaceAll(`${slug}-${state.change}`, slug), headers: { ...changed.headers(), etag: `W/"${state.change}"` } })
  })
  await page.evaluate(() => {
    window.items = []
    document.addEventListener('item-ready', (event) => {
    event.preventDefault()
    window.items.push(event.detail)
  })
  })
  const changeTo = async (change) => {
    state.change = change
    await page.clock.runFor(MINUTE)
    await page.waitForTimeout(300)
  }
  return { page, changeTo }
}

const option = (page, name) => page.getByRole('checkbox', { name })
const size = (page, name) => page.getByRole('radio', { name })
const add = (page) => page.locator('.add-bar .button')
const priceOf = async (page) => (await page.locator('.button .price').textContent()).replaceAll('\u00a0', ' ')
const lost = (page) => page.locator('#lost-choices .notice')
const isOnScreen = async (page, locator) => {
  const box = await locator.boundingBox()
  return box !== null && box.y >= 0 && box.y + box.height <= page.viewportSize().height
}

async function chooseCup(page) {
  await size(page, '500 ml').click()
  for (const name of ['Granola', 'Banana', 'Morango', 'Kiwi']) await option(page, name).click()
  await page.getByRole('button', { name: 'Aumentar quantidade' }).click()
  await page.getByLabel('Alguma observação?').fill('pouco gelo')
}

describe('a product that changes while it is assembled', { concurrency: 3 }, () => {
  test('loses only the option that sold out, says its name in sight, and keeps everything else', async (context) => {
    const { page, changeTo } = await openAndChange(context, CUP)
    await chooseCup(page)
    assert.equal(await priceOf(page), 'R$ 44,00')
    assert.ok(await lost(page).isHidden())

    await changeTo('sem-banana')

    assert.match(await lost(page).innerText(), /^Parte da sua escolha acabou\s+Tiramos Banana\. O resto continua como você deixou\./)
    assert.ok(await isOnScreen(page, lost(page)))
    assert.equal(await page.locator('#option-toppings-banana .tag').innerText(), 'Esgotado')
    for (const name of ['Granola', 'Morango', 'Kiwi']) assert.ok(await option(page, name).isChecked(), name)
    assert.ok(await size(page, '500 ml').isChecked())
    assert.equal(await priceOf(page), 'R$ 40,00')
    assert.equal(await page.getByLabel('Alguma observação?').inputValue(), 'pouco gelo')
    assert.equal(await page.locator('.limits:not([hidden]) .units').innerText(), '3 de 6')
    assert.deepEqual(await violationsOf(page), [])
    await page.screenshot({ path: path('dist-pages/product-lost-390.png') })

    await changeTo('sem-banana-nem-kiwi')
    assert.match(await lost(page).innerText(), /Tiramos Banana, Kiwi\./)

    await page.getByRole('button', { name: 'Entendi' }).click()
    assert.ok(await lost(page).isHidden())
    await add(page).click()
    const [{ item }] = await page.evaluate(() => window.items)
    assert.deepEqual([item.options.map(({ optionId }) => optionId), item.quantity, item.note], [['granola', 'strawberry'], 2, 'pouco gelo'])
  })

  test('says nothing when what sold out was not chosen, and keeps the focus and the place', async (context) => {
    const { page, changeTo } = await openAndChange(context, CUP)
    await size(page, '500 ml').click()
    await option(page, 'Morango').click()
    const before = await option(page, 'Morango').boundingBox()

    await changeTo('sem-banana')

    assert.ok(await lost(page).isHidden())
    assert.equal(await page.locator('.sold-out').count(), 1)
    assert.equal(await page.evaluate('document.activeElement.value'), 'strawberry')
    assert.ok(Math.abs((await option(page, 'Morango').boundingBox()).y - before.y) <= 4, 'A row without its price is 4 px shorter')
  })

  test('asks for another size when the chosen one sold out, without choosing for the customer', async (context) => {
    const { page, changeTo } = await openAndChange(context, CUP)
    await chooseCup(page)

    await changeTo('sem-500-ml')

    assert.match(await lost(page).innerText(), /Tiramos 500 ml\./)
    assert.equal(await page.getByRole('radio', { checked: true }).count(), 0)
    assert.equal(await priceOf(page), '')
    assert.equal(await page.locator('[data-group] .rule:visible').innerText(), 'Até 6. Os 3 mais caros são por nossa conta.')
    await add(page).click()
    assert.deepEqual(await page.evaluate(() => window.items), [])
    const message = page.locator('#sizes').getByText('Escolha 1 opção para continuar.')
    assert.ok(await message.evaluate((element) => {
      const { x, y, width, height } = element.getBoundingClientRect()
      return element.contains(document.elementFromPoint(x + width / 2, y + height / 2))
    }), 'Something covers the message')
    assert.ok(await page.locator('#sizes').evaluate((element) => element.contains(document.activeElement)))
    assert.deepEqual(await violationsOf(page), [])

    await size(page, '700 ml').click()
    assert.equal(await priceOf(page), 'R$ 52,00')
    await add(page).click()
    assert.equal((await page.evaluate(() => window.items))[0].item.options.length, 4)
  })

  test('that sold out says so in sight, turns the button off, and comes back with the same choices', async (context) => {
    const { page, changeTo } = await openAndChange(context, CUP)
    await chooseCup(page)

    await changeTo('sem-acai')

    const notice = page.locator('#sold-out .notice')
    assert.match(await notice.innerText(), /^Este produto acabou/)
    assert.ok(await isOnScreen(page, notice))
    assert.ok((await notice.getByRole('link', { name: 'Ver cardápio' }).boundingBox()).height >= 44)
    assert.ok(await add(page).isDisabled())
    assert.equal(await page.getByRole('checkbox', { checked: true }).count(), 4)
    assert.ok(await lost(page).isHidden())
    await page.screenshot({ path: path('dist-pages/product-ended-390.png') })

    await changeTo(undefined)
    assert.equal(await notice.count(), 0)
    assert.ok(await add(page).isEnabled())
    assert.equal(await priceOf(page), 'R$ 44,00')
  })

  test('of a store that closed can still be assembled, and the page says when it opens', async (context) => {
    const { page, changeTo } = await openAndChange(context, CUP)
    await chooseCup(page)

    await changeTo('fechada')

    assert.match(await page.locator('#store-notice').innerText(), /^Abre amanhã às 11h\s+Você já pode montar o pedido e enviar quando a loja abrir\./)
    assert.equal(await page.getByRole('checkbox', { checked: true }).count(), 4)
    await add(page).click()
    assert.equal((await page.evaluate(() => window.items)).length, 1)
  })

  test('follows a new price, and keeps the focus on the option', async (context) => {
    const { page, changeTo } = await openAndChange(context, CUP)
    await chooseCup(page)
    await option(page, 'Granola').focus()

    await changeTo('granola-mais-cara')

    assert.equal(await page.evaluate('document.activeElement.value'), 'granola', 'The focus did not stay')

    assert.ok(await option(page, 'Granola').isChecked())
    assert.equal(await page.locator('#option-toppings-granola small').innerText().then((text) => text.replaceAll('\u00a0', ' ')), '+ R$ 9,00')
    assert.equal(await priceOf(page), 'R$ 44,00')
    await option(page, 'Creme de avelã').click()
    assert.equal(await priceOf(page), 'R$ 50,00')
  })

  test('keeps the units of the repeated options that stay', async (context) => {
    const { page, changeTo } = await openAndChange(context, BURGER)
    await size(page, 'Ao ponto').click()
    for (const name of ['Adicionar Molho da casa', 'Aumentar Molho da casa', 'Adicionar Barbecue']) await page.getByRole('button', { name }).click()

    await changeTo('sem-barbecue')

    assert.match(await lost(page).innerText(), /Tiramos Barbecue\./)
    assert.ok(await size(page, 'Ao ponto').isChecked())
    assert.equal(await page.locator('#option-molhos-casa .stepper b').innerText(), '2')
    assert.equal(await priceOf(page), 'R$ 38,90')
  })
})
