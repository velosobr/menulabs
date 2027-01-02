package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.bff.storefront.page.components.Icon
import io.github.velosobr.menulabs.bff.storefront.page.components.amount
import io.github.velosobr.menulabs.bff.storefront.page.components.box
import io.github.velosobr.menulabs.bff.storefront.page.components.credit
import io.github.velosobr.menulabs.bff.storefront.page.components.emptyCart
import io.github.velosobr.menulabs.bff.storefront.page.components.hide
import io.github.velosobr.menulabs.bff.storefront.page.components.icon
import io.github.velosobr.menulabs.bff.storefront.page.components.iconLine
import io.github.velosobr.menulabs.bff.storefront.page.components.menuData
import io.github.velosobr.menulabs.bff.storefront.page.components.notice
import io.github.velosobr.menulabs.bff.storefront.page.components.storeLogo
import io.github.velosobr.menulabs.bff.storefront.page.components.template
import io.github.velosobr.menulabs.bff.storefront.page.components.textField
import io.github.velosobr.menulabs.bff.storefront.page.components.withoutScripts
import kotlinx.html.BODY
import kotlinx.html.ButtonType
import kotlinx.html.FlowContent
import kotlinx.html.FormMethod
import kotlinx.html.InputType
import kotlinx.html.a
import kotlinx.html.b
import kotlinx.html.br
import kotlinx.html.button
import kotlinx.html.div
import kotlinx.html.dl
import kotlinx.html.form
import kotlinx.html.h1
import kotlinx.html.h2
import kotlinx.html.header
import kotlinx.html.id
import kotlinx.html.li
import kotlinx.html.main
import kotlinx.html.p
import kotlinx.html.section
import kotlinx.html.span
import kotlinx.html.ul
import java.time.ZonedDateTime

private const val MAX_NAME_LENGTH = 80

internal fun BODY.checkoutPage(store: Store, menu: StoreMenu, data: String, now: ZonedDateTime, context: PageContext) {
    val menuUrl = "/${store.profile.slug}"
    div {
        id = "checkout"
        header("topbar") {
            a(href = "$menuUrl/cart", classes = "icon-button") {
                attributes["aria-label"] = context.texts.checkout.back
                icon(Icon.ARROW_LEFT, context)
            }
            h1 { +context.texts.checkout.title }
        }
        main("cart") {
            menuData(data)
            emptyCart(menuUrl, context)
            withoutScripts(menuUrl, context.texts.checkout.scriptsNeeded, context)
            orderForm(store, menu, now, context)
        }
    }
    div {
        id = "confirmation"
        hide()
        header("topbar brand-bar") {
            storeLogo(store.profile, sizes = "40px")
            span("title") { +store.profile.name }
        }
        main("columns") { confirmation(store, context) }
    }
    summaryTemplates(context)
    credit(context)
}

private fun FlowContent.orderForm(store: Store, menu: StoreMenu, now: ZonedDateTime, context: PageContext) {
    val texts = context.texts.checkout
    form(action = "/api/storefront/stores/${store.profile.slug}/orders", method = FormMethod.post, classes = "columns") {
        id = "order"
        hide()
        novalidate = true
        attributes["data-store"] = store.profile.slug
        attributes["data-currency"] = store.profile.currency
        attributes["data-cart"] = "/${store.profile.slug}/cart"
        div {
            id = "order-fields"
            notice("error", texts.offline, context, failure = "offline", canTryAgain = true)
            notice("error", texts.unconfirmed, context, failure = "unconfirmed", canTryAgain = true)
            notice("error", texts.refused, context, failure = "refused")
            box(texts.pickUpAt) {
                iconLine(Icon.MAP_PIN, context) {
                    +store.shortAddress
                    br
                    +listOfNotNull(store.profile.name, menu.closingTextOf(now, context)).joinToString(", ")
                }
            }
            box(texts.customer) {
                textField("name", texts.name, texts.nameMissing, context) {
                    attributes["autocomplete"] = "name"
                    maxLength = MAX_NAME_LENGTH.toString()
                }
                textField("phone", texts.phone, texts.phoneInvalid, context, hint = texts.phoneHint, type = InputType.tel) {
                    attributes["autocomplete"] = "tel"
                }
            }
            box(texts.payment) { iconLine(Icon.WALLET, context) { +texts.cardOnPickup } }
        }
        div("aside") {
            id = "order-total"
            box(texts.summary) { orderSummary("order") }
            div("send") {
                button(type = ButtonType.submit, classes = "button") {
                    disabled = true
                    span { +texts.send }
                    +" "
                    b("price") {}
                }
            }
        }
    }
}

private fun FlowContent.confirmation(store: Store, context: PageContext) {
    val texts = context.texts.checkout
    div {
        section("hero-status") {
            span("badge") { icon(Icon.RECEIPT_TEXT, context) }
            h1 {
                attributes["tabindex"] = "-1"
                +texts.received
            }
            // TODO(site-tracking): say that the page updates by itself, and open the page of the order.
            p { +texts.receivedExplanation }
        }
    }
    div("aside") {
        section("box") {
            h2 {
                +"${texts.order} "
                span { id = "order-number" }
            }
            orderSummary("sent")
            iconLine(Icon.MAP_PIN, context) { +"${texts.pickUpAt} ${store.shortAddress}" }
            iconLine(Icon.WALLET, context) { +texts.cardOnPickup }
        }
    }
}

private fun FlowContent.orderSummary(prefix: String) {
    ul("order-items") { id = "$prefix-items" }
    div { id = "$prefix-sum" }
}

private fun FlowContent.summaryTemplates(context: PageContext) {
    val texts = context.texts.checkout
    template("item-template") {
        ul {
            li {
                span { +"{quantity} {name}" }
                +" "
                b { +"{price}" }
            }
        }
    }
    template("pickup-sum-template") {
        dl("sum") {
            amount(texts.subtotal, "{subtotal}")
            amount(texts.pickup, texts.free)
            amount(texts.total, "{total}", "total")
        }
    }
}

private fun StoreMenu.closingTextOf(now: ZonedDateTime, context: PageContext): String? =
    hours.closingAfter(now)
        ?.takeIf { availability == StoreAvailability.Open }
        ?.let { context.texts.store.openUntil(it.toLocalTime()).replaceFirstChar(Char::lowercase) }

private val Store.shortAddress: String get() = "${address.street}, ${address.number}, ${address.neighborhood}"
