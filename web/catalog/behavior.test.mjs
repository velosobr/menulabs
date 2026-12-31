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
