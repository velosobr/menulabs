package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.Image
import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.Product

data class StoreMenu(
    val availability: StoreAvailability,
    val hours: List<OpeningHours>,
    val fulfillment: Fulfillment,
    val sections: List<MenuSection>,
    val paymentMethods: List<PaymentMethod> = emptyList(),
) {
    fun findProduct(id: String): MenuProduct? = sections.firstNotNullOfOrNull { section -> section.products.find { it.id == id } }
}

data class MenuSection(val id: String, val name: String, val products: List<MenuProduct>) {

    val productsInOrder: List<MenuProduct> get() = products.sortedByDescending { it.isHighlighted }
}

data class MenuProduct(
    val product: Product,
    val description: String?,
    val photo: Image? = null,
    val isFeatured: Boolean = false,
    val allergens: String? = null,
) {
    private val currentPrice = product.startingPrice()

    val id: String get() = product.id
    val name: String get() = product.name
    val isSoldOut: Boolean get() = currentPrice == null
    val isHighlighted: Boolean get() = isFeatured && !isSoldOut
    val startingPrice: StartingPrice? = currentPrice ?: product.withEverythingAvailable().startingPrice()

    constructor(id: String, name: String, description: String?, price: Money, photo: Image? = null) :
        this(Product(id, name, available = true, price, groups = emptyList()), description, photo)
}

fun interface StoreMenus {

    fun menuOf(store: Store): StoreMenu
}
