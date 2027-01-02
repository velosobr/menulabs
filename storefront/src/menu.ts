import { subtotalErrors, type DeliveryArea, type DeliverySettings, type OrderSettings } from '../../rules-ts/order-price.ts'
import { priceProduct, type Product } from '../../rules-ts/product-price.ts'
import type { Cart, CartLine } from './cart'
import { loadInTurn } from './images'
import { update } from './refresh'

export interface MenuProduct {
  product: Product
  name: string
  photo: { srcset: string } | null
  variants: Record<string, string>
  options: Record<string, string>
}

export interface Menu {
  products: MenuProduct[]
  settings: OrderSettings
  open: boolean
  paused: boolean
}

export interface Row {
  line: CartLine
  product: MenuProduct | undefined
  /** `undefined` when the item cannot be ordered. */
  unitPrice: number | undefined
  canBeEdited: boolean
}

export type AvailableRow = Row & { unitPrice: number }

export const readMenu = () => JSON.parse(document.getElementById('cart-data')?.dataset.menu ?? '') as Menu

export const findIn = ({ products }: Menu) => (id: string) => products.find(({ product }) => product.id === id)?.product

export const rowsOf = (cart: Cart, { products }: Menu): Row[] =>
  cart.read().map((line) => {
    const product = products.find(({ product: { id } }) => id === line.item.productId)
    const price = priceProduct(product?.product, line.item)
    if ('unitPrice' in price) return { line, product, unitPrice: price.unitPrice, canBeEdited: true }
    return { line, product, unitPrice: undefined, canBeEdited: price.errors.every(({ code }) => code !== 'PRODUCT_UNAVAILABLE') }
  })

export const isAvailable = (row: Row): row is AvailableRow => row.unitPrice !== undefined

export const nameOf = ({ product, line }: Pick<Row, 'product' | 'line'>) => product?.name ?? line.names.product ?? ''

const areasOf = ({ delivery }: DeliverySettings): DeliveryArea[] => (delivery?.mode === 'BY_NEIGHBORHOOD' ? delivery.areas : [])

export const cheapestAreaOf = (settings: DeliverySettings) =>
  areasOf(settings).reduce<DeliveryArea | undefined>((best, area) => (best && best.fee <= area.fee ? best : area), undefined)

export const dependsOnNeighborhood = (settings: DeliverySettings) => new Set(areasOf(settings).map(({ fee }) => fee)).size > 1

export const canBeDelivered = (subtotal: number, settings: DeliverySettings) => settings.delivery !== null && subtotalErrors(subtotal, 'DELIVERY', settings).length === 0

/** In at least one of the ways that the store offers. */
export const canBeOrdered = (subtotal: number, settings: DeliverySettings) =>
  canBeDelivered(subtotal, settings) || (settings.pickupEnabled && subtotalErrors(subtotal, 'PICKUP', settings).length === 0)

/** A part of the page that the script fills, changing only what is different. */
export function partOf(id: string) {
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
