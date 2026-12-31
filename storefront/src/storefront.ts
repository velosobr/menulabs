import { cartOf, removeOldCarts, type Cart, type CartLine, type NewLine } from './cart'
import { showCartBar } from './cart-bar'
import { showCart } from './cart-page'
import { followCategories } from './categories'
import { removeFailedImages } from './images'
import { sendOrders } from './order'
import { assembleProduct, type Assembly } from './product'
import { followChanges } from './refresh'

function improve(part: ParentNode): void {
  const categories = part.querySelector<HTMLElement>('.categories')
  if (categories) followCategories(categories)
  removeFailedImages(part.querySelectorAll('img[src]'))
}

function findEdited(from: Cart): CartLine | undefined {
  const id = new URLSearchParams(location.search).get('item')
  return from.read().find((line) => line.id === id && location.pathname.endsWith(`/${encodeURIComponent(line.item.productId)}`))
}

const product = document.querySelector<HTMLFormElement>('#product')
const cart = document.querySelector<HTMLFormElement>('#cart')
let assembly: Assembly | undefined
let showChangedCart: (() => void) | undefined
if (document.querySelector('#store-notice, #cart')) followChanges(improve, () => assembly?.keep() ?? (() => showChangedCart?.()))
if (product) {
  const kept = cartOf(product.dataset.store ?? '')
  const cartUrl = product.dataset.cart ?? ''
  const edited = findEdited(kept)
  assembly = assembleProduct(product, edited)
  if (edited) document.querySelector('.topbar a')?.setAttribute('href', cartUrl)
  window.addEventListener('item-ready', (event) => {
    if (event.defaultPrevented) return
    const { detail } = event as CustomEvent<NewLine>
    const isKept = edited ? kept.replace(edited.id, detail) : kept.add(detail)
    document.querySelector('#not-kept .notice')?.toggleAttribute('hidden', isKept)
    if (isKept && edited) location.replace(cartUrl)
    else if (isKept) location.assign(cartUrl)
  })
}
if (cart) showChangedCart = showCart(cart)
const cartBar = document.querySelector<HTMLElement>('#cart-bar')
if (cartBar) showCartBar(cartBar)
removeOldCarts()

const order = document.querySelector<HTMLFormElement>('#order')
if (order) sendOrders(order)

improve(document)

performance.mark('storefront-ready')
