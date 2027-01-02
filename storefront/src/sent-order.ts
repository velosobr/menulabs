import { partOf } from './menu'
import { fromTemplate } from './text'

/** What the page shows of an order that the store has. Nothing that the customer typed. */
export interface SentOrder {
  number: number
  items: { name: string; quantity: number; total: number }[]
  subtotal: number
  deliveryFee: number
  total: number
}

interface TrackedOrder extends Omit<SentOrder, 'items'> {
  items: { productName: string; quantity: number; total: number }[]
}

const PREFIX = 'menulabs-sent:'

export const sentOrderOf = ({ number, items, subtotal, deliveryFee, total }: TrackedOrder): SentOrder => ({
  number,
  items: items.map(({ productName, quantity, total: price }) => ({ name: productName, quantity, total: price })),
  subtotal,
  deliveryFee,
  total,
})

export function keepSentOrder(store: string, order: SentOrder): void {
  try {
    sessionStorage.setItem(PREFIX + store, JSON.stringify(order))
  } catch {
    return
  }
}

export function forgetSentOrder(store: string): void {
  try {
    sessionStorage.removeItem(PREFIX + store)
  } catch {
    return
  }
}

export function readSentOrder(store: string): SentOrder | undefined {
  try {
    const order = JSON.parse(sessionStorage.getItem(PREFIX + store) ?? 'null') as SentOrder | null
    return order && Number.isInteger(order.number) && Array.isArray(order.items) ? order : undefined
  } catch {
    return undefined
  }
}

export const itemOf = ({ name, quantity, total }: SentOrder['items'][number], format: (value: number) => string) =>
  fromTemplate('item-template', { name, quantity: String(quantity), price: format(total) })

export const sumOf = ({ subtotal, total }: Pick<SentOrder, 'subtotal' | 'total'>, format: (value: number) => string) =>
  fromTemplate('pickup-sum-template', { subtotal: format(subtotal), total: format(total) })

export function showSentOrder(order: SentOrder, format: (value: number) => string): void {
  const confirmation = document.getElementById('confirmation')
  document.getElementById('order-number')?.replaceChildren(String(order.number))
  partOf('sent-items').show(order.items.map((item) => itemOf(item, format)))
  partOf('sent-sum').show([sumOf(order, format)])
  document.getElementById('checkout')?.setAttribute('hidden', '')
  confirmation?.removeAttribute('hidden')
  window.scrollTo(0, 0)
  confirmation?.querySelector('h1')?.focus()
}
