import assert from 'node:assert/strict'
import { describe, test } from 'node:test'
import { setTimeout as wait } from 'node:timers/promises'
import { answer, checkoutOf, customer, line, problem, received, textOf } from './checkout-tools.mjs'
import { path, site, violationsOf } from './site.mjs'

const STORE = 'marmita-da-lu-aberta'
const bowl = line('bowl', 'tigela', 2400)
const accept = answer(received.response)
const noticesOf = (page) => textOf(page.locator('#cart-notices'))
const choose = (page, name) => page.getByRole('radio', { name }).check()
/** The title and the button that sends stay in sight, and cover what is behind them. */
async function assertInSight(page, selector) {
  const { y, height } = await page.locator(selector).boundingBox()
  const send = await page.locator('.send').boundingBox()
  assert.ok(y >= 56 && y + height <= send.y, `${selector} from ${y} to ${y + height}`)
}
const shot = (page, name) => page.screenshot({ path: path(`dist-pages/checkout-${name}-390.png`) })

describe('checkout, in a situation that the design does not have', { concurrency: 3 }, () => {
  test('a delivery below the minimum says how much is missing, and offers the pickup', async (context) => {
    const store = 'forno-da-vila'
    const { page, orders, send, fill, confirmation } = await checkoutOf(context, { store, lines: [line('water', 'agua', 400, { quantity: 2 })], isPickup: false, answers: [accept] })
    assert.ok(await page.getByRole('radio', { name: 'Retirada' }).isChecked())
    assert.equal(await noticesOf(page), '')

    await choose(page, 'Entrega')
    assert.equal(await noticesOf(page), 'Faltam R$ 12,00 para a entrega O mínimo é R$ 20,00 em produtos. Para retirar na loja, não há mínimo. Retirar na loja')
    await fill()
    for (const [label, text] of [['Bairro', 'Centro'], ['Rua', 'Rua das Acácias'], ['Número', '120']]) await page.getByLabel(label, { exact: true }).fill(text)
    assert.deepEqual(await violationsOf(page), [])
    await send.click()
    assert.equal(await page.evaluate('document.activeElement.id'), 'cart-notices')
    await assertInSight(page, '#cart-notices .notice')
    await shot(page, 'minimum')
    await wait(200)
    assert.deepEqual(orders, [])

    await page.getByRole('button', { name: 'Retirar na loja' }).click()
    assert.equal(await noticesOf(page), '')
    await send.click()
    await confirmation.waitFor()
    assert.equal(orders[0].body.fulfillment, 'PICKUP')
  })

  test('an item that ended before the checkout stays out, and the page says so', async (context) => {
    const { page, orders, send, fill, confirmation, cartOf } = await checkoutOf(context, { store: `${STORE}-sem-suco`, lines: [bowl, line('juice', 'suco', 800)], answers: [accept] })
    assert.equal(await noticesOf(page), 'Um item acabou Suco de laranja saiu do total e não vai no pedido.')
    assert.equal(await textOf(page.locator('#order-items')), '1 Tigela da casa R$ 24,00')
    assert.deepEqual(await violationsOf(page), [])
    await shot(page, 'ended')

    await fill()
    await send.click()
    await confirmation.waitFor()
    assert.deepEqual(orders[0].body.items.map(({ productId }) => productId), ['tigela'])
    assert.deepEqual(await cartOf(`${STORE}-sem-suco`), [])
  })

  test('a choice that is not valid anymore stays out, and the page says so', async (context) => {
    const store = 'roxo-gelado-aberta-sem-banana'
    const invalid = line('cup', 'acai-no-copo', 1600, { variantId: 'small', options: [{ groupId: 'toppings', optionId: 'banana', quantity: 1 }] })
    const { page } = await checkoutOf(context, { store, lines: [invalid, line('large', 'acai-no-copo', 2600, { variantId: 'large' })] })
    assert.equal(await noticesOf(page), 'Falta rever uma escolha Edite para incluir no pedido: Açaí no copo.')
  })

  test('a note that was lost is said before the order goes, and can be written again', async (context) => {
    const { page, fill, send, confirmation, orders } = await checkoutOf(context, { store: STORE, lines: [{ ...bowl, hasNote: true }, line('juice', 'suco', 800, { note: 'sem gelo' })], answers: [accept] })
    assert.equal(await noticesOf(page), 'Uma observação não ficou guardada Reveja o pedido para escrever de novo: Tigela da casa. Rever pedido')
    assert.deepEqual(await violationsOf(page), [])
    await shot(page, 'note')
    await page.getByRole('link', { name: 'Rever pedido' }).click()
    await page.waitForURL('**/cart')
    assert.ok(await page.locator('.note-flag').isVisible())

    await page.goBack({ waitUntil: 'networkidle' })
    await fill()
    await send.click()
    await confirmation.waitFor()
    assert.deepEqual(orders[0].body.items.map(({ note }) => note), [undefined, 'sem gelo'])
  })

  test('an order that changed after the first one arrived is another one only if the customer asks', async (context) => {
    const reused = answer(problem(422, 'IDEMPOTENCY_KEY_REUSED'))
    const { page, orders, send, fill, confirmation, cartOf } = await checkoutOf(context, { store: STORE, lines: [bowl], answers: [(route) => route.abort(), reused, reused, accept] })
    const dialog = page.getByRole('dialog')
    await fill()
    await send.click()
    await page.locator('.notice:visible').waitFor()
    await page.getByLabel('Nome').fill('Outra Pessoa')
    await send.click()

    await dialog.waitFor()
    assert.equal(await textOf(dialog), 'A loja já tem seu pedido anterior Ele chegou antes da queda, sem o que você mudou agora. Para mudar esse pedido, fale com a loja. Não enviar outro Enviar outro pedido')
    assert.equal(await page.evaluate('document.activeElement.textContent'), 'Não enviar outro')
    assert.deepEqual(await violationsOf(page), [])
    await shot(page, 'already-sent')
    await dialog.getByRole('button', { name: 'Não enviar outro' }).click()
    await wait(300)
    assert.equal(orders.length, 2)
    assert.equal((await cartOf(STORE)).length, 1)

    await send.click()
    await dialog.getByRole('button', { name: 'Enviar outro pedido' }).click()
    await confirmation.waitFor()
    assert.deepEqual(orders.map(({ key }) => key === orders[0].key), [true, true, true, false])
  })

  test('a refusal that the page cannot explain leads to the cart', async (context) => {
    const { page, send, fill } = await checkoutOf(context, { store: STORE, lines: [bowl], answers: [answer(problem(422, 'RULE_VIOLATION', [{ code: 'PAYMENT_METHOD_NOT_AVAILABLE', path: 'payment.method' }]))] })
    await fill()
    await send.click()
    const notice = page.locator('.notice:visible')
    await notice.waitFor()
    assert.equal(await textOf(notice), 'O pedido não foi enviado Confira seus dados e tente de novo. Rever pedido')
    assert.equal(await page.getByLabel('Nome').inputValue(), customer.name)
    await shot(page, 'refused')
    await notice.getByRole('link').click()
    await page.waitForURL(`${site}/${STORE}/cart`)
  })

  test('a store without a payment takes no order, and says so', async (context) => {
    const { page, orders, send, fill } = await checkoutOf(context, { store: `${STORE}-sem-pagamento`, lines: [bowl] })
    assert.equal(await textOf(page.locator('#payment')), 'Pagamento Pagamento A loja ainda não recebe pedidos por aqui Falta ela definir as formas de pagamento.')
    assert.deepEqual(await violationsOf(page), [])
    await fill()
    await send.click()
    assert.equal(await page.evaluate('document.activeElement.id'), 'no-payment')
    await assertInSight(page, '#no-payment')
    await shot(page, 'no-payment')
    assert.deepEqual(orders, [])
  })
})
