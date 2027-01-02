package io.github.velosobr.menulabs.bff.storefront.page

import com.fasterxml.jackson.annotation.JsonInclude
import io.github.velosobr.menulabs.bff.store.Image

/** What the browser needs to show a cart and to preview its total with `priceOrder`, in `rules-ts/`. */
internal class CartData(val products: List<CartProductData>, val settings: OrderSettingsData, val open: Boolean, val paused: Boolean)

/** `options` has the names by group and option, as in `<group> <option>`. */
internal class CartProductData(
    val product: ProductData,
    val name: String,
    val photo: PhotoData?,
    val variants: Map<String, String>,
    val options: Map<String, String>,
)

internal class PhotoData(val srcset: String)

internal class OrderSettingsData(val delivery: DeliveryData?, val pickupEnabled: Boolean, val minimumOrder: Long, val paymentMethods: List<PaymentMethod>)

@JsonInclude(JsonInclude.Include.NON_NULL)
internal class DeliveryData(val mode: String, val fee: Long? = null, val areas: List<DeliveryAreaData>? = null)

internal class DeliveryAreaData(val id: String, val fee: Long)

internal fun StoreMenu.toCartData() = CartData(
    products = sections.flatMap { section -> section.products.map { it.toCartData() } },
    settings = OrderSettingsData(fulfillment.delivery?.toData(), fulfillment.pickupEnabled, fulfillment.minimumOrder.minorUnits, paymentMethods),
    open = availability == StoreAvailability.Open,
    paused = availability == StoreAvailability.Paused,
)

private fun MenuProduct.toCartData() = CartProductData(
    product = product.toData(),
    name = name,
    photo = photo?.let { PhotoData(it.srcset) },
    variants = product.variants.associate { it.id to it.name },
    options = product.groups.flatMap { group -> group.options.map { "${group.id} ${it.id}" to it.name } }.toMap(),
)

internal val Image.srcset: String get() = sources.joinToString { "${it.url} ${it.width}w" }

private fun Delivery.toData() = when (this) {
    is Delivery.Fixed -> DeliveryData("FIXED", fee = fee.minorUnits)
    is Delivery.ByNeighborhood -> DeliveryData("BY_NEIGHBORHOOD", areas = areas.map { DeliveryAreaData(it.id, it.fee.minorUnits) })
}
