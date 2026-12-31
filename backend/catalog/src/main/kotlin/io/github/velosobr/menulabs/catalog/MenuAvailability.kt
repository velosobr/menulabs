package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.springframework.stereotype.Service

@Service
class MenuAvailability(private val storeTransactions: StoreTransactions, private val menuRepository: MenuRepository) {

    fun changeAvailability(storeId: StoreId, targets: List<AvailabilityTarget>, available: Boolean) = storeTransactions.inStore(storeId) {
        menuRepository.lockMenu(storeId)
        val products = menuRepository.findProducts(storeId, targets.map { it.productId }.toSet()).associateBy { it.product.id }
        targets.groupBy { it.productId }.forEach { (productId, productTargets) ->
            val current = products[productId] ?: throw notFound()
            val changed = productTargets.fold(current.product) { product, target ->
                product.withAvailability(target, available) ?: throw notFound()
            }
            menuRepository.updateProduct(storeId, current.copy(product = changed))
        }
    }
}
