package io.github.velosobr.menulabs.common.menu

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.shared.OrderSettings
import io.github.velosobr.menulabs.shared.Product

fun interface StoreMenus {
    fun findMenu(storeId: StoreId): StoreMenu
}

data class StoreMenu(val currency: String, val settings: OrderSettings, val products: List<Product>)
