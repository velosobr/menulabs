package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.MenuSection
import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import io.github.velosobr.menulabs.bff.storefront.page.anchor
import kotlinx.html.FlowContent
import kotlinx.html.a
import kotlinx.html.nav

internal fun FlowContent.categoryNav(menu: List<MenuSection>, context: PageContext) {
    if (menu.isEmpty()) return
    nav("categories") {
        attributes["aria-label"] = context.texts.categories
        menu.forEachIndexed { index, section ->
            a(href = "#${section.anchor}", classes = "chip") {
                if (index == 0) attributes["aria-current"] = "true"
                +section.name
            }
        }
    }
}
