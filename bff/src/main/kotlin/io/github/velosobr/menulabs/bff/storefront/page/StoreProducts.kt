package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.shared.Product

data class ProductDetails(val product: Product, val description: String?, val drawing: CupDrawing? = null)

data class CupDrawing(val baseColor: String, val toppings: Map<String, ToppingDrawing>)

data class ToppingDrawing(val shape: ToppingShape, val color: String)

// TODO(site-assembly): the contract has no shape for a piece of fruit like BERRY, and has BALL, which is not drawn yet.
/** From the bottom of the pile to the top. */
enum class ToppingShape { SLICE, BERRY, GRAIN, SAUCE, POWDER }

fun interface StoreProducts {

    fun findProduct(store: Store, productId: String): ProductDetails?
}
