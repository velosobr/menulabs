import { followCategories } from './categories'
import { removeFailedImages } from './images'

const categories = document.querySelector<HTMLElement>('.categories')
if (categories) followCategories(categories)

removeFailedImages(document.images)

performance.mark('storefront-ready')
