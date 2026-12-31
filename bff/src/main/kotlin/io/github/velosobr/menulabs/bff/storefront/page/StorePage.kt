package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.storefront.page.components.categoryNav
import io.github.velosobr.menulabs.bff.storefront.page.components.credit
import io.github.velosobr.menulabs.bff.storefront.page.components.emptyMenu
import io.github.velosobr.menulabs.bff.storefront.page.components.hide
import io.github.velosobr.menulabs.bff.storefront.page.components.productCard
import io.github.velosobr.menulabs.bff.storefront.page.components.skipLink
import io.github.velosobr.menulabs.bff.storefront.page.components.storeHeader
import io.github.velosobr.menulabs.bff.storefront.page.components.storeStatus
import io.github.velosobr.menulabs.bff.store.PublicStore
import kotlinx.html.BODY
import kotlinx.html.FlowContent
import kotlinx.html.a
import kotlinx.html.b
import kotlinx.html.div
import kotlinx.html.h2
import kotlinx.html.id
import kotlinx.html.main
import kotlinx.html.role
import kotlinx.html.section
import kotlinx.html.span
import java.time.ZonedDateTime

private const val MENU_ID = "menu"

internal fun BODY.storePage(store: PublicStore, menu: StoreMenu, now: ZonedDateTime, context: PageContext) {
    val sections = menu.sections.filter { it.products.isNotEmpty() }
    val hasPhotos = sections.any { section -> section.products.any { it.photo != null } }
    skipLink(MENU_ID, context)
    storeHeader(store) { storeStatus(store, menu, now, context) }
    categoryNav(sections, context)
    main("menu") {
        id = MENU_ID
        if (sections.isEmpty()) emptyMenu(context)
        sections.forEach { menuSection ->
            section {
                id = menuSection.anchor
                h2 { +menuSection.name }
                div("products") {
                    menuSection.productsInOrder.forEach { productCard(it, store, hasPhotos, context) }
                }
            }
        }
    }
    credit(context)
    cartBar(store, context)
}

private fun FlowContent.cartBar(store: PublicStore, context: PageContext) {
    div("cart-bar") {
        id = "cart-bar"
        role = "region"
        attributes["aria-label"] = context.texts.cart.title
        hide()
        attributes["data-store"] = store.slug
        attributes["data-currency"] = store.currency
        a(href = "/${store.slug}/cart", classes = "button") {
            span("count") {}
            +" "
            span { +context.texts.cart.open }
            +" "
            b("amount") {}
        }
    }
}

internal val MenuSection.anchor: String get() = "category-$id"
