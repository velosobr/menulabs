import assert from 'node:assert/strict'
import { describe, test } from 'node:test'
import { open, violationsOf } from './site.mjs'

const PRODUCT = 'sabor-da-serra/products/acai-no-copo'
const SMALL_PRODUCT = 'sabor-da-serra/products/copinho'

const option = (page, name) => page.getByRole('checkbox', { name })
const size = (page, name) => page.getByRole('radio', { name })
const priceOf = async (page) => (await page.locator('output').textContent()).replaceAll('\u00a0', ' ')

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
      assert.equal(await page.locator('.count').textContent(), count)
    }
    assert.deepEqual(await violationsOf(page), [])
  })

  test('the script writes the price exactly as the server', async (context) => {
    const [withScripts, withoutScripts] = [await open(context, PRODUCT), await open(context, PRODUCT, { javaScriptEnabled: false })]

    await size(withScripts, '500 ml').click()
    await size(withScripts, '300 ml').click()

    assert.equal(await withScripts.locator('output').textContent(), await withoutScripts.locator('output').textContent())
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
    const page = await open(context, PRODUCT)
    await size(page, '700 ml').click()
    await option(page, 'Banana').click()

    await page.goto('about:blank')
    await page.goBack({ waitUntil: 'networkidle' })

    assert.ok(await option(page, 'Banana').isChecked(), 'The browser did not bring the choices back')
    assert.equal(await priceOf(page), 'R$ 26,00')
    assert.equal(await page.locator('.count').textContent(), '1')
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
    assert.equal(await page.getByRole('status').textContent().then((text) => text.replaceAll('\u00a0', ' ')), 'R$ 20,00')
  })

  test('the photo is the first to arrive, in the size of the screen, and leaves its place when it fails', async (context) => {
    const phone = await open(context, 'brasa-27/products/duplo-bacon', { deviceScaleFactor: 3 })
    assert.equal(await phone.locator('.visual img').evaluate((photo) => new URL(photo.currentSrc).pathname), '/sample-photos/bacon/0/960.webp')

    const complete = await phone.locator('h1').boundingBox()
    await phone.route('**/sample-photos/**', (route) => route.abort())
    await phone.reload({ waitUntil: 'networkidle' })
    assert.equal(await phone.locator('.visual img').count(), 0)
    assert.ok(await phone.locator('.visual .missing').isVisible())
    assert.deepEqual(await phone.locator('h1').boundingBox(), complete)
  })

  test('on a computer, the photo stays beside the choices', async (context) => {
    const page = await open(context, 'brasa-27/products/duplo-bacon', { width: 1280 })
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

  test('without scripts, the options can be read, the page says why, and no total is wrong', async (context) => {
    const page = await open(context, PRODUCT, { javaScriptEnabled: false })

    assert.equal(await page.locator('.option:visible').count(), 8)
    assert.match(await page.locator('.notice:visible').innerText(), /^Ative o JavaScript para montar/)
    assert.ok(await page.locator('output').isHidden())
  })
})
