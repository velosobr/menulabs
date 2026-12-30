package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.storefront.page.components.categoryNav
import io.github.velosobr.menulabs.bff.storefront.page.components.credit
import io.github.velosobr.menulabs.bff.storefront.page.components.productCard
import io.github.velosobr.menulabs.bff.storefront.page.components.skipLink
import io.github.velosobr.menulabs.bff.storefront.page.components.storeHeader
import io.github.velosobr.menulabs.bff.store.PublicStore
import kotlinx.html.BODY
import kotlinx.html.div
import kotlinx.html.h2
import kotlinx.html.id
import kotlinx.html.main
import kotlinx.html.section

private const val MENU_ID = "menu"

internal fun BODY.storePage(store: PublicStore, menu: List<MenuSection>, context: PageContext) {
    val hasPhotos = menu.any { section -> section.products.any { it.photo != null } }
    skipLink(MENU_ID, context)
    storeHeader(store)
    categoryNav(menu, context)
    main("menu") {
        id = MENU_ID
        menu.forEach { menuSection ->
            section {
                id = menuSection.anchor
                h2 { +menuSection.name }
                div("products") {
                    menuSection.products.forEach { productCard(it, store.currency, hasPhotos, context) }
                }
            }
        }
    }
    credit(context)
}

internal val MenuSection.anchor: String get() = "category-$id"
