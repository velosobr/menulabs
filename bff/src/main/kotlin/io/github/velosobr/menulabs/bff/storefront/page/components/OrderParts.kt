package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.MenuProduct
import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import io.github.velosobr.menulabs.bff.storefront.page.format
import io.github.velosobr.menulabs.bff.storefront.page.orderPrice
import kotlinx.html.DL
import kotlinx.html.FlowContent
import kotlinx.html.SPAN
import kotlinx.html.b
import kotlinx.html.dd
import kotlinx.html.div
import kotlinx.html.dl
import kotlinx.html.dt
import kotlinx.html.h2
import kotlinx.html.li
import kotlinx.html.p
import kotlinx.html.section
import kotlinx.html.span
import kotlinx.html.ul

internal fun FlowContent.box(title: String, content: FlowContent.() -> Unit) {
    section("box") {
        h2 { +title }
        content()
    }
}

internal fun FlowContent.iconLine(icon: Icon, context: PageContext, content: SPAN.() -> Unit) {
    p("icon-line") {
        icon(icon, context)
        span { content() }
    }
}

internal fun FlowContent.orderSummary(product: MenuProduct, currency: String, context: PageContext) {
    val texts = context.texts.checkout
    val price = product.orderPrice.format(currency, context.texts.locale)
    ul("order-items") {
        li {
            span { +"1 ${product.name}" }
            +" "
            b { +price }
        }
    }
    dl("sum") {
        amount(texts.subtotal, price)
        amount(texts.pickup, texts.free)
        amount(texts.total, price, "total")
    }
}

internal fun DL.amount(name: String, value: String, classes: String? = null) {
    div(classes) {
        this@amount.dt { +name }
        this@amount.dd { +value }
    }
}
