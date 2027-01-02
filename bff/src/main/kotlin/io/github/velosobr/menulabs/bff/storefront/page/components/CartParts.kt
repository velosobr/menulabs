package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.ErrorTexts
import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import kotlinx.html.FlowContent
import kotlinx.html.a
import kotlinx.html.div
import kotlinx.html.id
import kotlinx.html.noScript

internal fun FlowContent.menuData(data: String) {
    div {
        id = "cart-data"
        hide()
        attributes["data-menu"] = data
    }
}

internal fun FlowContent.emptyCart(menuUrl: String, context: PageContext) {
    div("empty") {
        id = "empty-cart"
        hide()
        emptyState(Icon.SHOPPING_BAG, context.texts.cart.empty, context)
        a(href = menuUrl, classes = "button") { +context.texts.product.seeMenu }
    }
}

internal fun FlowContent.withoutScripts(menuUrl: String, texts: ErrorTexts, context: PageContext) {
    noScript {
        div("without-scripts") {
            notice("warning", texts, context)
            a(href = menuUrl, classes = "button") { +context.texts.product.seeMenu }
        }
    }
}

/** What happened to items that the cart keeps, and the order does not take. */
internal fun FlowContent.itemTemplates(context: PageContext) {
    val texts = context.texts.cart
    template("invalid-choice-template") { notice("warning", texts.invalidChoices, context) }
    template("one-sold-out-template") { notice("warning", texts.oneSoldOut, context) }
    template("many-sold-out-template") { notice("warning", texts.manySoldOut, context) }
}
