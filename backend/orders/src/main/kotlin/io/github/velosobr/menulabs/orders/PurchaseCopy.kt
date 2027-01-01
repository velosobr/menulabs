package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.shared.DeliveryPricing
import io.github.velosobr.menulabs.shared.Fulfillment
import io.github.velosobr.menulabs.shared.OrderDraft
import io.github.velosobr.menulabs.shared.OrderDraftItem
import io.github.velosobr.menulabs.shared.OrderItemPrice
import io.github.velosobr.menulabs.shared.OrderPrice
import io.github.velosobr.menulabs.shared.OrderSettings
import io.github.velosobr.menulabs.shared.Product

/** The names and prices of an accepted order, which the store may change or delete later. */
internal fun NewOrder.copyItems(price: OrderPrice, products: Map<String, Product>): List<OrderItem> =
    draft.items.zip(price.items).mapIndexed { position, (item, itemPrice) ->
        val product = products.getValue(item.productId)
        OrderItem(
            productId = item.productId,
            productName = product.name,
            variantName = product.variants.find { it.id == item.selection.variantId }?.name,
            quantity = item.quantity,
            unitPrice = itemPrice.unitPrice,
            total = itemPrice.total,
            note = notes[position],
            groups = item.copyGroups(product, itemPrice),
        )
    }

private fun OrderDraftItem.copyGroups(product: Product, price: OrderItemPrice): List<OrderItemGroup> {
    val limits = product.variants.find { it.id == selection.variantId }?.groupOverrides.orEmpty()
    return product.groups.mapNotNull { group ->
        val chosen = selection.options.filter { it.groupId == group.id }
        if (chosen.isEmpty()) return@mapNotNull null
        OrderItemGroup(
            name = group.name,
            includedQuantity = minOf(chosen.sumOf { it.quantity }, limits[group.id]?.includedQuantity ?: group.includedQuantity),
            charge = price.groupCharges.getValue(group.id),
            options = group.options.mapNotNull { option ->
                val units = chosen.filter { it.optionId == option.id }.sumOf { it.quantity }
                OrderItemOption(option.name, units, option.price).takeIf { units > 0 }
            },
        )
    }
}

internal fun NewOrder.copyAddress(settings: OrderSettings): DeliveryAddress? {
    if (draft.fulfillment == Fulfillment.PICKUP) return null
    val areaName = settings.findArea(draft)?.name
    return address?.let { if (areaName == null) it else it.copy(neighborhood = areaName) }
}

private fun OrderSettings.findArea(draft: OrderDraft) =
    (delivery as? DeliveryPricing.ByNeighborhood)?.areas?.find { it.id == draft.neighborhoodId }
