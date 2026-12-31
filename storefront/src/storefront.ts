import { followCategories } from './categories'
import { removeFailedImages } from './images'
import { sendOrders } from './order'
import { assembleProduct } from './product'
import { followChanges } from './refresh'

function improve(part: ParentNode): void {
  const categories = part.querySelector<HTMLElement>('.categories')
  if (categories) followCategories(categories)
  removeFailedImages(part.querySelectorAll('img'))
}

if (document.querySelector('#store-notice')) followChanges(improve)

const order = document.querySelector<HTMLFormElement>('#order')
if (order) sendOrders(order)

const product = document.querySelector<HTMLFormElement>('#product')
if (product) assembleProduct(product)

improve(document)

performance.mark('storefront-ready')
