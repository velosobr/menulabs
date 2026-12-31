package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.springframework.stereotype.Service

data class CategoryOrder(val categoryId: String, val productIds: List<String>)

@Service
class MenuOrder(private val storeTransactions: StoreTransactions, private val menuRepository: MenuRepository) {

    fun reorderMenu(storeId: StoreId, order: List<CategoryOrder>) = storeTransactions.inStore(storeId) {
        menuRepository.lockMenu(storeId)
        val categoryIds = order.map { it.categoryId }
        val places = order.flatMap { category -> category.productIds.map { ProductPlace(it, category.categoryId) } }
        val current = menuRepository.findMenu(storeId)
        val hasSameCategories = categoryIds.toSet() == current.map { it.id }.toSet()
        val hasSameProducts = places.map { it.productId }.toSet() == current.flatMap { it.products }.map { it.product.id }.toSet()
        if (!hasSameCategories || !hasSameProducts) throw editConflict()
        menuRepository.updateCategoryOrder(storeId, categoryIds)
        menuRepository.updateProductOrder(storeId, places)
    }
}
