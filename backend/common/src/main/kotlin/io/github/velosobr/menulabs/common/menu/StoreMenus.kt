package io.github.velosobr.menulabs.common.menu

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.shared.Product

fun interface StoreMenus {

    /** The current products, without the ones that the store does not have. */
    fun findProducts(storeId: StoreId, productIds: Set<String>): List<Product>
}
