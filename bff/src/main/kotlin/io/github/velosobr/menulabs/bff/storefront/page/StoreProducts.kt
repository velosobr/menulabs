package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.shared.Product

data class ProductDetails(val product: Product, val description: String?)

fun interface StoreProducts {

    fun findProduct(store: Store, productId: String): ProductDetails?
}
