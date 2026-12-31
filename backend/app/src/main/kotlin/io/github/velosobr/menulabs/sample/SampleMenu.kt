package io.github.velosobr.menulabs.sample

import io.github.velosobr.menulabs.catalog.AvailabilityTarget
import io.github.velosobr.menulabs.catalog.MenuAvailability
import io.github.velosobr.menulabs.catalog.MenuCategories
import io.github.velosobr.menulabs.catalog.MenuProducts
import io.github.velosobr.menulabs.catalog.Menus
import io.github.velosobr.menulabs.catalog.ProductChange
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import io.github.velosobr.menulabs.shared.Money
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component

/** The BFF shows the same products, from its TemporaryMenuConfig. */
@Component
@Profile("local")
class SampleMenu(
    private val storeTransactions: StoreTransactions,
    private val menus: Menus,
    private val menuCategories: MenuCategories,
    private val menuProducts: MenuProducts,
    private val menuAvailability: MenuAvailability,
) {

    fun createIfMissing(storeId: StoreId) = storeTransactions.inStore(storeId) {
        if (menus.findMenu(storeId).isEmpty()) createMenu(storeId)
    }

    private fun createMenu(storeId: StoreId) {
        menuCategories.createCategory(storeId, "Lanches", id = "lanches")
        createProduct(storeId, "lanches", "x-salada", "X-salada", "Carne, queijo, alface, tomate e molho da casa", price = 2200)
        menuCategories.createCategory(storeId, "Acompanhamentos", id = "acompanhamentos")
        createProduct(storeId, "acompanhamentos", "batata-frita", "Batata frita", "Porção individual, com sal e alecrim", price = 1200)
        menuCategories.createCategory(storeId, "Bebidas", id = "bebidas")
        createProduct(storeId, "bebidas", "suco-de-laranja", "Suco de laranja", "Copo de 300 ml", price = 800)
        menuCategories.createCategory(storeId, "Sobremesas", id = "sobremesas")
        createProduct(storeId, "sobremesas", "brownie", "Brownie", description = null, price = 1000)
        menuAvailability.changeAvailability(storeId, listOf(AvailabilityTarget.WholeProduct("brownie")), available = false)
    }

    private fun createProduct(storeId: StoreId, categoryId: String, id: String, name: String, description: String?, price: Long) {
        menuProducts.createProduct(storeId, categoryId, ProductChange(name, description, price = Money(price)), id)
    }
}
