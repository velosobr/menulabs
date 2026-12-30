import { followCategories } from './categories'
import { removeFailedImages } from './images'
import { sendOrders } from './order'

const categories = document.querySelector<HTMLElement>('.categories')
if (categories) followCategories(categories)

const order = document.querySelector<HTMLFormElement>('#order')
if (order) sendOrders(order)

removeFailedImages(document.images)

performance.mark('storefront-ready')
