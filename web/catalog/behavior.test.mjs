import assert from 'node:assert/strict'
import { after, before, describe, test } from 'node:test'
import { openCatalog } from './open.mjs'

let catalog
before(async () => {
  catalog = await openCatalog()
})
after(() => catalog?.close())

const focused = (page) => page.evaluate('document.activeElement.textContent || document.activeElement.parentElement.textContent')
const isOpen = (page) => page.evaluate("document.querySelector('dialog:modal') !== null")

describe('dialogs', { concurrency: 3 }, () => {
  for (const [section, opener] of [['confirm', 'Confirmar Pix recebido'], ['sheet', 'Recusar']]) {
    test(`${section}: Escape closes it and the focus returns to the button`, async (context) => {
      const { page } = await catalog.open(`?section=${section}`)
      context.after(() => page.close())
      await page.keyboard.press('Escape')
      await page.getByRole('button', { name: opener, exact: true }).click()
      assert.equal(await isOpen(page), true)
      assert.equal(await page.evaluate("document.querySelector('dialog').contains(document.activeElement)"), true)

      await page.keyboard.press('Escape')

      assert.equal(await isOpen(page), false)
      assert.equal(await focused(page), opener)
    })

    test(`${section}: the page behind cannot be reached or scrolled`, async (context) => {
      const { page } = await catalog.open(`?section=${section}`)
      context.after(() => page.close())
      const visited = []
      for (let step = 0; step < 6; step++) {
        await page.keyboard.press('Tab')
        visited.push(await page.evaluate("document.activeElement === document.body || document.querySelector('dialog').contains(document.activeElement)"))
      }
      assert.ok(visited.every(Boolean))
      assert.equal(await page.evaluate('getComputedStyle(document.documentElement).overflowY'), 'hidden')
    })
  }

  test('confirm: starts at the safe answer and does not close with a click outside', async (context) => {
    const { page } = await catalog.open('?section=confirm')
    context.after(() => page.close())
    assert.equal(await focused(page), 'Ainda não')
    await page.mouse.click(5, 5)
    assert.equal(await isOpen(page), true)
  })

  test('sheet: a click outside closes it', async (context) => {
    const { page } = await catalog.open('?section=sheet')
    context.after(() => page.close())
    await page.mouse.click(5, 5)
    assert.equal(await isOpen(page), false)
  })
})

const place = (page, selector) => page.evaluate((target) => {
  const element = document.querySelector(target)
  if (!element.checkVisibility()) return 'hidden'
  const { left, bottom, width, height } = element.getBoundingClientRect()
  return width > height ? (Math.abs(bottom - innerHeight) < 2 ? 'bottom' : 'top') : left === 0 ? 'left' : 'right'
}, selector)

const detail = 'section[aria-label="Pedido 148"]'
const tabs = '.group\\/shell > header'

describe('layouts', { concurrency: 3 }, () => {
  for (const [name, width, fontSize, tabsPlace, showsDetail] of [
    ['phone', 390, 16, 'bottom', false],
    ['narrow window', 800, 16, 'left', false],
    ['computer', 1280, 16, 'left', true],
    ['computer with the text at 200%', 1280, 32, 'bottom', false],
  ]) {
    test(`${name}: the tabs are at the ${tabsPlace}${showsDetail ? ', and the list and the detail are side by side' : ''}`, async (context) => {
      const { page } = await catalog.open('?section=page-tab')
      context.after(() => page.close())
      const session = await catalog.context.newCDPSession(page)
      await session.send('Page.setFontSizes', { fontSizes: { standard: fontSize, fixed: fontSize } })
      await page.setViewportSize({ width, height: 844 })

      assert.equal(await place(page, tabs), tabsPlace)
      assert.equal((await place(page, detail)) !== 'hidden', showsDetail)
    })
  }

  test('an inner page gives the place of the tabs to its action on a phone, and keeps what was typed', async (context) => {
    const { page } = await catalog.open('?section=page-inner')
    context.after(() => page.close())
    assert.equal(await place(page, tabs), 'hidden')
    assert.equal(await page.getByRole('link', { name: 'Voltar' }).isVisible(), true)
    const key = page.getByRole('textbox', { name: 'Chave Pix' })
    await key.fill('00000000-0000-4000-8000-000000000000')

    await page.setViewportSize({ width: 1280, height: 844 })

    assert.equal(await place(page, tabs), 'left')
    assert.equal(await key.inputValue(), '00000000-0000-4000-8000-000000000000')
  })
})
