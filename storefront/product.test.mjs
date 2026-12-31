import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { describe, test } from 'node:test'
import { open, path, violationsOf } from './site.mjs'

const PRODUCT = 'sabor-da-serra/products/acai-no-copo'
const SMALL_PRODUCT = 'sabor-da-serra/products/copinho'
const BURGER = 'brasa-27/products/duplo-bacon'
const CUP = 'roxo-gelado-aberta/products/acai-no-copo'

const readJson = (name) => JSON.parse(readFileSync(path(name), 'utf8'))
const plain = (text) => text.replaceAll('\u00a0', ' ')

const option = (page, name) => page.getByRole('checkbox', { name })
const size = (page, name) => page.getByRole('radio', { name })
const button = (page, name) => page.getByRole('button', { name, exact: true })
const add = (page) => page.locator('.add-bar .button')
const group = (page, name) => page.getByRole('group', { name })
const units = (page, name) => group(page, name).locator('.limits:not([hidden]) .units')
const priceOf = async (page) => plain(await page.locator('.button .price').textContent())

const collectItems = () => {
  window.items = []
  document.addEventListener('item-ready', (event) => {
    event.preventDefault()
    window.items.push(event.detail)
  })
}
const itemsOf = (page) => page.evaluate(() => window.items)

async function openAndCollect(context, address, options) {
  const page = await open(context, address, options)
  await page.evaluate(collectItems)
  return page
}

const isFocusInside = (locator) => locator.evaluate((element) => element.contains(document.activeElement))

/** Runs in the page. Presses what a customer would press, and answers whether everything could be chosen. */
function choose({ variantId, options }) {
  const press = (control) => {
    if (!control || control.disabled || control.getAttribute('aria-disabled') === 'true' || control.checked) return false
    control.click()
    return true
  }
  const sizes = [...document.querySelectorAll('[name=variant]')]
  const chosenSize = sizes.find(({ value }) => value === variantId)
  if (variantId ? !chosenSize : sizes.length > 0) return false
  if (chosenSize && !chosenSize.checked) press(chosenSize)
  return options.every(({ groupId, optionId, quantity }) => {
    const inputs = [...document.querySelectorAll(`[name="group-${groupId}"]`)]
    const input = inputs.find(({ value, dataset }) => (dataset.option ?? value) === optionId)
    const controlOf = () => (input?.dataset.option ? input.closest('.option').querySelector('.stepper [data-step="1"]') : input)
    return quantity > 0 && Array.from({ length: quantity }, () => press(controlOf())).every(Boolean)
  })
}

describe('product', { concurrency: 3 }, () => {
  test('the price follows every choice, and only what exceeds the included ones is charged', async (context) => {
    const page = await open(context, PRODUCT)
    const steps = [
      [size(page, '500 ml'), 'R$ 20,00', '0'],
      [option(page, 'Granola'), 'R$ 20,00', '1'],
      [option(page, 'Banana'), 'R$ 20,00', '2'],
      [option(page, 'Morango'), 'R$ 20,00', '3'],
      [option(page, 'Creme de avelã'), 'R$ 22,00', '4'],
      [option(page, 'Leite em pó'), 'R$ 24,00', '5'],
      [size(page, '700 ml'), 'R$ 30,00', '5'],
      [option(page, 'Creme de avelã'), 'R$ 28,00', '4'],
    ]

    for (const [choice, price, count] of steps) {
      await choice.click()
      assert.equal(await priceOf(page), price)
      assert.equal(await units(page, 'Acompanhamentos').textContent(), `${count} de 6`)
    }
    assert.deepEqual(await violationsOf(page), [])
  })

  test('the script writes the price exactly as the server', async (context) => {
    const [withScripts, withoutScripts] = [await open(context, PRODUCT), await open(context, PRODUCT, { javaScriptEnabled: false })]

    await size(withScripts, '500 ml').click()
    await size(withScripts, '300 ml').click()

    assert.equal(await withScripts.locator('.button .price').textContent(), await withoutScripts.locator('.button .price').textContent())
  })

  test('at the maximum, the other options wait until one is removed', async (context) => {
    const page = await open(context, SMALL_PRODUCT)

    await option(page, 'Granola').click()
    assert.ok(await option(page, 'Banana').isEnabled())
    await option(page, 'Morango').click()

    assert.equal(await priceOf(page), 'R$ 12,00')
    assert.deepEqual(await page.locator('input:disabled').evaluateAll((inputs) => inputs.map(({ value }) => value)), ['banana', 'hazelnut-cream', 'powdered-milk'])
    assert.deepEqual(await violationsOf(page), [])
    await option(page, 'Granola').click()
    assert.equal(await page.locator('input:disabled').count(), 0)
  })

  test('the choices that the browser brings back have the right price', async (context) => {
    const page = await openAndCollect(context, BURGER)
    await page.getByRole('radio', { name: 'Ao ponto' }).click()
    await option(page, 'Queijo cheddar').click()
    await button(page, 'Adicionar Barbecue').click()
    await button(page, 'Aumentar Barbecue').click()
    await button(page, 'Aumentar quantidade').click()
    await page.getByLabel('Alguma observação?').fill('sem cebola')

    await page.goto('about:blank')
    await page.goBack({ waitUntil: 'networkidle' })

    assert.ok(await option(page, 'Queijo cheddar').isChecked(), 'The browser did not bring the choices back')
    assert.equal(await units(page, 'Molhos').textContent(), '2 de 3')
    assert.equal(await page.locator('.add-bar .stepper b').textContent(), '2')
    assert.equal(await page.locator('#note-length').textContent(), '10/200')
    assert.equal(await priceOf(page), 'R$ 85,80')
  })

  test('the keyboard chooses, with the focus visible, and the new price is announced', async (context) => {
    const page = await open(context, PRODUCT)

    await size(page, '300 ml').focus()
    await page.keyboard.press('ArrowDown')
    await page.keyboard.press('Tab')
    await page.keyboard.press('Space')

    assert.ok(await size(page, '500 ml').isChecked())
    assert.ok(await option(page, 'Granola').isChecked())
    assert.equal(await page.locator('.option:has(:focus)').evaluate((element) => getComputedStyle(element).outlineStyle), 'solid')
    assert.equal(plain(await page.locator('.spoken').textContent()), 'Total R$ 20,00')
  })

  test('without the required choice, the page goes to it, says what is missing, and gives no item', async (context) => {
    const page = await openAndCollect(context, BURGER)
    const doneness = group(page, 'Ponto da carne')
    const message = doneness.getByText('Escolha 1 opção para continuar.')
    assert.ok(await message.isHidden())

    await add(page).click()

    assert.deepEqual(await itemsOf(page), [])
    assert.ok(await message.isVisible())
    assert.ok(await isFocusInside(doneness))
    const [title, bar] = [await doneness.boundingBox(), await page.locator('.topbar').boundingBox()]
    assert.ok(title.y >= bar.y + bar.height - 1 && title.y < 200, `${title.y}`)
    assert.match(await doneness.evaluate((element) => document.getElementById(element.getAttribute('aria-describedby')).innerText), /para continuar/)
    assert.deepEqual(await violationsOf(page), [])
    await page.screenshot({ path: path('dist-pages/product-missing-390.png') })

    await page.getByRole('radio', { name: 'Ao ponto' }).click()
    assert.ok(await message.isHidden())
    await add(page).click()
    assert.equal((await itemsOf(page)).length, 1)
  })

  test('a group that asks for two is complete only with two', async (context) => {
    const page = await openAndCollect(context, 'marmita-da-lu/products/marmita')
    const sides = group(page, 'Acompanhamentos')
    const required = sides.locator('.limits:not([hidden]) .required')
    await page.getByRole('radio', { name: 'Frango grelhado' }).click()
    await option(page, 'Arroz').click()
    assert.ok(await required.isVisible())
    await add(page).click()
    assert.ok(await sides.locator('.limits:not([hidden])').getByText('Escolha pelo menos 2 opções para continuar.').isVisible())

    await option(page, 'Legumes').click()

    assert.ok(await required.isHidden())
    assert.equal(await units(page, 'Acompanhamentos').innerText(), '2 de 3')
    await add(page).click()
    assert.equal((await itemsOf(page)).length, 1)
  })

  test('an option can be repeated up to the maximum, and the focus stays on it', async (context) => {
    const page = await openAndCollect(context, BURGER)
    await page.getByRole('radio', { name: 'Ao ponto' }).click()

    await button(page, 'Adicionar Molho da casa').click()
    assert.equal(await priceOf(page), 'R$ 36,90')
    assert.equal(await page.evaluate('document.activeElement.getAttribute("aria-label")'), 'Aumentar Molho da casa')
    await page.keyboard.press('Enter')
    assert.equal(await priceOf(page), 'R$ 38,90')
    await page.keyboard.press('Enter')
    assert.equal(await priceOf(page), 'R$ 40,90')
    await page.keyboard.press('Enter')
    await button(page, 'Adicionar Barbecue').click({ force: true })
    assert.equal(await units(page, 'Molhos').textContent(), '3 de 3')
    assert.equal(await priceOf(page), 'R$ 40,90')
    assert.deepEqual(await violationsOf(page), [])

    for (let unit = 0; unit < 3; unit++) await button(page, 'Diminuir Molho da casa').click()
    assert.equal(await page.evaluate('document.activeElement.getAttribute("aria-label")'), 'Adicionar Molho da casa')
    assert.equal(await units(page, 'Molhos').textContent(), '0 de 3')
  })

  test('the limits follow the size, and choices above the new one stay until the customer removes them', async (context) => {
    const page = await openAndCollect(context, CUP)
    const rule = group(page, 'Acompanhamentos').locator('.limits:not([hidden]) .rule')
    const excess = group(page, 'Acompanhamentos').locator('.limits:not([hidden]) [data-error=excess]')
    assert.equal(await rule.innerText(), 'Até 4. Os 2 mais caros são por nossa conta.')
    await size(page, '700 ml').click()
    assert.equal(await rule.innerText(), 'Até 8. Os 4 mais caros são por nossa conta.')
    const chosen = ['Granola', 'Banana', 'Morango', 'Creme de avelã', 'Leite em pó', 'Kiwi']
    for (const name of chosen) await option(page, name).click()
    assert.equal(await units(page, 'Acompanhamentos').innerText(), '6 de 8')
    assert.ok(await excess.isHidden())

    await size(page, '300 ml').click()

    for (const name of chosen) assert.ok(await option(page, name).isChecked(), name)
    assert.equal(await excess.innerText(), 'Agora o limite é 4. Retire 2.')
    assert.ok(await option(page, 'Paçoca').isDisabled())
    assert.deepEqual(await violationsOf(page), [])
    await page.screenshot({ path: path('dist-pages/product-excess-390.png') })
    await add(page).click()
    assert.deepEqual(await itemsOf(page), [])
    assert.ok(await isFocusInside(group(page, 'Acompanhamentos')))

    await option(page, 'Granola').click()
    assert.equal(await excess.innerText(), 'Agora o limite é 4. Retire 1.')
    await option(page, 'Banana').click()
    assert.ok(await excess.isHidden())
    await add(page).click()
    assert.equal((await itemsOf(page))[0].item.options.length, 4)
  })

  test('the quantity multiplies the price, from 1 to 50', async (context) => {
    const page = await openAndCollect(context, SMALL_PRODUCT)

    await button(page, 'Diminuir quantidade').click({ force: true })
    assert.equal(await priceOf(page), 'R$ 10,00')
    for (let press = 0; press < 55; press++) await button(page, 'Aumentar quantidade').click({ force: true })
    assert.equal(await priceOf(page), 'R$ 500,00')
    await add(page).click()

    const [{ item, unitPrice }] = await itemsOf(page)
    assert.deepEqual([item.quantity, unitPrice], [50, 1000])
  })

  test('the note has at most 200 characters, and goes only in the item', async (context) => {
    const page = await openAndCollect(context, SMALL_PRODUCT)
    const note = page.getByLabel('Alguma observação?')
    const seen = []
    page.on('request', (request) => seen.push(request.url()))
    page.on('console', (message) => seen.push(message.text()))

    await add(page).click()
    await note.pressSequentially('  sem granola  ')
    assert.equal(await page.locator('#note-length').textContent(), '15/200')
    await add(page).click()
    await note.fill('')
    await note.pressSequentially('a'.repeat(205))
    await add(page).click()

    const notes = (await itemsOf(page)).map(({ item }) => item.note)
    assert.deepEqual(notes, [undefined, 'sem granola', 'a'.repeat(200)])
    assert.deepEqual([seen, await page.evaluate(() => [localStorage.length, sessionStorage.length, location.search])], [[], [0, 0, '']])
  })

  test('the item is the one that the contract asks for', async (context) => {
    const { items } = readJson('../api-contract/examples/place-order-request-pickup.json').value

    for (const expected of items) {
      const page = await openAndCollect(context, `exemplos/products/${expected.productId}`)
      assert.ok(await page.evaluate(choose, expected))
      for (let unit = 1; unit < expected.quantity; unit++) await button(page, 'Aumentar quantidade').click()
      await add(page).click()
      assert.deepEqual((await itemsOf(page)).map(({ item }) => item), [expected])
    }
  })

  test('every example of the domain has the same price or refusal in the page', async (context) => {
    const { cases } = readJson('../domain-examples/product-price.json')
    const money = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })
    const page = await open(context, 'exemplos')
    const products = await page.locator('article').evaluateAll((cards) => cards.map(({ id }) => id.replace('product-', '')))
    let priced = 0

    for (const { id, input, expected } of cases.filter(({ input: { productId } }) => products.includes(productId))) {
      await page.goto(page.url().replace(/exemplos.*/, `exemplos/products/${input.productId}`))
      await page.waitForFunction(() => performance.getEntriesByName('storefront-ready').length > 0)
      await page.evaluate(collectItems)
      const isChosen = await page.evaluate(choose, input)
      const price = await priceOf(page)
      await page.evaluate(() => document.querySelector('.add-bar .button').click())
      const items = await itemsOf(page)

      if ('unitPrice' in expected) {
        assert.ok(isChosen, id)
        assert.deepEqual([items.map(({ unitPrice }) => unitPrice), price], [[expected.unitPrice], plain(money.format(expected.unitPrice / 100))], id)
        priced++
      } else {
        assert.ok(!isChosen || items.length === 0, id)
      }
    }
    assert.ok(priced >= 14, `${priced}`)
  })

  test('the photo is the first to arrive, in the size of the screen, and leaves its place when it fails', async (context) => {
    const phone = await open(context, BURGER, { deviceScaleFactor: 3 })
    assert.equal(await phone.locator('.visual img').evaluate((photo) => new URL(photo.currentSrc).pathname), '/sample-photos/bacon/0/960.webp')

    const complete = await phone.locator('h1').boundingBox()
    await phone.route('**/sample-photos/**', (route) => route.abort())
    await phone.reload({ waitUntil: 'networkidle' })
    assert.equal(await phone.locator('.visual img').count(), 0)
    assert.ok(await phone.locator('.visual .missing').isVisible())
    assert.deepEqual(await phone.locator('h1').boundingBox(), complete)
  })

  test('on a computer, the photo stays beside the choices', async (context) => {
    const page = await open(context, BURGER, { width: 1280 })
    const [photo, choices] = [await page.locator('.visual').boundingBox(), await page.locator('.choices').boundingBox()]

    assert.ok(photo.x + photo.width <= choices.x && Math.abs(photo.y - choices.y) < 2, `${JSON.stringify(photo)} ${JSON.stringify(choices)}`)
  })

  test('what is sold out says so and has nothing to press', async (context) => {
    const page = await open(context, 'marmita-da-lu/products/marmita')

    assert.deepEqual(await page.locator('.sold-out').allInnerTexts().then((texts) => texts.map((text) => text.replace(/\s+/g, ' '))), ['Pequena Esgotado', 'Purê de batata Esgotado'])
    assert.equal(await page.locator('.sold-out').locator('input, button, a').count(), 0)
    assert.ok(await size(page, 'Média').isChecked())
    for (const row of await page.locator('.sold-out').all()) {
      const [outer, tag] = [await row.boundingBox(), await row.getByText('Esgotado').boundingBox()]
      assert.ok(tag.y >= outer.y && tag.y + tag.height <= outer.y + outer.height && tag.x + tag.width <= outer.x + outer.width, `${JSON.stringify(outer)} ${JSON.stringify(tag)}`)
    }
  })

  test('a sold out product cannot be added', async (context) => {
    const page = await open(context, 'roxo-gelado/products/acai-no-copo')

    assert.ok(await add(page).isDisabled())
    assert.ok(await page.getByRole('link', { name: 'Ver cardápio' }).isVisible())
  })

  test('everything that can be pressed has at least 44 px', async (context) => {
    const page = await open(context, BURGER)
    await button(page, 'Adicionar Barbecue').click()

    const small = await page.locator('form button:visible, form .option:visible').evaluateAll((elements) =>
      elements.filter((element) => Math.min(element.offsetWidth, element.offsetHeight) < 44).map(({ outerHTML }) => outerHTML),
    )
    assert.deepEqual(small, [])
  })

  test('without scripts, the options and the limits of every size can be read, the page says why, and no total is wrong', async (context) => {
    const page = await open(context, CUP, { javaScriptEnabled: false })

    assert.equal(await page.locator('.option:visible').count(), 11)
    assert.match(await page.locator('.notice:visible').innerText(), /^Ative o JavaScript para montar/)
    assert.ok(await page.locator('.add-bar').isHidden())
    assert.deepEqual(await page.locator('.limits .rule:visible').allInnerTexts().then((rules) => rules.map((rule) => rule.split('.')[0])), ['300 ml: Até 4', '500 ml: Até 6', '700 ml: Até 8'])
    const burger = await open(context, BURGER, { javaScriptEnabled: false })
    assert.equal(await burger.locator('form button:visible').count(), 0)
  })
})
