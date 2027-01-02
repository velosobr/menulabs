import { priceProduct, sum, type Product, type ProductPrice, type ProductSelection, type RuleError } from './product-price.ts'

export const MAX_ITEMS = 50
export const MAX_QUANTITY = 50

export interface DeliveryArea {
  id: string
  fee: number
}

export type Delivery = { mode: 'FIXED'; fee: number } | { mode: 'BY_NEIGHBORHOOD'; areas: DeliveryArea[] }

export interface DeliverySettings {
  delivery: Delivery | null
  pickupEnabled: boolean
  minimumOrder: number
}

export interface OrderSettings extends DeliverySettings {
  paymentMethods: string[]
}

export interface OrderItem extends ProductSelection {
  productId: string
  quantity: number
}

export interface OrderSelection {
  items: OrderItem[]
  fulfillment: 'DELIVERY' | 'PICKUP'
  neighborhoodId?: string
}

export interface OrderDraft extends OrderSelection {
  payment: { method: string; changeFor?: number }
  expectedTotal?: number
}

export interface OrderAmounts {
  items: { unitPrice: number; groupCharges: Record<string, number>; total: number }[]
  subtotal: number
  deliveryFee: number
  total: number
}

export type OrderPrice = (OrderAmounts & { change?: number; errors?: undefined }) | { errors: RuleError[] }

type FindProduct = (id: string) => Product | undefined

export function priceOrder(draft: OrderDraft, settings: OrderSettings, find: FindProduct): OrderPrice {
  const amounts = amountsOf(draft, settings, find)
  const prices = pricesOf(draft, find)
  const itemProblems = itemErrors(draft.items, prices)
  const subtotal = itemProblems.length === 0 ? subtotalOf(draft.items, prices) : undefined
  const { payment, expectedTotal } = draft

  const errors = [
    ...itemProblems,
    ...deliveryErrors(draft, settings),
    ...paymentErrors(payment, settings, amounts?.total),
    ...(subtotal === undefined ? [] : subtotalErrors(subtotal, draft.fulfillment, settings)),
  ]
  if (amounts && expectedTotal !== undefined && expectedTotal !== amounts.total) {
    errors.push({ code: 'TOTAL_CHANGED', path: 'expectedTotal', params: { expected: expectedTotal, actual: amounts.total } })
  }
  if (!amounts || errors.length > 0) return { errors }
  return { ...amounts, ...(payment.changeFor !== undefined && { change: payment.changeFor - amounts.total }) }
}

/** The amounts of an order, also when it breaks a rule such as the minimum. */
export function amountsOf(order: OrderSelection, settings: DeliverySettings, find: FindProduct): OrderAmounts | undefined {
  const prices = pricesOf(order, find)
  const deliveryFee = feeOf(order, settings)
  if (itemErrors(order.items, prices).length > 0 || deliveryFee === undefined) return undefined
  const items = prices.flatMap((price, index) => ('unitPrice' in price ? [{ ...price, total: price.unitPrice * (order.items[index]?.quantity ?? 0) }] : []))
  const subtotal = subtotalOf(order.items, prices)
  return { items, subtotal, deliveryFee, total: subtotal + deliveryFee }
}

const pricesOf = ({ items }: OrderSelection, find: FindProduct) => items.map((item) => priceProduct(find(item.productId), item))

const subtotalOf = (items: OrderItem[], prices: ProductPrice[]) =>
  sum(prices.map((price, index) => ('unitPrice' in price ? price.unitPrice * (items[index]?.quantity ?? 0) : 0)))

function itemErrors(items: OrderItem[], prices: ProductPrice[]): RuleError[] {
  const errors: RuleError[] = []
  if (items.length === 0) errors.push({ code: 'EMPTY_ORDER', path: 'items' })
  if (items.length > MAX_ITEMS) errors.push({ code: 'TOO_MANY_ITEMS', path: 'items', params: { max: MAX_ITEMS, actual: items.length } })
  for (const [index, { quantity }] of items.entries()) {
    if (quantity < 1 || quantity > MAX_QUANTITY) {
      errors.push({ code: 'INVALID_QUANTITY', path: `items[${index}].quantity`, params: { min: 1, max: MAX_QUANTITY, actual: quantity } })
    }
    const price = prices[index]
    if (price && 'errors' in price) errors.push(...price.errors.map((error) => ({ ...error, path: `items[${index}].${error.path}` })))
  }
  return errors
}

export function feeOf({ fulfillment, neighborhoodId }: OrderSelection, { delivery, pickupEnabled }: DeliverySettings): number | undefined {
  if (fulfillment === 'PICKUP') return pickupEnabled ? 0 : undefined
  return delivery?.mode === 'BY_NEIGHBORHOOD' ? delivery.areas.find(({ id }) => id === neighborhoodId)?.fee : delivery?.fee
}

function deliveryErrors(order: OrderSelection, settings: DeliverySettings): RuleError[] {
  if (feeOf(order, settings) !== undefined) return []
  if (order.fulfillment === 'DELIVERY' && settings.delivery) return [{ code: 'NEIGHBORHOOD_NOT_SERVED', path: 'neighborhoodId' }]
  return [{ code: 'FULFILLMENT_NOT_AVAILABLE', path: 'fulfillment' }]
}

function paymentErrors({ method, changeFor }: OrderDraft['payment'], { paymentMethods }: OrderSettings, total: number | undefined): RuleError[] {
  const errors: RuleError[] = paymentMethods.includes(method) ? [] : [{ code: 'PAYMENT_METHOD_NOT_AVAILABLE', path: 'payment.method' }]
  if (changeFor === undefined) return errors
  const path = 'payment.changeFor'
  if (method !== 'CASH') errors.push({ code: 'CHANGE_NOT_APPLICABLE', path })
  else if (total !== undefined && changeFor < total) errors.push({ code: 'CHANGE_BELOW_TOTAL', path, params: { total, actual: changeFor } })
  return errors
}

export function subtotalErrors(subtotal: number, fulfillment: OrderSelection['fulfillment'], { minimumOrder }: DeliverySettings): RuleError[] {
  if (subtotal === 0) return [{ code: 'INVALID_SUBTOTAL', path: 'items' }]
  if (fulfillment === 'PICKUP' || subtotal >= minimumOrder) return []
  return [{ code: 'BELOW_MINIMUM_ORDER', path: 'items', params: { minimum: minimumOrder, actual: subtotal } }]
}
