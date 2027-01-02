import { amountsOf, feeOf, priceOrder, type OrderAmounts } from '../../rules-ts/order-price.ts'
import { cartOf, type CartLine } from './cart'
import { followCart } from './cart-bar'
import { invalidChoiceNotice, lostNoteNotice, soldOutNotice } from './cart-notices'
import { ask } from './dialog'
import { canBeDelivered, canBeOrdered, cheapestAreaOf, dependsOnNeighborhood, findIn, isAvailable, nameOf, partOf, readMenu, rowsOf, type AvailableRow, type Menu, type Row } from './menu'
import { moneyFormat } from './money'
import { acceptsChanges, seenIn, type Seen } from './order-changes'
import { orderForm, type Entered } from './order-form'
import { forgetOrderKey, inTurn, useOrderKey } from './order-key'
import { rememberCustomer } from './remember'
import { forgetSentOrder, itemOf, keepSentOrder, readSentOrder, sentOrderOf, showSentOrder, sumOf, type SentOrder } from './sent-order'
import { fromTemplate, write } from './text'

interface Order {
  /** Every line of the cart, also the ones that cannot be ordered. */
  rows: Row[]
  available: AvailableRow[]
  /** With the lowest fee while the neighborhood is not chosen. */
  amounts: OrderAmounts | undefined
  entered: Entered
  missing: string[]
  menu: Menu
}

/** Sent, without an answer that says whether the store has it. */
interface Pending {
  content: string
  body: string
}

export interface Checkout {
  keep: () => () => void
}

type Failure = 'offline' | 'unconfirmed' | 'refused'

interface Problem {
  code?: string
  errors?: { code: string; path?: string }[]
}

const MAX_WAIT_MS = 15_000

const SECONDS_IN_MINUTE = 60

/** `readAgain` brings the current menu and situation of the store. */
export function showCheckout(form: HTMLFormElement, readAgain: () => Promise<void>): Checkout {
  const store = form.dataset.store ?? ''
  const cart = cartOf(store)
  const format = moneyFormat(form.dataset.currency)
  const fields = orderForm(form)
  const customer = rememberCustomer(form, store)
  const button = form.querySelector<HTMLButtonElement>('.send button')
  const items = partOf('order-items')
  const sum = partOf('order-sum')
  const notices = partOf('cart-notices')
  let seen: Seen = { lines: new Set(), settings: readMenu().settings }
  let pending: Pending | undefined
  let isSending = false
  let isSent = false

  const readOrder = (): Order => {
    const menu = readMenu()
    const rows = rowsOf(cart, menu)
    const available = rows.filter(isAvailable)
    const { entered, missing } = fields.read()
    const { fulfillment, neighborhoodId = cheapestAreaOf(menu.settings)?.id } = entered
    const amounts = amountsOf({ items: available.map(({ line }) => line.item), fulfillment, neighborhoodId }, menu.settings, findIn(menu))
    return { rows, available, amounts: amounts && canBeOrdered(amounts.subtotal, menu.settings) ? amounts : undefined, entered, missing, menu }
  }

  const show = () => {
    if (isSent) return
    const order = readOrder()
    form.hidden = order.rows.length === 0
    document.getElementById('empty-cart')?.toggleAttribute('hidden', order.rows.length > 0)
    if (order.amounts) showOrder(order, order.amounts)
    notices.show(order.amounts ? noticesOf(order, order.amounts) : [])
  }

  const noticesOf = ({ rows, entered, menu: { settings } }: Order, { subtotal }: OrderAmounts) => {
    const unseen = rows.filter((row) => !seen.lines.has(row.line.id))
    const isBelowMinimum = entered.fulfillment === 'DELIVERY' && !canBeDelivered(subtotal, settings)
    const values = { missing: format(settings.minimumOrder - subtotal), minimum: format(settings.minimumOrder) }
    return [...(isBelowMinimum ? [fromTemplate('delivery-minimum-template', values)] : []), ...soldOutNotice(unseen), ...invalidChoiceNotice(unseen), ...lostNoteNotice(rows)]
  }

  const showOrder = ({ available, entered, menu }: Order, amounts: OrderAmounts) => {
    const isPickup = entered.fulfillment === 'PICKUP'
    const isLowest = !isPickup && !entered.neighborhoodId && dependsOnNeighborhood(menu.settings)
    items.show(available.map((row, index) => itemOf({ name: nameOf(row), quantity: row.line.item.quantity, total: amounts.items[index]?.total ?? 0 }, format)))
    sum.show([sumOf(isPickup ? 'pickup' : isLowest ? 'lowest' : 'delivery', amounts, format)])
    for (const price of form.querySelectorAll('.send .price')) write(price, document.querySelector('#order-sum .total dd')?.textContent ?? '')

    document.getElementById('address')?.toggleAttribute('hidden', isPickup)
    document.getElementById('pickup')?.toggleAttribute('hidden', !isPickup)
    document.getElementById('change-box')?.toggleAttribute('hidden', entered.payment.method !== 'CASH')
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

  const leave = () => location.assign(form.dataset.cart ?? '')

  const tellClosed = async (isPaused: boolean) => {
    const isKept = await ask(isPaused ? 'paused-dialog-template' : 'closed-dialog-template')
    if (!isKept) location.assign(form.dataset.menu ?? '')
  }

  const confirm = (sent: SentOrder, lines: CartLine[]) => {
    isSent = true
    pending = undefined
    keepSentOrder(store, sent)
    forgetOrderKey(store)
    cart.remove(...lines.map(({ id }) => id))
    customer.keep(sent.fulfillment !== 'PICKUP')
    form.reset()
    showSentOrder(sent, format)
  }

  const handleRefusal = async (response: Response) => {
    const { code, errors = [] }: Problem = await response.json().catch(() => ({}))
    if (response.status === 409) return showFailure('unconfirmed')
    if (code === 'IDEMPOTENCY_KEY_REUSED') {
      pending = undefined
      if (!(await ask('already-sent-dialog-template'))) return
      forgetOrderKey(store)
      return send()
    }
    if (response.status === 429) {
      const minutes = Math.max(Math.ceil(Number(response.headers.get('Retry-After')) / SECONDS_IN_MINUTE), 1)
      return fields.showNotice(minutes === 1 ? 'one-minute-template' : 'many-minutes-template', { minutes: String(minutes) })
    }
    pending = undefined
    setSending(true)
    await readAgain()
    setSending(false)
    const isRefusedFor = (...codes: string[]) => errors.some((error) => codes.includes(error.code))
    if (isRefusedFor('STORE_CLOSED', 'STORE_PAUSED')) return tellClosed(isRefusedFor('STORE_PAUSED'))
    if (isRefusedFor('NEIGHBORHOOD_NOT_SERVED')) fields.refuseNeighborhood()
    show()
    if (fields.showErrors(errors.flatMap(({ path }) => path ?? []))) return
    const order = readOrder()
    if (!order.amounts) return leave()
    if (isSame(order, order.amounts)) return showFailure('refused')
    await send()
  }

  const isSame = ({ available }: Order, { deliveryFee }: OrderAmounts) =>
    available.length === seen.lines.size && available.every(({ line, unitPrice }) => line.unitPrice === unitPrice) && deliveryFee === feeOf({ items: [], ...fields.read().entered }, seen.settings)

  const deliver = async (order: Pending) => {
    const lines = cart.read()
    let refusal: Response | undefined
    button?.focus()
    setSending(true)
    try {
      await inTurn(store, async () => {
        if (JSON.stringify(cart.read()) !== JSON.stringify(lines)) return show()
        pending = order
        const response = await fetch(form.action, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json', 'Idempotency-Key': useOrderKey(store) },
          body: order.body,
          signal: AbortSignal.timeout(MAX_WAIT_MS),
        })
        if (response.ok) confirm(sentOrderOf(await response.json()), lines)
        else if (response.status < 500) refusal = response
        else showFailure('unconfirmed')
      })
    } catch (error) {
      showFailure(error instanceof DOMException && error.name === 'TimeoutError' ? 'unconfirmed' : 'offline')
    } finally {
      setSending(false)
    }
    if (refusal) await handleRefusal(refusal)
  }

  const send = async () => {
    showFailure()
    fields.clearNotices()
    const { rows, available, amounts, entered, missing, menu } = readOrder()
    const content = JSON.stringify([rows.map(({ line }) => line), entered])
    if (pending?.content === content) return deliver(pending)
    if (!menu.open) return tellClosed(menu.paused)
    if (!amounts) return leave()
    if (menu.settings.paymentMethods.length === 0) return document.getElementById('no-payment')?.focus()

    const draft = { items: available.map(({ line }) => line.item), ...entered }
    const price = priceOrder(draft, menu.settings, findIn(menu))
    const problems = price.errors ?? []
    if (fields.showErrors([...missing, ...problems.map(({ path }) => path)])) return
    if (price.errors) return problems.some(({ code }) => code === 'BELOW_MINIMUM_ORDER') ? document.getElementById('cart-notices')?.focus() : showFailure('refused')
    if (!(await acceptsChanges({ rows, settings: menu.settings, entered, total: price.total }, seen, format))) return
    cart.acceptPrices(new Map(available.map(({ line, unitPrice }) => [line.id, unitPrice])))
    seen = seenIn(rows, menu.settings)
    show()
    await deliver({ content: JSON.stringify([cart.read(), entered]), body: JSON.stringify({ ...draft, expectedTotal: price.total }) })
  }

  const open = () => {
    customer.fill()
    const { menu, rows, amounts } = readOrder()
    if (!menu.open || !amounts) return location.replace(form.dataset.cart ?? '')
    seen = seenIn(rows, menu.settings)
    const pickup = form.querySelector<HTMLInputElement>('input[type=radio][value=PICKUP]')
    if (pickup && !canBeDelivered(amounts.subtotal, menu.settings)) pickup.checked = true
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
  followCart(store, () => {
    const { rows, menu } = readOrder()
    seen = { ...seenIn(rows, menu.settings), settings: seen.settings }
    show()
  })
  return {
    keep: () => {
      const restore = fields.keep()
      return () => {
        restore()
        show()
      }
    },
  }
}
