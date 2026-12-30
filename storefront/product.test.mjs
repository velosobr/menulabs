import assert from 'node:assert/strict'
import { describe, test } from 'node:test'
import { gzipSync } from 'node:zlib'
import { browser, open, site, violationsOf } from './site.mjs'

const ANIMATED = 'roxo-gelado/products/acai-no-copo'
const SIMPLE = 'sabor-da-serra/products/acai-no-copo'
const MAX_ANIMATION_KB = 10

const option = (page, name) => page.getByRole('checkbox', { name })
const size = (page, name) => page.getByRole('radio', { name })
const priceOf = async (page) => (await page.locator('output').textContent()).replaceAll('\u00a0', ' ')

for (const [mode, PRODUCT] of Object.entries({ animated: ANIMATED, simple: SIMPLE })) {
  describe(`${mode} product`, { concurrency: 3 }, () => {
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
      const page = await open(context, PRODUCT.replace('acai-no-copo', 'copinho'))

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

    test('without scripts, the options can be read, the page says why, and no total is wrong', async (context) => {
      const page = await open(context, PRODUCT, { javaScriptEnabled: false })

      assert.equal(await page.locator('.option:visible').count(), 8)
      assert.match(await page.locator('.notice:visible').innerText(), /^Ative o JavaScript para montar/)
      assert.ok(await page.locator('output').isHidden())
    })
  })
}

const isDrawn = (page) => page.locator('[data-option]').evaluateAll((toppings) => toppings.filter((topping) => getComputedStyle(topping).display !== 'none').map(({ dataset }) => dataset.option))
const movingPieces = (page) => page.evaluate(() => document.getAnimations().map(({ effect }) => effect.target.parentElement.dataset.option))

async function openInSlowMotion(context, options) {
  const page = await open(context, ANIMATED, options)
  const session = await page.context().newCDPSession(page)
  await session.send('Animation.enable')
  await session.send('Animation.setPlaybackRate', { playbackRate: 0.05 })
  return page
}

describe('animation', { concurrency: 3 }, () => {
  test('each choice falls into the cup in less than half a second and stays there', async (context) => {
    const page = await openInSlowMotion(context)
    assert.deepEqual(await isDrawn(page), [])

    await option(page, 'Granola').click()

    assert.deepEqual(await isDrawn(page), ['granola'])
    const { duration, height } = await page.evaluate(() => {
      const animations = document.getAnimations()
      const top = () => document.querySelector('[data-option=granola]').lastElementChild.getBoundingClientRect().top
      const start = top()
      const duration = Math.max(...animations.map(({ effect }) => effect.getComputedTiming().endTime))
      for (const animation of animations) animation.finish()
      return { duration, height: top() - start }
    })
    assert.ok(duration > 100 && duration < 500, `${duration} ms`)
    assert.ok(height > 50, `${height} px`)
    assert.deepEqual(await isDrawn(page), ['granola'])
    assert.deepEqual(await violationsOf(page), [])
  })

  test('a tap during the movement counts, and the first topping goes on from where it was', async (context) => {
    const page = await openInSlowMotion(context)
    await page.evaluate(() => (window.progress = () => window.first.map(({ currentTime, playState }) => ({ currentTime, playState }))))

    await option(page, 'Granola').click()
    const before = await page.evaluate(() => {
      window.first = document.getAnimations()
      return window.progress()
    })
    await option(page, 'Banana').click()
    await option(page, 'Morango').click()

    assert.ok(before.length > 0)
    assert.deepEqual(new Set(await movingPieces(page)), new Set(['granola', 'banana', 'strawberry']))
    assert.equal((await movingPieces(page)).filter((name) => name === 'granola').length, before.length, 'The first topping started again')
    const after = await page.evaluate(() => window.progress())
    after.forEach(({ currentTime, playState }, piece) => {
      assert.equal(playState, 'running')
      assert.ok(currentTime > before[piece].currentTime, `${currentTime} after ${before[piece].currentTime}`)
    })
    assert.deepEqual((await isDrawn(page)).toSorted(), ['banana', 'granola', 'strawberry'])
    assert.equal(await page.locator('.count').textContent(), '3')
    assert.equal(await priceOf(page), 'R$ 16,00')
  })

  test('a topping removed while it falls leaves the cup, and can come back', async (context) => {
    const page = await openInSlowMotion(context)

    await option(page, 'Morango').click()
    await option(page, 'Morango').click()
    assert.deepEqual(await isDrawn(page), [])

    await option(page, 'Morango').click()
    assert.deepEqual(await isDrawn(page), ['strawberry'])
  })

  test('with less motion, the choices appear in place, even if the preference changes with the page open', async (context) => {
    const page = await openInSlowMotion(context, { reducedMotion: 'reduce' })

    await option(page, 'Granola').click()
    assert.deepEqual(await movingPieces(page), [])
    assert.deepEqual(await isDrawn(page), ['granola'])

    await page.emulateMedia({ reducedMotion: 'no-preference' })
    await option(page, 'Banana').click()
    assert.deepEqual(new Set(await movingPieces(page)), new Set(['banana']))

    await page.emulateMedia({ reducedMotion: 'reduce' })
    await option(page, 'Morango').click()
    assert.ok(!(await movingPieces(page)).includes('strawberry'))
  })

  test('the choices that the browser brings back are in the cup', async (context) => {
    const page = await open(context, ANIMATED)
    await option(page, 'Banana').click()

    await page.goto('about:blank')
    await page.goBack({ waitUntil: 'networkidle' })

    assert.ok(await option(page, 'Banana').isChecked(), 'The browser did not bring the choices back')
    assert.deepEqual(await isDrawn(page), ['banana'])
  })

  test('the customer goes on when the animation does not arrive', async (context) => {
    const page = await browser.newPage()
    context.after(() => page.close())
    await page.route('**/assets/assembly-*', (route) => route.abort())
    await page.goto(`${site}/${ANIMATED}`, { waitUntil: 'networkidle' })

    for (const name of ['Granola', 'Banana', 'Morango', 'Creme de avelã']) await option(page, name).click()

    assert.equal(await priceOf(page), 'R$ 18,00')
  })
})

describe('the two modes', () => {
  test('have the same options and the same price at each step', async (context) => {
    const [animated, simple] = [await open(context, ANIMATED), await open(context, SIMPLE)]
    const choices = await simple.locator('.option').allInnerTexts()
    assert.deepEqual(await animated.locator('.option').allInnerTexts(), choices)

    for (const step of [1, 3, 7, 4, 6, 2, 5, 3, 0, 7]) {
      const prices = []
      for (const page of [animated, simple]) {
        await page.locator('.option').nth(step).click()
        prices.push([await priceOf(page), await page.locator('.count').textContent()])
      }
      assert.deepEqual(prices[0], prices[1], choices[step])
    }
  })

  test('only the store with the animation on downloads it, after what the page needs', async (context) => {
    const filesOf = async (address) => {
      const page = await browser.newPage()
      context.after(() => page.close())
      const files = []
      page.on('request', (request) => files.push(request.url()))
      await page.goto(`${site}/${address}`, { waitUntil: 'networkidle' })
      await option(page, 'Granola').click()
      const marks = await page.evaluate(() => performance.getEntriesByType('mark').map(({ name }) => name))
      return { animation: files.filter((file) => /assembly/.test(file)).length, marks }
    }

    assert.deepEqual(await filesOf(ANIMATED), { animation: 1, marks: ['storefront-ready', 'assembly-ready'] })
    assert.deepEqual(await filesOf(SIMPLE), { animation: 0, marks: ['storefront-ready'] })
  })

  test(`differ in at most ${MAX_ANIMATION_KB} KB compressed`, async (context) => {
    const textOf = async (address) => (await fetch(`${site}${address}`)).text()
    const [animated, simple] = [await textOf(`/${ANIMATED}`), await textOf(`/${SIMPLE}`)]
    const script = await textOf(animated.match(/\/assets\/assembly-\w+\.js/)[0])

    const drawing = gzipSync(animated).length - gzipSync(simple).length
    const size = (drawing + gzipSync(script).length) / 1024
    context.diagnostic(`${size.toFixed(1)} KB, of which ${(drawing / 1024).toFixed(1)} KB are the drawing`)
    assert.ok(size > 0 && size <= MAX_ANIMATION_KB, `${size.toFixed(1)} KB`)
  })
})
