package io.github.velosobr.menulabs.shared

import io.github.velosobr.menulabs.shared.DomainErrorCode.BELOW_MINIMUM_ORDER
import io.github.velosobr.menulabs.shared.DomainErrorCode.CHANGE_BELOW_TOTAL
import io.github.velosobr.menulabs.shared.DomainErrorCode.CHANGE_NOT_APPLICABLE
import io.github.velosobr.menulabs.shared.DomainErrorCode.EMPTY_ORDER
import io.github.velosobr.menulabs.shared.DomainErrorCode.FULFILLMENT_NOT_AVAILABLE
import io.github.velosobr.menulabs.shared.DomainErrorCode.INVALID_QUANTITY
import io.github.velosobr.menulabs.shared.DomainErrorCode.INVALID_SUBTOTAL
import io.github.velosobr.menulabs.shared.DomainErrorCode.NEIGHBORHOOD_NOT_SERVED
import io.github.velosobr.menulabs.shared.DomainErrorCode.PAYMENT_METHOD_NOT_AVAILABLE
import io.github.velosobr.menulabs.shared.DomainErrorCode.TOO_MANY_ITEMS
import io.github.velosobr.menulabs.shared.DomainErrorCode.TOTAL_CHANGED

public fun priceOrder(
    draft: OrderDraft,
    settings: OrderSettings,
    products: Map<String, Product>,
): Validated<OrderPrice> {
    val pricedItems = priceItems(draft.items, products)
    val pricedDelivery = priceDelivery(draft, settings)
    val items = pricedItems.valueOrNull()
    val fee = pricedDelivery.valueOrNull()
    val subtotal = items?.map { it.total }?.sum()
    val total = if (subtotal != null && fee != null) subtotal + fee else null

    val errors = buildList {
        addAll(pricedItems.errorsOrEmpty())
        addAll(pricedDelivery.errorsOrEmpty())
        addAll(paymentErrors(draft.payment, settings, total))
        if (subtotal != null) addAll(subtotalErrors(subtotal, draft.fulfillment, settings))
        if (total != null && draft.expectedTotal != null && draft.expectedTotal != total) {
            add(DomainError(TOTAL_CHANGED, "expectedTotal", amounts("expected" to draft.expectedTotal, "actual" to total)))
        }
    }
    if (items == null || subtotal == null || fee == null || total == null || errors.isNotEmpty()) {
        return Validated.Invalid(errors)
    }
    return Validated.Valid(OrderPrice(items, subtotal, fee, total, draft.payment.changeFor?.minus(total)))
}

private fun priceItems(items: List<OrderDraftItem>, products: Map<String, Product>): Validated<List<OrderItemPrice>> {
    val priced = items.map { priceProduct(products[it.productId], it.selection) }
    val errors = buildList {
        if (items.isEmpty()) add(DomainError(EMPTY_ORDER, "items"))
        if (items.size > OrderLimits.MAX_ITEMS) {
            add(DomainError(TOO_MANY_ITEMS, "items", counts("max" to OrderLimits.MAX_ITEMS, "actual" to items.size)))
        }
        items.zip(priced).forEachIndexed { index, (item, price) ->
            if (item.quantity !in 1..OrderLimits.MAX_QUANTITY) {
                val params = counts("min" to 1, "max" to OrderLimits.MAX_QUANTITY, "actual" to item.quantity)
                add(DomainError(INVALID_QUANTITY, "items[$index].quantity", params))
            }
            addAll(price.errorsOrEmpty().map { it.copy(path = "items[$index].${it.path}") })
        }
    }
    if (errors.isNotEmpty()) return Validated.Invalid(errors)
    return Validated.Valid(
        items.zip(priced.mapNotNull { it.valueOrNull() }) { item, price ->
            OrderItemPrice(price.unitPrice, price.groupCharges, price.unitPrice * item.quantity)
        },
    )
}

private fun priceDelivery(draft: OrderDraft, settings: OrderSettings): Validated<Money> {
    val notAvailable = Validated.Invalid(listOf(DomainError(FULFILLMENT_NOT_AVAILABLE, "fulfillment")))
    return when (draft.fulfillment) {
        Fulfillment.PICKUP -> if (settings.pickupEnabled) Validated.Valid(Money.ZERO) else notAvailable
        Fulfillment.DELIVERY -> when (val delivery = settings.delivery) {
            null -> notAvailable
            is DeliveryPricing.Fixed -> Validated.Valid(delivery.fee)
            is DeliveryPricing.ByNeighborhood ->
                delivery.areas.find { it.id == draft.neighborhoodId }?.let { Validated.Valid(it.fee) }
                    ?: Validated.Invalid(listOf(DomainError(NEIGHBORHOOD_NOT_SERVED, "neighborhoodId")))
        }
    }
}

private fun paymentErrors(payment: PaymentChoice, settings: OrderSettings, total: Money?): List<DomainError> = buildList {
    if (payment.method !in settings.paymentMethods) add(DomainError(PAYMENT_METHOD_NOT_AVAILABLE, "payment.method"))
    if (payment.changeFor == null) return@buildList
    if (payment.method != PaymentMethod.CASH) {
        add(DomainError(CHANGE_NOT_APPLICABLE, "payment.changeFor"))
    } else if (total != null && payment.changeFor < total) {
        add(DomainError(CHANGE_BELOW_TOTAL, "payment.changeFor", amounts("total" to total, "actual" to payment.changeFor)))
    }
}

private fun subtotalErrors(subtotal: Money, fulfillment: Fulfillment, settings: OrderSettings): List<DomainError> = when {
    subtotal == Money.ZERO -> listOf(DomainError(INVALID_SUBTOTAL, "items"))
    fulfillment == Fulfillment.DELIVERY && subtotal < settings.minimumOrder ->
        listOf(DomainError(BELOW_MINIMUM_ORDER, "items", amounts("minimum" to settings.minimumOrder, "actual" to subtotal)))
    else -> emptyList()
}

private fun <T> Validated<T>.valueOrNull(): T? = (this as? Validated.Valid)?.value

private fun Validated<*>.errorsOrEmpty(): List<DomainError> = (this as? Validated.Invalid)?.errors.orEmpty()

private fun amounts(vararg values: Pair<String, Money>): Map<String, Long> =
    values.associate { (name, value) -> name to value.minorUnits }

private fun counts(vararg values: Pair<String, Int>): Map<String, Long> =
    values.associate { (name, value) -> name to value.toLong() }
