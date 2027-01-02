package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.bff.storefront.page.components.DELIVERY
import io.github.velosobr.menulabs.bff.storefront.page.components.Icon
import io.github.velosobr.menulabs.bff.storefront.page.components.PICKUP
import io.github.velosobr.menulabs.bff.storefront.page.components.amount
import io.github.velosobr.menulabs.bff.storefront.page.components.box
import io.github.velosobr.menulabs.bff.storefront.page.components.credit
import io.github.velosobr.menulabs.bff.storefront.page.components.dialogTemplate
import io.github.velosobr.menulabs.bff.storefront.page.components.emptyCart
import io.github.velosobr.menulabs.bff.storefront.page.components.fulfillmentChoice
import io.github.velosobr.menulabs.bff.storefront.page.components.hide
import io.github.velosobr.menulabs.bff.storefront.page.components.icon
import io.github.velosobr.menulabs.bff.storefront.page.components.itemTemplates
import io.github.velosobr.menulabs.bff.storefront.page.components.iconLine
import io.github.velosobr.menulabs.bff.storefront.page.components.menuData
import io.github.velosobr.menulabs.bff.storefront.page.components.notice
import io.github.velosobr.menulabs.bff.storefront.page.components.paymentChoice
import io.github.velosobr.menulabs.bff.storefront.page.components.paymentLines
import io.github.velosobr.menulabs.bff.storefront.page.components.selectField
import io.github.velosobr.menulabs.bff.storefront.page.components.sentLine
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
import kotlinx.html.input
import kotlinx.html.label
import kotlinx.html.li
import kotlinx.html.main
import kotlinx.html.p
import kotlinx.html.role
import kotlinx.html.section
import kotlinx.html.span
import kotlinx.html.strong
import kotlinx.html.ul
import java.time.ZonedDateTime

private const val MAX_NAME_LENGTH = 80
private const val MAX_NEIGHBORHOOD_LENGTH = 80
private const val MAX_STREET_LENGTH = 120
private const val MAX_NUMBER_LENGTH = 20
private const val MAX_COMPLEMENT_LENGTH = 80
private const val MAX_REFERENCE_LENGTH = 200
private const val MAX_CHANGE_LENGTH = 16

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
    changeTemplates(menu, now, context)
    itemTemplates(context)
    template("lost-note-template") { notice("warning", context.texts.checkout.lostNote, context) { reviewLink(store, context) } }
    dialogTemplate("already-sent-dialog", context.texts.checkout.alreadySent)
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
        attributes["data-menu"] = "/${store.profile.slug}"
        div {
            id = "order-fields"
            notice("error", texts.offline, context, failure = "offline", canTryAgain = true)
            notice("error", texts.unconfirmed, context, failure = "unconfirmed", canTryAgain = true)
            notice("error", texts.refused, context, failure = "refused") { reviewLink(store, context) }
            div("notices") {
                id = "cart-notices"
                role = "status"
                attributes["tabindex"] = "-1"
            }
            div("notices") {
                id = "order-notices"
                role = "status"
                attributes["tabindex"] = "-1"
            }
            div {
                id = "field-errors"
                attributes["tabindex"] = "-1"
            }
            fulfillmentChoice(menu.fulfillment.delivery != null, menu.fulfillment.pickupEnabled, context)
            menu.fulfillment.delivery?.let { addressBox(it, context) }
            div {
                id = "pickup"
                if (menu.fulfillment.delivery != null) hide()
                box(texts.pickUpAt) {
                    iconLine(Icon.MAP_PIN, context) {
                        +store.shortAddress
                        br
                        +listOfNotNull(store.profile.name, menu.closingTextOf(now, context)).joinToString(", ")
                    }
                }
            }
            div {
                id = "customer"
                box(texts.customer) {
                    div {
                        id = "remembered"
                        hide()
                        notice("info", texts.remembered, context) {
                            button(type = ButtonType.button, classes = "text-button") { +texts.forget }
                        }
                    }
                    textField("name", texts.name, texts.nameMissing, context) {
                        attributes["autocomplete"] = "name"
                        maxLength = MAX_NAME_LENGTH.toString()
                    }
                    textField("phone", texts.phone, texts.phoneInvalid, context, hint = texts.phoneHint, type = InputType.tel) {
                        attributes["autocomplete"] = "tel"
                    }
                    label("check") {
                        input(type = InputType.checkBox, name = "remember") {
                            id = "remember"
                            attributes["autocomplete"] = "off"
                        }
                        +texts.remember
                    }
                }
            }
            paymentChoice(menu.paymentMethods, context) {
                textField("change", texts.change, texts.changeTooLow, context, hint = "") {
                    required = false
                    attributes["inputmode"] = "decimal"
                    attributes["autocomplete"] = "off"
                    maxLength = MAX_CHANGE_LENGTH.toString()
                }
            }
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

private fun FlowContent.addressBox(delivery: Delivery, context: PageContext) {
    val texts = context.texts.checkout
    div {
        id = "address"
        box(texts.address) {
            when (delivery) {
                is Delivery.ByNeighborhood ->
                    selectField("neighborhood", texts.neighborhood, texts.neighborhoodMissing, texts.chooseNeighborhood, delivery.areas.associate { it.id to it.name }, context)
                is Delivery.Fixed ->
                    addressField("neighborhood", texts.neighborhood, texts.neighborhoodMissing, MAX_NEIGHBORHOOD_LENGTH, "address-level3", context)
            }
            div("street-and-number") {
                id = "street-and-number"
                addressField("street", texts.street, texts.streetMissing, MAX_STREET_LENGTH, "address-line1", context)
                addressField("number", texts.number, texts.numberMissing, MAX_NUMBER_LENGTH, "off", context)
            }
            addressField("complement", texts.complement, error = null, MAX_COMPLEMENT_LENGTH, "address-line2", context)
            addressField("reference", texts.reference, error = null, MAX_REFERENCE_LENGTH, "off", context)
        }
    }
}

private fun FlowContent.addressField(name: String, label: String, error: String?, longest: Int, autocomplete: String, context: PageContext) {
    textField(name, label, error, context) {
        attributes["autocomplete"] = autocomplete
        maxLength = longest.toString()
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
            sentLine(DELIVERY, Icon.BIKE, texts.deliverySent, context)
            sentLine(PICKUP, Icon.MAP_PIN, "${texts.pickUpAt} ${store.shortAddress}", context)
            paymentLines(texts.payments, context)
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
    sumTemplate("pickup-sum-template", texts.pickup, texts.free, "{total}", context)
    sumTemplate("delivery-sum-template", texts.delivery, "{fee}", "{total}", context)
    sumTemplate("lowest-sum-template", texts.delivery, context.texts.store.priceFrom("{fee}"), context.texts.store.priceFrom("{total}"), context)
    template("fee-hint-template") { p { +texts.neighborhoodFee } }
    template("change-hint-template") { p { +texts.changeHint } }
    template("change-error-template") { p { +texts.changeTooLow } }
    listOf("one-error-template" to texts.wrongField, "many-errors-template" to texts.wrongFields).forEach { (name, title) ->
        template(name) {
            div("notice error form-summary") {
                icon(Icon.CIRCLE_ALERT, context)
                div {
                    strong { +title }
                    ul {}
                }
            }
        }
    }
    template("error-link-template") { ul { li { a(href = "#{field}") { +"{label}" } } } }
}

private fun FlowContent.changeTemplates(menu: StoreMenu, now: ZonedDateTime, context: PageContext) {
    val texts = context.texts.checkout
    dialogTemplate("total-dialog", texts.totalChanged)
    val opening = (menu.availability as? StoreAvailability.Closed)?.nextOpening?.atZone(now.zone)?.toLocalDateTime()
        ?.let { "${context.texts.store.opensAt(it, now.toLocalDate())}. " }.orEmpty()
    dialogTemplate("closed-dialog", texts.closed.copy(explanation = opening + texts.closed.explanation))
    dialogTemplate("paused-dialog", texts.paused)
    mapOf(
        "went-up-template" to texts.changes.wentUp,
        "went-down-template" to texts.changes.wentDown,
        "one-ended-template" to texts.changes.oneEnded,
        "many-ended-template" to texts.changes.manyEnded,
        "fee-changed-template" to texts.changes.fee,
        "many-changes-template" to texts.changes.many,
        "gone-error-template" to texts.neighborhoodGoneError,
    ).forEach { (name, text) -> template(name) { p { +text } } }
    template("gone-template") {
        if (menu.fulfillment.pickupEnabled) {
            notice("warning", texts.neighborhoodGone, context) {
                pickupInstead(context)
            }
        } else {
            notice("warning", texts.neighborhoodGoneWithoutPickup, context)
        }
    }
    if (menu.fulfillment.pickupEnabled) {
        template("delivery-minimum-template") { notice("info", context.texts.cart.belowMinimum, context) { pickupInstead(context) } }
    } else {
        template("delivery-minimum-template") { notice("info", context.texts.cart.belowMinimumWithoutPickup, context) }
    }
    template("one-minute-template") { notice("warning", texts.waitOneMinute, context) }
    template("many-minutes-template") { notice("warning", texts.waitMinutes, context) }
}

private fun FlowContent.pickupInstead(context: PageContext) {
    button(type = ButtonType.button, classes = "text-button pickup-instead") { +context.texts.checkout.pickUpInstead }
}

private fun FlowContent.reviewLink(store: Store, context: PageContext) {
    a(href = "/${store.profile.slug}/cart", classes = "text-button") { +context.texts.checkout.review }
}

private fun FlowContent.sumTemplate(name: String, way: String, fee: String, total: String, context: PageContext) {
    val texts = context.texts.checkout
    template(name) {
        dl("sum") {
            amount(texts.subtotal, "{subtotal}")
            amount(way, fee)
            amount(texts.total, total, "total")
        }
    }
}

private fun StoreMenu.closingTextOf(now: ZonedDateTime, context: PageContext): String? =
    hours.closingAfter(now)
        ?.takeIf { availability == StoreAvailability.Open }
        ?.let { context.texts.store.openUntil(it.toLocalTime()).replaceFirstChar(Char::lowercase) }

private val Store.shortAddress: String get() = "${address.street}, ${address.number}, ${address.neighborhood}"
