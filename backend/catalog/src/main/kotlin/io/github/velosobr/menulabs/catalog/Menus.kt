package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.springframework.stereotype.Service

@Service
class Menus(private val storeTransactions: StoreTransactions, private val menuRepository: MenuRepository) {

    fun findMenu(storeId: StoreId): List<MenuCategory> = storeTransactions.inStore(storeId) { menuRepository.findMenu(storeId) }
}
