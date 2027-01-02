import { amountsOf, priceOrder, type OrderAmounts } from '../../rules-ts/order-price.ts'
import { cartOf } from './cart'
import { followCart } from './cart-bar'
import { canBeDelivered, canBeOrdered, cheapestAreaOf, dependsOnNeighborhood, findIn, isAvailable, nameOf, partOf, readMenu, rowsOf, type AvailableRow, type Menu } from './menu'
import { moneyFormat } from './money'
import { orderForm, type Entered } from './order-form'
import { forgetSentOrder, itemOf, keepSentOrder, readSentOrder, sentOrderOf, showSentOrder, sumOf, type SentOrder } from './sent-order'
import { fromTemplate, write } from './text'

interface Order {
  rows: AvailableRow[]
  /** Every line of the cart, also the ones that cannot be ordered. */
  lines: string[]
  /** With the lowest fee while the neighborhood is not chosen. */
  amounts: OrderAmounts
  entered: Entered
  missing: string[]
  menu: Menu
}

type Failure = 'offline' | 'unconfirmed' | 'refused'

interface Problem {
  errors?: { path?: string }[]
}

const MAX_WAIT_MS = 15_000

export function showCheckout(form: HTMLFormElement): () => void {
  const store = form.dataset.store ?? ''
  const cart = cartOf(store)
  const format = moneyFormat(form.dataset.currency)
  const fields = orderForm(form)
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
    const { entered, missing } = fields.read()
    const { fulfillment, neighborhoodId = cheapestAreaOf(menu.settings)?.id } = entered
    const amounts = amountsOf({ items: available.map(({ line }) => line.item), fulfillment, neighborhoodId }, menu.settings, findIn(menu))
    if (!menu.open || !amounts || !canBeOrdered(amounts.subtotal, menu.settings)) return undefined
    return { rows: available, lines: rows.map(({ line }) => line.id), amounts, entered, missing, menu }
  }

  const show = () => {
    if (isSent) return
    const isEmpty = cart.read().length === 0
    form.hidden = isEmpty
    document.getElementById('empty-cart')?.toggleAttribute('hidden', !isEmpty)
    const order = readOrder()
    if (order) showOrder(order)
  }

  const showOrder = ({ rows, amounts, entered, menu }: Order) => {
    const isPickup = entered.fulfillment === 'PICKUP'
    const isLowest = !isPickup && !entered.neighborhoodId && dependsOnNeighborhood(menu.settings)
    items.show(rows.map((row, index) => itemOf({ name: nameOf(row), quantity: row.line.item.quantity, total: amounts.items[index]?.total ?? 0 }, format)))
    sum.show([sumOf(isPickup ? 'pickup' : isLowest ? 'lowest' : 'delivery', amounts, format)])
    for (const price of form.querySelectorAll('.send .price')) write(price, document.querySelector('#order-sum .total dd')?.textContent ?? '')

    document.getElementById('address')?.toggleAttribute('hidden', isPickup)
    document.getElementById('pickup')?.toggleAttribute('hidden', !isPickup)
    document.getElementById('change-field')?.toggleAttribute('hidden', entered.payment.method !== 'CASH')
    showText('neighborhood', '.hint', entered.neighborhoodId ? fromTemplate('fee-hint-template', { fee: format(amounts.deliveryFee) }) : undefined)
    const change = (entered.payment.changeFor ?? -1) - amounts.total
    showText('change', '.hint', change >= 0 && !isLowest ? fromTemplate('change-hint-template', { change: format(change) }) : undefined)
    showText('change', '.error span', fromTemplate('change-error-template', { total: format(amounts.total) }))
  }

  const showText = (field: string, part: string, text: HTMLElement | undefined) => {
    const place = document.querySelector(`#${field}-message ${part}`)
    if (place) write(place, text?.textContent ?? '')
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

  const post = (body: unknown) =>
    fetch(form.action, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'Idempotency-Key': idempotencyKey },
      body: JSON.stringify(body),
      signal: AbortSignal.timeout(MAX_WAIT_MS),
    })

  const handleRefusal = async (response: Response) => {
    const problem: Problem = await response.json().catch(() => ({}))
    if (!fields.showErrors(problem.errors?.flatMap(({ path }) => path ?? []) ?? [])) showFailure('refused')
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
    showFailure()
    const { rows, entered, missing, menu } = order
    const draft = { items: rows.map(({ line }) => line.item), ...entered }
    const price = priceOrder(draft, menu.settings, findIn(menu))
    const problems = price.errors ?? []
    if (fields.showErrors([...missing, ...problems.map(({ path }) => path)])) return
    if (price.errors) return problems.some(({ code }) => code === 'BELOW_MINIMUM_ORDER') ? location.assign(form.dataset.cart ?? '') : showFailure('refused')

    button?.focus()
    setSending(true)
    try {
      const response = await post({ ...draft, expectedTotal: price.total })
      if (response.ok) confirm(sentOrderOf(await response.json()), order)
      else if (response.status < 500) await handleRefusal(response)
      else showFailure('unconfirmed')
    } catch (error) {
      showFailure(error instanceof DOMException && error.name === 'TimeoutError' ? 'unconfirmed' : 'offline')
    } finally {
      setSending(false)
    }
  }

  const open = () => {
    const order = readOrder()
    if (!order) return location.replace(form.dataset.cart ?? '')
    const pickup = form.querySelector<HTMLInputElement>('input[type=radio][value=PICKUP]')
    if (pickup && !canBeDelivered(order.amounts.subtotal, order.menu.settings)) pickup.checked = true
  }

  form.addEventListener('input', show)
  form.addEventListener('submit', (event) => {
    event.preventDefault()
    if (!isSending) void send()
  })
  for (const submit of form.querySelectorAll('button')) submit.disabled = false

  const sent = readSentOrder(store)
  if (cart.read().length > 0) {
    forgetSentOrder(store)
    open()
  } else if (sent) {
    isSent = true
    showSentOrder(sent, format)
  }
  followCart(store, show)
  return show
}
