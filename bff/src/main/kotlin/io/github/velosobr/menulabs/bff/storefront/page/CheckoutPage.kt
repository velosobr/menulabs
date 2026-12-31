package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.bff.storefront.page.components.Icon
import io.github.velosobr.menulabs.bff.storefront.page.components.box
import io.github.velosobr.menulabs.bff.storefront.page.components.credit
import io.github.velosobr.menulabs.bff.storefront.page.components.hide
import io.github.velosobr.menulabs.bff.storefront.page.components.icon
import io.github.velosobr.menulabs.bff.storefront.page.components.iconLine
import io.github.velosobr.menulabs.bff.storefront.page.components.notice
import io.github.velosobr.menulabs.bff.storefront.page.components.orderSummary
import io.github.velosobr.menulabs.bff.storefront.page.components.storeLogo
import io.github.velosobr.menulabs.bff.storefront.page.components.textField
import io.github.velosobr.menulabs.shared.Money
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
import kotlinx.html.form
import kotlinx.html.h1
import kotlinx.html.h2
import kotlinx.html.header
import kotlinx.html.id
import kotlinx.html.main
import kotlinx.html.noScript
import kotlinx.html.p
import kotlinx.html.section
import kotlinx.html.span

private const val MAX_NAME_LENGTH = 80

internal val MenuProduct.orderPrice: Money get() = checkNotNull(startingPrice).value

internal fun BODY.checkoutPage(store: Store, product: MenuProduct, context: PageContext) {
    div {
        id = "checkout"
        header("topbar") {
            a(href = "/${store.profile.slug}", classes = "icon-button") {
                attributes["aria-label"] = context.texts.checkout.back
                icon(Icon.ARROW_LEFT, context)
            }
            h1 { +context.texts.checkout.title }
        }
        main { orderForm(store, product, context) }
    }
    div {
        id = "confirmation"
        hide()
        header("topbar brand-bar") {
            storeLogo(store.profile, sizes = "40px")
            span("title") { +store.profile.name }
        }
        main("columns") { confirmation(store, product, context) }
    }
    credit(context)
}

private fun FlowContent.orderForm(store: Store, product: MenuProduct, context: PageContext) {
    val texts = context.texts.checkout
    form(action = "/api/storefront/stores/${store.profile.slug}/orders", method = FormMethod.post, classes = "columns") {
        id = "order"
        novalidate = true
        attributes["data-product-id"] = product.id
        attributes["data-total"] = product.orderPrice.minorUnits.toString()
        div {
            noScript { notice("warning", texts.scriptsNeeded, context) }
            notice("error", texts.offline, context, failure = "offline", canTryAgain = true)
            notice("error", texts.unconfirmed, context, failure = "unconfirmed", canTryAgain = true)
            notice("error", texts.refused, context, failure = "refused")
            box(texts.pickUpAt) {
                iconLine(Icon.MAP_PIN, context) {
                    +store.shortAddress
                    br
                    +store.profile.name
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
            box(texts.summary) { orderSummary(product, store.profile.currency, context) }
            div("send") {
                button(type = ButtonType.submit, classes = "button") {
                    disabled = true
                    span { +texts.send }
                    +" "
                    b { +product.orderPrice.format(store.profile.currency, context.texts.locale) }
                }
            }
        }
    }
}

private fun FlowContent.confirmation(store: Store, product: MenuProduct, context: PageContext) {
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
            orderSummary(product, store.profile.currency, context)
            iconLine(Icon.MAP_PIN, context) { +"${texts.pickUpAt} ${store.shortAddress}" }
            iconLine(Icon.WALLET, context) { +texts.cardOnPickup }
        }
    }
}

private val Store.shortAddress: String get() = "${address.street}, ${address.number}, ${address.neighborhood}"
