import { createInterface } from 'node:readline'
import { fileURLToPath } from 'node:url'
import { chromium } from 'playwright-core'

export const site = process.env.MENULABS_BFF_URL ?? 'http://127.0.0.1:8081'

/** Adds a product without choices to the cart, and goes on to the checkout. */
export async function openCheckout(page, store, product = 'x-salada') {
  await page.goto(`${site}/${store}/products/${product}`)
  await page.getByRole('button', { name: 'Adicionar' }).click()
  await page.waitForURL('**/cart')
  await page.getByRole('button', { name: 'Continuar' }).click()
  await page.waitForURL('**/checkout')
}

export async function fillOrder(page, name) {
  await page.getByLabel('Nome').fill(name)
  await page.getByLabel('Celular').fill('(16) 99123-4567')
  await page.getByRole('radio', { name: 'Cartão' }).check()
}

export async function placeOrder(browser, { store, name }) {
  const page = await browser.newPage({ viewport: { width: 390, height: 844 } })
  page.setDefaultTimeout(15_000)
  await openCheckout(page, store)
  await fillOrder(page, name)
  const sentAt = Date.now()
  await page.getByRole('button', { name: 'Enviar pedido' }).dblclick({ force: true })
  await page.getByRole('heading', { name: 'Pedido recebido' }).waitFor()
  const confirmed = await page.getByRole('heading', { name: /^Pedido \d+$/ }).textContent()
  await page.close()
  return { number: Number(confirmed.replace('Pedido ', '')), sentAt }
}

/** Says when Chrome is open. Then reads one order in each line of the input, as JSON, and answers in the same way. */
async function placeOrdersOfInput() {
  const browser = await chromium.launch({ channel: 'chrome', timeout: 25_000 })
  try {
    console.log(JSON.stringify({ ready: true }))
    for await (const line of createInterface({ input: process.stdin })) {
      console.log(JSON.stringify(await placeOrder(browser, JSON.parse(line))))
    }
  } finally {
    await browser.close()
  }
}

if (process.argv[1] === fileURLToPath(import.meta.url)) await placeOrdersOfInput()
