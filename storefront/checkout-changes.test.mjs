import assert from 'node:assert/strict'
import { describe, test } from 'node:test'
import { setTimeout as wait } from 'node:timers/promises'
import { answer, checkoutOf, customer, line, problem, received, textOf } from './checkout-tools.mjs'
import { path, PHONE, site, violationsOf } from './site.mjs'

const STORE = 'marmita-da-lu-aberta'
const lines = [line('bowl', 'tigela', 2400, { quantity: 2 }), line('juice', 'suco', 800)]
const drop = (route) => route.abort('internetdisconnected')
const accept = answer(received.response)
const refuse = (...codes) => answer(problem(422, 'RULE_VIOLATION', codes.map(([code, field]) => ({ code, path: field }))))

/** An open checkout, with everything typed. `become` shows the page of a sample store with something different. */
async function ready(context, { isPickup = true, neighborhood = 'Jardim', ...options } = {}) {
  const checkout = await checkoutOf(context, { store: STORE, lines, isPickup, ...options })
  const { page, fill } = checkout
  let variant
  await page.route(`**/${STORE}/checkout`, async (route) => {
    if (!variant) return route.continue()
    const changed = await route.fetch({ url: `${site}/${STORE}-${variant}/checkout` })
    return route.fulfill({ response: changed, body: (await changed.text()).replaceAll(`${STORE}-${variant}`, STORE) })
  })
  const become = (name) => (variant = name)
  const readAgain = () =>
    page.evaluate(() => {
      const now = Date.now()
      Date.now = () => now + 60_000
      window.dispatchEvent(new PageTransitionEvent('pageshow'))
    })
  await fill()
  if (!isPickup) {
    await page.getByLabel('Bairro').selectOption(neighborhood)
    await page.getByLabel('Rua').fill('Rua das Acácias')
    await page.getByLabel('Número').fill('120')
  }
  const dialog = page.getByRole('dialog')
  return { ...checkout, become, readAgain, dialog, notice: page.locator('.notice:visible') }
}

describe('key', { concurrency: 3 }, () => {
  test('is the same after the page is open again, and the store gets one order', async (context) => {
    const { page, orders, send, fill, notice, confirmation } = await ready(context, { answers: [drop, accept] })
    await send.click()
    assert.equal(await textOf(notice), 'Você está sem internet Não sabemos se o pedido chegou. Tente de novo: ele não será duplicado. Tentar de novo')

    await page.reload({ waitUntil: 'networkidle' })
    await fill()
    await send.click()
    await confirmation.waitFor()

    assert.equal(orders[1].key, orders[0].key)
    assert.deepEqual(orders[1].body, orders[0].body)
  })

  test('is another one in the next order', async (context) => {
    const { page, orders, send, fill, keep, confirmation } = await ready(context, { answers: [accept, accept] })
    await send.click()
    await confirmation.waitFor()

    await keep(STORE, lines)
    await page.reload({ waitUntil: 'networkidle' })
    await fill()
    await send.click()
    await confirmation.waitFor()
    assert.notEqual(orders[1].key, orders[0].key)
  })

  test('is another one two hours after a failure', async (context) => {
    const { page, orders, send, notice } = await ready(context, { answers: [drop, drop, drop] })
    const age = (milliseconds) =>
      page.evaluate(
        ([key, elapsed]) => {
          const kept = JSON.parse(localStorage.getItem(key))
          localStorage.setItem(key, JSON.stringify({ ...kept, usedAt: kept.usedAt - elapsed }))
        },
        [`menulabs-key:${STORE}`, milliseconds],
      )
    const MINUTE = 60_000
    for (const elapsed of [115 * MINUTE, 121 * MINUTE, 0]) {
      await send.click()
      await notice.waitFor()
      await page.waitForFunction(() => !document.querySelector('[data-sending]'))
      await age(elapsed)
    }
    assert.equal(orders[1].key, orders[0].key)
    assert.notEqual(orders[2].key, orders[0].key)
  })

  test('is the same when the customer changes the order after a failure, so that the server can tell', async (context) => {
    const { page, orders, send, notice, confirmation } = await ready(context, { answers: [drop, accept] })
    await send.click()
    await notice.waitFor()
    await page.getByLabel('Nome').fill('Outra Pessoa')
    await send.click()
    await confirmation.waitFor()

    assert.equal(orders[1].key, orders[0].key)
    assert.equal(orders[1].body.customer.name, 'Outra Pessoa')
  })

  test('goes with the same content when nothing was edited, even if the store changed', async (context) => {
    for (const variant of ['tigela-mais-cara', 'fechada']) {
      const { page, orders, send, notice, confirmation, become, readAgain } = await ready(context, { answers: [drop, accept] })
      await send.click()
      await notice.waitFor()
      become(variant)
      await readAgain()
      await page.waitForResponse('**/checkout')
      await notice.getByRole('button', { name: 'Tentar de novo' }).click()
      await confirmation.waitFor()
      assert.deepEqual(orders[1], orders[0], variant)
    }
  })

  test('sends one order from two tabs', async (context) => {
    const { page, orders, send } = await ready(context)
    const other = await page.context().newPage()
    await other.goto(`${site}/${STORE}/checkout`, { waitUntil: 'networkidle' })
    let release
    const sent = []
    for (const tab of [page, other]) {
      await tab.unroute('**/api/**')
      await tab.route('**/api/**', async (route) => {
        sent.push(tab)
        if (sent.length === 1) await new Promise((resolve) => (release = resolve))
        await route.fulfill(received.response)
      })
    }
    await other.getByRole('radio', { name: 'Retirada' }).check()
    await other.getByLabel('Nome').fill(customer.name)
    await other.getByLabel('Celular').fill(customer.phone)

    await send.click()
    await wait(200)
    await other.getByRole('button', { name: 'Enviar pedido' }).click()
    await wait(300)
    release()
    await page.getByRole('heading', { name: 'Pedido recebido' }).waitFor()
    await other.locator('#empty-cart').waitFor()
    await wait(300)
    assert.equal(sent.length, 1)
    assert.equal(orders.length, 1)
  })

  for (const [situation, fail] of Object.entries({
    'another request with the key is running': answer(problem(409, 'REQUEST_IN_PROGRESS')),
  })) {
    test(`may be sent again when ${situation}`, async (context) => {
      const { orders, send, notice, confirmation } = await ready(context, { answers: [fail, accept] })
      await send.click()
      assert.match(await textOf(notice), /^Não conseguimos confirmar o pedido/)
      await notice.getByRole('button').click()
      await confirmation.waitFor()
      assert.equal(orders[1].key, orders[0].key)
    })
  }

  test('says nothing about the customer', async (context) => {
    const { page, send, notice } = await ready(context, { answers: [drop] })
    await send.click()
    await notice.waitFor()
    assert.deepEqual(Object.keys(JSON.parse(await page.evaluate((key) => localStorage.getItem(key), `menulabs-key:${STORE}`))), ['key', 'usedAt'])
  })
})

describe('changes', { concurrency: 3 }, () => {
  const reasons = {
    'tigela-mais-cara': ['O total agora é R$ 60,00', 'Tigela da casa subiu R$ 4,00 enquanto você finalizava. Antes, o total era R$ 56,00.', 6000],
    'tigela-mais-barata': ['O total agora é R$ 50,00', 'Tigela da casa desceu R$ 6,00 enquanto você finalizava. Antes, o total era R$ 56,00.', 5000],
    'sem-suco': ['O total agora é R$ 48,00', 'Suco de laranja acabou enquanto você finalizava e não vai no pedido. Antes, o total era R$ 56,00.', 4800],
  }
  for (const [variant, [title, reason, total]] of Object.entries(reasons)) {
    test(`of the store (${variant}) are asked before the order goes, and nothing typed is lost`, async (context) => {
      const { page, orders, send, confirmation, become, readAgain, dialog } = await ready(context, { answers: [accept] })
      become(variant)
      await readAgain()
      await page.locator('#order-sum').getByText(title.slice(-8)).first().waitFor()
      assert.equal(await dialog.count(), 0, 'it does not interrupt who is typing')

      await send.click()
      assert.equal(await textOf(dialog), `${title} ${reason} Rever pedido Enviar por ${title.slice(-8)}`)
      assert.equal(await page.evaluate('document.activeElement.textContent'), 'Rever pedido')
      assert.deepEqual(await violationsOf(page), [])
      await page.screenshot({ path: path(`dist-pages/checkout-${variant}-390.png`) })
      await dialog.getByRole('button', { name: 'Rever pedido' }).click()
      assert.equal(await dialog.count(), 0)
      assert.equal(await page.getByLabel('Nome').inputValue(), customer.name)
      await send.click()
      await page.keyboard.press('Escape')
      assert.equal(await dialog.count(), 0)
      assert.deepEqual(orders, [])

      await send.click()
      await dialog.getByRole('button', { name: /^Enviar por/ }).click()
      await confirmation.waitFor()
      assert.equal(orders[0].body.expectedTotal, total)
      assert.equal(orders[0].body.items.length, variant === 'sem-suco' ? 1 : 2)
    })
  }

  test('of the fee are asked too', async (context) => {
    const { page, orders, send, confirmation, become, readAgain, dialog } = await ready(context, { isPickup: false, answers: [accept] })
    become('taxa-maior')
    await readAgain()
    await page.getByText('Entrega neste bairro: R$ 9,00').waitFor()
    assert.equal(await page.getByLabel('Bairro').inputValue(), 'jardim')

    await send.click()
    assert.match(await textOf(dialog), /^O total agora é R\$ 65,00 A taxa de entrega mudou enquanto você finalizava\. Antes, o total era R\$ 63,00\./)
    await dialog.getByRole('button', { name: 'Enviar por' }).click()
    await confirmation.waitFor()
    assert.equal(orders[0].body.expectedTotal, 6500)
  })

  test('that only the server knows bring the new total, and go only if the customer agrees', async (context) => {
    const { orders, send, confirmation, become, dialog, cartOf } = await ready(context, { answers: [refuse(['TOTAL_CHANGED', 'expectedTotal']), accept] })
    become('tigela-mais-cara')
    await send.click()

    await dialog.waitFor()
    assert.match(await textOf(dialog), /^O total agora é R\$ 60,00 Tigela da casa subiu R\$ 4,00/)
    await wait(300)
    assert.equal(orders.length, 1)
    assert.equal((await cartOf(STORE)).length, 2)
    await dialog.getByRole('button', { name: 'Enviar por' }).click()
    await confirmation.waitFor()
    assert.deepEqual(orders.map(({ body }) => body.expectedTotal), [5600, 6000])
  })

  test('that the page cannot explain are never sent again by themselves', async (context) => {
    const { orders, send, notice } = await ready(context, { answers: [refuse(['TOTAL_CHANGED', 'expectedTotal'])] })
    await send.click()

    await notice.waitFor()
    assert.match(await textOf(notice), /^O pedido não foi enviado/)
    await wait(300)
    assert.equal(orders.length, 1)
  })

  test('that end every item lead to the cart, which says so', async (context) => {
    const { page, orders, send, become, readAgain } = await ready(context)
    become('sem-nada')
    await readAgain()
    await page.waitForFunction(() => !JSON.parse(document.getElementById('cart-data').dataset.menu).products[0].product.available)
    await send.click()
    await page.waitForURL('**/cart')
    assert.deepEqual(orders, [])
  })

  for (const [variant, code, expected] of [
    ['fechada', 'STORE_CLOSED', 'A loja acabou de fechar Abre amanhã às 11h. Seu pedido fica guardado neste aparelho, e você envia quando ela abrir. Ver cardápio Guardar pedido'],
    ['pausada', 'STORE_PAUSED', 'A loja pausou os pedidos Seu pedido fica guardado neste aparelho, e você envia quando ela voltar. Ver cardápio Guardar pedido'],
  ]) {
    test(`when the store stops (${variant}) keep the order, whoever notices it first`, async (context) => {
      const { page, orders, send, become, dialog, cartOf } = await ready(context, { answers: [refuse([code])] })
      become(variant)
      await send.click()
      await dialog.waitFor()
      assert.equal(await textOf(dialog), expected)
      assert.deepEqual(await violationsOf(page), [])
      await page.screenshot({ path: path(`dist-pages/checkout-${variant}-390.png`) })
      await dialog.getByRole('button', { name: 'Guardar pedido' }).click()
      assert.equal(await page.getByLabel('Nome').inputValue(), customer.name)

      await send.click()
      assert.equal(await textOf(dialog), expected)
      assert.equal(orders.length, 1, 'the page already knows')
      await dialog.getByRole('button', { name: 'Ver cardápio' }).click()
      await page.waitForURL(`**/${STORE}`)
      assert.equal((await cartOf(STORE)).length, 2)
    })
  }

  for (const whoKnows of ['the page', 'the server']) {
    test(`of the neighborhoods, known by ${whoKnows}, keep the rest and offer the pickup`, async (context) => {
      const isServer = whoKnows === 'the server'
      const { page, orders, send, confirmation, become, readAgain, notice } = await ready(context, { isPickup: false, answers: [...(isServer ? [refuse(['NEIGHBORHOOD_NOT_SERVED', 'neighborhoodId'])] : []), accept] })
      if (isServer) await send.click()
      else {
        become('sem-jardim')
        await readAgain()
      }
      await notice.waitFor()
      assert.equal(await textOf(notice), 'Sem entrega em Jardim Escolha outro bairro ou retire na loja. Retirar na loja')
      assert.equal(await textOf(page.locator('#neighborhood-message')), 'A loja não entrega mais neste bairro.')
      assert.equal(await page.locator('#neighborhood').evaluate((list) => list.selectedOptions[0].textContent), 'Jardim')
      assert.equal(await page.getByLabel('Rua').inputValue(), 'Rua das Acácias')
      assert.deepEqual(await violationsOf(page), [])
      await page.screenshot({ path: path('dist-pages/checkout-neighborhood-390.png') })

      const before = orders.length
      await send.click()
      assert.equal(await page.evaluate('document.activeElement.id'), 'order-notices')
      assert.equal(orders.length, before)

      if (isServer) {
        await notice.getByRole('button', { name: 'Retirar na loja' }).click()
        assert.ok(await page.getByRole('radio', { name: 'Retirada' }).isChecked())
      } else await page.getByLabel('Bairro').selectOption('Centro')
      assert.equal(await notice.count(), 0)
      await send.click()
      await confirmation.waitFor()
      assert.equal(orders.at(-1).body.neighborhoodId, isServer ? undefined : 'centro')
    })
  }

  test('of the page never touch what the customer typed or chose', async (context) => {
    const { page, become, readAgain } = await ready(context, { isPickup: false })
    await page.getByLabel('Complemento (opcional)').fill('Apto 32')
    await page.getByRole('radio', { name: 'Dinheiro' }).check()
    await page.getByLabel('Troco para quanto?').fill('100')
    const typed = () => page.locator('#order').evaluate((form) => [...form.elements].filter(({ id, name }) => id !== 'neighborhood' && name).map(({ name, value, checked }) => [name, value, checked]))
    const before = await typed()

    for (const variant of ['sem-jardim', 'pausada', 'fechada', 'taxa-maior']) {
      become(variant)
      const answered = page.waitForResponse('**/checkout')
      await readAgain()
      await answered
      await wait(200)
      assert.deepEqual(await typed(), before, variant)
      assert.ok(await page.getByLabel('Troco para quanto?').isVisible())
    }
  })

  for (const [seconds, title] of [['15', 'Espere 1 minuto para enviar'], ['150', 'Espere 3 minutos para enviar']]) {
    test(`after too many tries the page says how long to wait, for ${seconds} seconds`, async (context) => {
      const { page, orders, send, notice, confirmation } = await ready(context, { answers: [answer(problem(429, 'TOO_MANY_REQUESTS', undefined, { 'Retry-After': seconds })), accept] })
      await send.click()
      await notice.waitFor()
      assert.equal(await textOf(notice), `${title} Recebemos muitas tentativas seguidas. Seus dados continuam aqui.`)
      assert.equal(await page.getByLabel('Nome').inputValue(), customer.name)
      await page.screenshot({ path: path('dist-pages/checkout-wait-390.png') })
      await send.click()
      await confirmation.waitFor()
      assert.equal(orders[1].key, orders[0].key)
    })
  }

  test('fit the screen with letters of twice the size', async (context) => {
    const { page, send, become, dialog } = await ready(context, { answers: [refuse(['STORE_CLOSED'])] })
    become('fechada')
    await page.evaluate('document.documentElement.style.fontSize = "200%"')
    await send.click()
    await dialog.waitFor()
    const { x, width, height } = await dialog.boundingBox()
    assert.ok(x >= 0 && x + width <= PHONE && height <= 844)
    assert.equal(await dialog.evaluate((element) => element.scrollWidth <= element.clientWidth), true)
  })
})
