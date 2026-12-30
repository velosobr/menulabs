import { followCategories } from './categories'
import { removeFailedImages } from './images'
import { sendOrders } from './order'
import { followChoices } from './product'

const categories = document.querySelector<HTMLElement>('.categories')
if (categories) followCategories(categories)

const order = document.querySelector<HTMLFormElement>('#order')
if (order) sendOrders(order)

const product = document.querySelector<HTMLFormElement>('#product')
if (product) followChoices(product)

removeFailedImages(document.images)

performance.mark('storefront-ready')
