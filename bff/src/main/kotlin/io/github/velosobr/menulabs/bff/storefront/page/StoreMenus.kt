package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.Image
import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.shared.Money

data class MenuSection(val id: String, val name: String, val products: List<MenuProduct>)

data class MenuProduct(val id: String, val name: String, val description: String?, val price: Money, val photo: Image? = null)

fun interface StoreMenus {

    fun menuOf(store: Store): List<MenuSection>
}
