import { amountsOf, MAX_ITEMS, MAX_QUANTITY, subtotalErrors, type DeliverySettings, type OrderAmounts, type OrderSelection } from '../../rules-ts/order-price.ts'
import { priceProduct, type Product } from '../../rules-ts/product-price.ts'
import { cartOf, type CartLine, type ChosenItem } from './cart'
import { followCart } from './cart-bar'
import { loadInTurn } from './images'
import { moneyFormat } from './money'
import { update } from './refresh'
import { fromTemplate, write } from './text'
import { offerUndo } from './undo'

/** What `order-ready` carries. `items` are `OrderRequestItem`s of the contract. */
export interface ReadyOrder {
  items: ChosenItem[]
  subtotal: number
}

interface MenuProduct {
  product: Product
  name: string
  photo: { srcset: string } | null
  variants: Record<string, string>
  options: Record<string, string>
}

interface Menu {
  products: MenuProduct[]
  settings: DeliverySettings
  open: boolean
}

interface Row {
  line: CartLine
  product: MenuProduct | undefined
  /** `undefined` when the item cannot be ordered. */
  unitPrice: number | undefined
  canBeEdited: boolean
}

type AvailableRow = Row & { unitPrice: number }

export function showCart(form: HTMLFormElement): () => void {
  const store = form.dataset.store ?? ''
  const cart = cartOf(store)
  const format = moneyFormat(form.dataset.currency)
  const parts = Object.fromEntries(['notices', 'lines', 'sum'].map((id) => [id, partOf(id)]))
  let order: ReadyOrder | undefined
  let prices = new Map<string, number>()

  const show = () => {
    const { products, settings, open } = readMenu()
    const rows = cart.read().map((line): Row => {
      const product = products.find(({ product: { id } }) => id === line.item.productId)
      const price = priceProduct(product?.product, line.item)
      if ('unitPrice' in price) return { line, product, unitPrice: price.unitPrice, canBeEdited: true }
      return { line, product, unitPrice: undefined, canBeEdited: price.errors.every(({ code }) => code !== 'PRODUCT_UNAVAILABLE') }
    })
    const items = rows.filter(isAvailable).map(({ line }) => line.item)
    prices = new Map(rows.filter(isAvailable).map(({ line, unitPrice }) => [line.id, unitPrice]))
    const selection = selectionOf(items, settings)
    const amounts = amountsOf(selection, settings, (id) => products.find(({ product }) => product.id === id)?.product)
    order = open && amounts && canBeOrdered(amounts.subtotal, settings) ? { items, subtotal: amounts.subtotal } : undefined

    parts.lines?.show(rows.map((row) => lineOf(row, format)))
    parts.sum?.show(amounts ? [sumOf(amounts, format)] : [])
    parts.notices?.show([
      ...soldOutNotice(rows),
      ...invalidChoiceNotice(rows),
      ...tooManyNotice(items.length),
      ...priceNotice(rows.filter(isAvailable), format),
      ...(amounts ? minimumNotice(amounts.subtotal, selection, settings, format) : []),
    ])
    for (const price of form.querySelectorAll('#send .price, .spoken .price')) write(price, document.querySelector('#sum .total dd')?.textContent ?? '')
    const button = form.querySelector<HTMLButtonElement>('#send button')
    if (button) button.disabled = !order
    form.hidden = rows.length === 0
    document.getElementById('empty-cart')?.toggleAttribute('hidden', rows.length > 0)
  }

  const undo = offerUndo((line, index) => {
    cart.restore(line, index)
    show()
    document.querySelector<HTMLElement>(`#actions-${CSS.escape(line.id)} .remove`)?.focus()
  })

  form.addEventListener('click', ({ target }) => {
    const pressed = (target as Element).closest<HTMLElement>('[data-step], .remove')
    const id = pressed?.closest<HTMLElement>('.line')?.id.replace('line-', '')
    const lines = cart.read()
    const line = lines.find((other) => other.id === id)
    if (!pressed || !line || pressed.getAttribute('aria-disabled') === 'true') return
    if (!pressed.dataset.step) {
      const { name = '' } = readMenu().products.find(({ product }) => product.id === line.item.productId) ?? { name: line.names.product }
      cart.remove(line.id)
      show()
      return undo(line, lines.indexOf(line), name)
    }
    cart.setQuantity(line.id, line.item.quantity + Number(pressed.dataset.step))
    show()
  })
  form.addEventListener('submit', (event) => {
    event.preventDefault()
    // TODO(site-checkout): open the checkout, which reads the same cart.
    if (!order) return
    cart.acceptPrices(prices)
    show()
    form.dispatchEvent(new CustomEvent('order-ready', { detail: order, bubbles: true }))
  })
  followCart(store, show)
  return show
}

const readMenu = () => JSON.parse(document.getElementById('cart-data')?.dataset.menu ?? '') as Menu

function partOf(id: string) {
  const live = document.getElementById(id) as Element
  let known = live.cloneNode(true) as Element
  return {
    show: (content: Element[]) => {
      const next = known.cloneNode(false) as Element
      next.append(...content)
      update(live, known, next, () => {})
      loadInTurn(live.querySelectorAll<HTMLImageElement>('img:not([srcset])'))
      known = next
    },
  }
}

function selectionOf(items: ChosenItem[], { delivery }: DeliverySettings): OrderSelection {
  if (!delivery) return { items, fulfillment: 'PICKUP' }
  const areas = delivery.mode === 'BY_NEIGHBORHOOD' ? delivery.areas : []
  const cheapest = areas.reduce((best, area) => (best && best.fee <= area.fee ? best : area), areas[0])
  return { items, fulfillment: 'DELIVERY', neighborhoodId: cheapest?.id }
}

const canBeOrdered = (subtotal: number, settings: DeliverySettings) =>
  (settings.pickupEnabled && subtotalErrors(subtotal, 'PICKUP', settings).length === 0) ||
  (settings.delivery !== null && subtotalErrors(subtotal, 'DELIVERY', settings).length === 0)

function lineOf({ line, product, unitPrice, canBeEdited }: Row, format: (value: number) => string): HTMLElement {
  const { id, item } = line
  const isOut = unitPrice === undefined
  const flags = {
    '.sold-out-flag': isOut && !canBeEdited,
    '.choice-flag': isOut && canBeEdited,
    '.price-flag': !isOut && unitPrice !== line.unitPrice,
    '.note-flag': canBeEdited && line.hasNote && !item.note,
  }
  const element = fromTemplate('line-template', {
    id,
    product: encodeURIComponent(item.productId),
    name: nameOf({ product, line }),
    choices: choicesOf(line, product).join(', '),
    note: item.note ?? '',
    price: format((unitPrice ?? line.unitPrice) * item.quantity),
    quantity: String(item.quantity),
    before: format(line.unitPrice * item.quantity),
  })
  element.classList.toggle('sold-out', isOut)
  for (const [flag, isShown] of Object.entries(flags)) if (!isShown) element.querySelector(flag)?.remove()
  if (isOut) element.querySelector('.stepper')?.remove()
  if (!canBeEdited) element.querySelector('.edit')?.remove()
  const hasChoices = Boolean(item.variantId) || item.options.length > 0
  if (!hasChoices || !item.note) element.querySelector('.separator')?.remove()
  if (!hasChoices) element.querySelector('.chosen')?.remove()
  if (!item.note) element.querySelector('.note')?.remove()
  if (!hasChoices && !item.note) element.querySelector('.choice')?.remove()
  showPhoto(element, product?.photo)
  for (const step of element.querySelectorAll<HTMLElement>('[data-step]')) {
    const isMore = step.dataset.step === '1'
    step.id = `${isMore ? 'more' : 'less'}-${id}`
    step.setAttribute('aria-disabled', String(isMore ? item.quantity >= MAX_QUANTITY : item.quantity <= 1))
  }
  return element
}

const isAvailable = (row: Row): row is AvailableRow => row.unitPrice !== undefined

const nameOf = ({ product, line }: Pick<Row, 'product' | 'line'>) => product?.name ?? line.names.product ?? ''

function soldOutNotice(rows: Row[]): HTMLElement[] {
  const names = [...new Set(rows.filter(({ canBeEdited }) => !canBeEdited).map(nameOf))]
  if (names.length === 0) return []
  return [fromTemplate(names.length === 1 ? 'one-sold-out-template' : 'many-sold-out-template', { names: names.join(', ') })]
}

function invalidChoiceNotice(rows: Row[]): HTMLElement[] {
  const names = [...new Set(rows.filter((row) => !isAvailable(row) && row.canBeEdited).map(nameOf))]
  return names.length > 0 ? [fromTemplate('invalid-choice-template', { names: names.join(', ') })] : []
}

const tooManyNotice = (count: number) =>
  count > MAX_ITEMS ? [fromTemplate('too-many-template', { max: String(MAX_ITEMS), excess: String(count - MAX_ITEMS) })] : []

function priceNotice(rows: AvailableRow[], format: (value: number) => string): HTMLElement[] {
  const [changed, ...others] = rows.filter(({ line, unitPrice }) => unitPrice !== line.unitPrice)
  if (!changed) return []
  const difference = (changed.unitPrice - changed.line.unitPrice) * changed.line.item.quantity
  const id = others.length > 0 ? 'many-prices-template' : difference > 0 ? 'price-up-template' : 'price-down-template'
  return [fromTemplate(id, { names: nameOf(changed), difference: format(Math.abs(difference)) })]
}

function choicesOf({ item, names }: CartLine, product: MenuProduct | undefined): string[] {
  const size = item.variantId && (product?.variants[item.variantId] ?? names.variant)
  const options = item.options.map(({ groupId, optionId, quantity }) => {
    const key = `${groupId} ${optionId}`
    const name = product?.options[key] ?? names[key] ?? ''
    return quantity > 1 ? `${quantity} ${name}` : name
  })
  return [size, ...options].filter((name): name is string => Boolean(name))
}

function showPhoto(line: HTMLElement, photo: MenuProduct['photo'] | undefined): void {
  const image = line.querySelector('img')
  line.querySelector(photo ? '.no-photo' : '.missing')?.remove()
  if (!photo) return image?.remove()
  image?.setAttribute('data-srcset', photo.srcset)
}

const sumOf = ({ subtotal, deliveryFee, total }: OrderAmounts, format: (value: number) => string) =>
  fromTemplate('sum-template', { subtotal: format(subtotal), fee: format(deliveryFee), total: format(total) })

function minimumNotice(subtotal: number, { fulfillment }: OrderSelection, settings: DeliverySettings, format: (value: number) => string): HTMLElement[] {
  return subtotalErrors(subtotal, fulfillment, settings)
    .filter(({ code }) => code === 'BELOW_MINIMUM_ORDER')
    .map(() => fromTemplate('minimum-template', { missing: format(settings.minimumOrder - subtotal), minimum: format(settings.minimumOrder) }))
}
