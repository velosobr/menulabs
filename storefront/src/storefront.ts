import { followCategories } from './categories'
import { removeFailedImages } from './images'
import { sendOrders } from './order'
import { assembleProduct, type Assembly } from './product'
import { followChanges } from './refresh'

function improve(part: ParentNode): void {
  const categories = part.querySelector<HTMLElement>('.categories')
  if (categories) followCategories(categories)
  removeFailedImages(part.querySelectorAll('img'))
}

const product = document.querySelector<HTMLFormElement>('#product')
let assembly: Assembly | undefined
if (document.querySelector('#store-notice')) followChanges(improve, () => assembly?.keep() ?? (() => {}))
if (product) assembly = assembleProduct(product)

const order = document.querySelector<HTMLFormElement>('#order')
if (order) sendOrders(order)

improve(document)

performance.mark('storefront-ready')
