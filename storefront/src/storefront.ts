import { cartOf, removeOldCarts, type NewLine } from './cart'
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

const product = document.querySelector<HTMLFormElement>('#product')
const cart = document.querySelector<HTMLFormElement>('#cart')
let assembly: Assembly | undefined
let showChangedCart: (() => void) | undefined
if (document.querySelector('#store-notice, #cart')) followChanges(improve, () => assembly?.keep() ?? (() => showChangedCart?.()))
if (product) {
  assembly = assembleProduct(product)
  window.addEventListener('item-ready', (event) => {
    const isKept = !event.defaultPrevented && cartOf(product.dataset.store ?? '').add((event as CustomEvent<NewLine>).detail)
    if (isKept) location.assign(product.dataset.cart ?? '')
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
