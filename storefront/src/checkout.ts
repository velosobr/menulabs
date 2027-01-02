import { amountsOf, type OrderAmounts, type OrderSelection } from '../../rules-ts/order-price.ts'
import { cartOf } from './cart'
import { followCart } from './cart-bar'
import { findIn, isAvailable, nameOf, partOf, readMenu, rowsOf, type AvailableRow } from './menu'
import { moneyFormat } from './money'
import { forgetSentOrder, itemOf, keepSentOrder, readSentOrder, sentOrderOf, showSentOrder, sumOf, type SentOrder } from './sent-order'
import { write } from './text'

interface Order {
  rows: AvailableRow[]
  /** Every line of the cart, also the ones that cannot be ordered. */
  lines: string[]
  amounts: OrderAmounts
}

type Failure = 'offline' | 'unconfirmed' | 'refused'

interface Problem {
  errors?: { path?: string }[]
}

const MAX_WAIT_MS = 15_000

function phoneOf(typed: string): string | undefined {
  const digits = typed.replace(/\D/g, '').replace(/^55(?=\d{11}$)/, '')
  return /^[1-9]{2}9\d{8}$/.test(digits) ? `+55${digits}` : undefined
}

function markField(input: HTMLInputElement, isValid: boolean): void {
  if (isValid) input.removeAttribute('aria-invalid')
  else input.setAttribute('aria-invalid', 'true')
  const field = input.closest('.field')
  field?.querySelector('.error')?.toggleAttribute('hidden', isValid)
  field?.querySelector('.hint')?.toggleAttribute('hidden', !isValid)
}

export function showCheckout(form: HTMLFormElement): () => void {
  const store = form.dataset.store ?? ''
  const cart = cartOf(store)
  const format = moneyFormat(form.dataset.currency)
  const name = form.elements.namedItem('name') as HTMLInputElement
  const phone = form.elements.namedItem('phone') as HTMLInputElement
  const button = form.querySelector<HTMLButtonElement>('.send button')
  const items = partOf('order-items')
  const sum = partOf('order-sum')
  const idempotencyKey = crypto.randomUUID()
  let isSending = false
  let isSent = false

  const readOrder = (): Order | undefined => {
    const menu = readMenu()
    const rows = rowsOf(cart, menu)
    const available = rows.filter(isAvailable)
    const selection: OrderSelection = { items: available.map(({ line }) => line.item), fulfillment: 'PICKUP' }
    const amounts = amountsOf(selection, menu.settings, findIn(menu))
    return menu.open && amounts ? { rows: available, lines: rows.map(({ line }) => line.id), amounts } : undefined
  }

  const show = () => {
    if (isSent) return
    const isEmpty = cart.read().length === 0
    const order = readOrder()
    form.hidden = isEmpty
    document.getElementById('empty-cart')?.toggleAttribute('hidden', !isEmpty)
    if (!order) return
    items.show(order.rows.map((row, index) => itemOf({ name: nameOf(row), quantity: row.line.item.quantity, total: order.amounts.items[index]?.total ?? 0 }, format)))
    sum.show([sumOf(order.amounts, format)])
    for (const price of form.querySelectorAll('.send .price')) write(price, format(order.amounts.total))
  }

  const markFields = (invalid: HTMLInputElement[]) => {
    for (const input of [name, phone]) markField(input, !invalid.includes(input))
    invalid[0]?.focus()
  }

  const showFailure = (failure?: Failure) => {
    for (const notice of form.querySelectorAll<HTMLElement>('[data-failure]')) {
      notice.hidden = notice.dataset.failure !== failure
      if (!notice.hidden) notice.focus()
    }
  }

  const setSending = (sending: boolean) => {
    isSending = sending
    form.toggleAttribute('data-sending', sending)
    button?.setAttribute('aria-busy', String(sending))
  }

  const post = ({ rows, amounts }: Order, customer: { name: string; phone: string }) =>
    fetch(form.action, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'Idempotency-Key': idempotencyKey },
      body: JSON.stringify({
        items: rows.map(({ line }) => line.item),
        fulfillment: 'PICKUP',
        payment: { method: 'CARD' },
        expectedTotal: amounts.total,
        customer,
      }),
      signal: AbortSignal.timeout(MAX_WAIT_MS),
    })

  const handleRefusal = async (response: Response) => {
    const problem: Problem = await response.json().catch(() => ({}))
    const refused = [name, phone].filter((input) => problem.errors?.some(({ path }) => path === `customer.${input.name}`))
    if (refused.length > 0) markFields(refused)
    else showFailure('refused')
  }

  const confirm = (sent: SentOrder, { lines }: Order) => {
    isSent = true
    keepSentOrder(store, sent)
    cart.remove(...lines)
    form.reset()
    showSentOrder(sent, format)
  }

  const send = async () => {
    const order = readOrder()
    if (!order) return location.assign(form.dataset.cart ?? '')
    const customer = { name: name.value.trim(), phone: phoneOf(phone.value) }
    markFields([...(customer.name ? [] : [name]), ...(customer.phone ? [] : [phone])])
    if (!customer.name || !customer.phone) return

    button?.focus()
    showFailure()
    setSending(true)
    try {
      const response = await post(order, { name: customer.name, phone: customer.phone })
      if (response.ok) confirm(sentOrderOf(await response.json()), order)
      else if (response.status < 500) await handleRefusal(response)
      else showFailure('unconfirmed')
    } catch (error) {
      showFailure(error instanceof DOMException && error.name === 'TimeoutError' ? 'unconfirmed' : 'offline')
    } finally {
      setSending(false)
    }
  }

  form.addEventListener('submit', (event) => {
    event.preventDefault()
    if (!isSending) void send()
  })
  for (const submit of form.querySelectorAll('button')) submit.disabled = false

  const sent = readSentOrder(store)
  if (cart.read().length > 0) {
    forgetSentOrder(store)
    if (!readOrder()) location.replace(form.dataset.cart ?? '')
  } else if (sent) {
    isSent = true
    showSentOrder(sent, format)
  }
  followCart(store, show)
  return show
}
