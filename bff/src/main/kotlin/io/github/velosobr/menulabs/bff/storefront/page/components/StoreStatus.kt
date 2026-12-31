package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.store.PublicStore
import io.github.velosobr.menulabs.bff.storefront.page.Delivery
import io.github.velosobr.menulabs.bff.storefront.page.ErrorTexts
import io.github.velosobr.menulabs.bff.storefront.page.Fulfillment
import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import io.github.velosobr.menulabs.bff.storefront.page.StoreAvailability
import io.github.velosobr.menulabs.bff.storefront.page.StoreMenu
import io.github.velosobr.menulabs.bff.storefront.page.closingAfter
import io.github.velosobr.menulabs.bff.storefront.page.format
import io.github.velosobr.menulabs.shared.Money
import kotlinx.html.FlowContent
import kotlinx.html.UL
import kotlinx.html.div
import kotlinx.html.id
import kotlinx.html.li
import kotlinx.html.role
import kotlinx.html.ul
import java.time.ZonedDateTime

internal fun FlowContent.storeStatus(store: PublicStore, menu: StoreMenu, now: ZonedDateTime, context: PageContext) {
    val texts = context.texts.store
    ul("facts") {
        id = "facts"
        when (menu.availability) {
            StoreAvailability.Open -> {
                val closing = menu.hours.closingAfter(now)
                fact(Icon.CLOCK, closing?.let { texts.openUntil(it.toLocalTime()) } ?: texts.open, context, "open")
            }
            is StoreAvailability.Closed -> fact(Icon.CLOCK, texts.closed, context, "shut")
            StoreAvailability.Paused -> fact(Icon.CLOCK, texts.paused, context, "shut")
        }
        fulfillmentFacts(menu.fulfillment, store.currency, context)
    }
    storeNotice(menu, now, context)
}

internal fun FlowContent.storeNotice(menu: StoreMenu, now: ZonedDateTime, context: PageContext) {
    val texts = context.texts.store
    div("store-notice") {
        id = "store-notice"
        role = "status"
        if (menu.sections.all { it.products.isEmpty() }) return@div
        when (val availability = menu.availability) {
            StoreAvailability.Open -> Unit
            is StoreAvailability.Closed -> {
                val opening = availability.nextOpening?.atZone(now.zone)?.toLocalDateTime()
                val title = opening?.let { texts.opensAt(it, now.toLocalDate()) } ?: texts.closedWithoutOpening
                notice("info", ErrorTexts(title, texts.orderWhenOpen), context)
            }
            StoreAvailability.Paused -> notice("warning", texts.pausedNotice, context)
        }
    }
}

private fun UL.fulfillmentFacts(fulfillment: Fulfillment, currency: String, context: PageContext) {
    val texts = context.texts.store
    fun Money.text() = format(currency, context.texts.locale)
    val fees = when (val delivery = fulfillment.delivery) {
        null -> return fact(Icon.SHOPPING_BAG, texts.onlyPickup, context)
        is Delivery.Fixed -> listOf(delivery.fee)
        is Delivery.ByNeighborhood -> delivery.areas.map { it.fee }
    }
    val lowest = fees.min()
    val feeText = when {
        fees.max() > lowest -> texts.deliveryFrom(lowest.text())
        lowest == Money.ZERO -> texts.freeDelivery
        else -> texts.delivery(lowest.text())
    }
    fact(Icon.BIKE, feeText, context)
    if (fulfillment.minimumOrder > Money.ZERO) {
        fact(Icon.SHOPPING_BAG, texts.minimumOrder(fulfillment.minimumOrder.text()), context)
    }
}

private fun UL.fact(icon: Icon, text: String, context: PageContext, classes: String? = null) {
    li(classes) {
        icon(icon, context)
        +text
    }
}
