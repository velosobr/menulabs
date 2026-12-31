package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.PublicStore
import io.github.velosobr.menulabs.bff.storefront.page.components.Icon
import io.github.velosobr.menulabs.bff.storefront.page.components.amount
import io.github.velosobr.menulabs.bff.storefront.page.components.credit
import io.github.velosobr.menulabs.bff.storefront.page.components.emptyState
import io.github.velosobr.menulabs.bff.storefront.page.components.hide
import io.github.velosobr.menulabs.bff.storefront.page.components.icon
import io.github.velosobr.menulabs.bff.storefront.page.components.notice
import io.github.velosobr.menulabs.bff.storefront.page.components.stepperButtons
import io.github.velosobr.menulabs.bff.storefront.page.components.template
import kotlinx.html.BODY
import kotlinx.html.ButtonType
import kotlinx.html.FlowContent
import kotlinx.html.a
import kotlinx.html.b
import kotlinx.html.button
import kotlinx.html.div
import kotlinx.html.dl
import kotlinx.html.form
import kotlinx.html.h1
import kotlinx.html.h2
import kotlinx.html.header
import kotlinx.html.id
import kotlinx.html.img
import kotlinx.html.li
import kotlinx.html.main
import kotlinx.html.output
import kotlinx.html.p
import kotlinx.html.role
import kotlinx.html.span
import kotlinx.html.ul

private const val PHOTO_SIZES = "(min-width: 700px) 104px, 80px"

internal fun BODY.cartPage(store: PublicStore, menu: StoreMenu, data: String, context: PageContext) {
    val menuUrl = "/${store.slug}"
    header("topbar") {
        a(href = menuUrl, classes = "icon-button") {
            attributes["aria-label"] = context.texts.checkout.back
            icon(Icon.ARROW_LEFT, context)
        }
        h1 { +context.texts.cart.title }
    }
    main("cart") {
        div {
            id = "cart-data"
            hide()
            attributes["data-menu"] = data
        }
        div("empty") {
            id = "empty-cart"
            hide()
            emptyState(Icon.SHOPPING_BAG, context.texts.cart.empty, context)
            a(href = menuUrl, classes = "button") { +context.texts.product.seeMenu }
        }
        cartForm(store, menu, menuUrl, context)
    }
    template("line-template") { line(context) }
    template("sum-template") { sum(menu.fulfillment, context) }
    template("minimum-template") { notice("info", context.texts.cart.belowMinimum, context) }
    credit(context)
}

private fun FlowContent.cartForm(store: PublicStore, menu: StoreMenu, menuUrl: String, context: PageContext) {
    val texts = context.texts.cart
    form(classes = "columns") {
        id = "cart"
        hide()
        attributes["data-store"] = store.slug
        attributes["data-currency"] = store.currency
        div {
            id = "cart-items"
            div("notices") {
                id = "notices"
                role = "status"
            }
            ul("lines") { id = "lines" }
            a(href = menuUrl, classes = "text-button more") {
                icon(Icon.PLUS, context)
                +texts.addMore
            }
        }
        div("aside") {
            id = "cart-total"
            div { id = "sum" }
            div("send") {
                id = "send"
                button(type = ButtonType.submit, classes = "button") {
                    disabled = true
                    span { +if (menu.availability == StoreAvailability.Open) texts.goOn else texts.goOnWhenOpen }
                    +" "
                    b("price") {}
                }
            }
            output("spoken") {
                +"${context.texts.checkout.total} "
                span("price") {}
            }
        }
    }
}

private fun FlowContent.line(context: PageContext) {
    val texts = context.texts.cart
    ul {
        li("line") {
            id = "line-{id}"
            span("photo") {
                icon(Icon.UTENSILS, context, "no-photo")
                icon(Icon.IMAGE_OFF, context, "missing")
                img(alt = "") {
                    attributes["loading"] = "lazy"
                    attributes["sizes"] = PHOTO_SIZES
                }
            }
            div {
                id = "about-{id}"
                h2 { +"{name}" }
                p("choice") {
                    span("chosen") { +"{choices}" }
                    span("separator") { +". " }
                    span("note") { +texts.note }
                }
                div("line-foot") {
                    id = "foot-{id}"
                    b("price") { +"{price}" }
                    stepperButtons("{quantity}", "{name}", context)
                }
            }
        }
    }
}

private fun FlowContent.sum(fulfillment: Fulfillment, context: PageContext) {
    val texts = context.texts
    dl("sum") {
        amount(texts.checkout.subtotal, "{subtotal}")
        if (fulfillment.delivery == null) amount(texts.checkout.pickup, texts.checkout.free) else amount(texts.cart.delivery, "{fee}")
        amount(texts.checkout.total, "{total}", "total")
    }
}
