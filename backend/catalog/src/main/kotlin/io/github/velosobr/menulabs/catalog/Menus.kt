package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.common.menu.StoreMenus
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import io.github.velosobr.menulabs.shared.Product
import org.springframework.stereotype.Service

@Service
class Menus(private val storeTransactions: StoreTransactions, private val menuRepository: MenuRepository) : StoreMenus {

    fun findMenu(storeId: StoreId): List<MenuCategory> = storeTransactions.inStore(storeId) { menuRepository.findMenu(storeId) }

    override fun findProducts(storeId: StoreId, productIds: Set<String>): List<Product> =
        storeTransactions.inStore(storeId) { menuRepository.findProducts(storeId, productIds).map { it.product } }
}
