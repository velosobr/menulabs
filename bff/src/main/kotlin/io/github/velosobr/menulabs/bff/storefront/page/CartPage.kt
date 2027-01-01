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
import kotlinx.html.noScript
import kotlinx.html.output
import kotlinx.html.p
import kotlinx.html.role
import kotlinx.html.span
import kotlinx.html.ul
import java.time.ZonedDateTime

private const val PHOTO_SIZES = "(min-width: 700px) 104px, 80px"

internal fun BODY.cartPage(store: PublicStore, menu: StoreMenu, data: String, now: ZonedDateTime, context: PageContext) {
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
        noScript {
            div("without-scripts") {
                notice("warning", context.texts.cart.scriptsNeeded, context)
                a(href = menuUrl, classes = "button") { +context.texts.product.seeMenu }
            }
        }
        cartForm(store, menu, now, context)
        div("undo") {
            id = "undo"
            role = "status"
        }
    }
    template("line-template") { line(menuUrl, context) }
    template("sum-template") { sum(menu.fulfillment, context) }
    noticeTemplates(menu.fulfillment, context)
    template("undo-template") {
        div("snackbar") {
            span { +context.texts.cart.removed }
            button(type = ButtonType.button, classes = "text-button") {
                id = "undo-button"
                +context.texts.cart.undo
            }
        }
    }
    credit(context)
}

private fun FlowContent.noticeTemplates(fulfillment: Fulfillment, context: PageContext) {
    val texts = context.texts.cart
    template("minimum-template") { notice("info", if (fulfillment.pickupEnabled) texts.belowMinimum else texts.belowMinimumWithoutPickup, context) }
    template("too-many-template") { notice("warning", texts.tooMany, context) }
    template("invalid-choice-template") { notice("warning", texts.invalidChoices, context) }
    template("one-sold-out-template") { notice("warning", texts.oneSoldOut, context) }
    template("many-sold-out-template") { notice("warning", texts.manySoldOut, context) }
    template("price-up-template") { notice("warning", texts.priceWentUp, context) }
    template("price-down-template") { notice("warning", texts.priceWentDown, context) }
    template("many-prices-template") { notice("warning", texts.manyPrices, context) }
}

private fun FlowContent.closedNotice(menu: StoreMenu, now: ZonedDateTime, context: PageContext) {
    val texts = context.texts.cart
    div("store-notice") {
        id = "store-notice"
        role = "status"
        when (val availability = menu.availability) {
            StoreAvailability.Open -> Unit
            is StoreAvailability.Closed -> {
                val opening = availability.nextOpening?.atZone(now.zone)?.toLocalDateTime()?.let { context.texts.store.opensAt(it, now.toLocalDate()) }
                notice("info", ErrorTexts(texts.closed, listOfNotNull(opening, texts.keptHere).joinToString(". ")), context)
            }
            StoreAvailability.Paused ->
                notice("warning", ErrorTexts(texts.paused.title, "${texts.paused.explanation}. ${texts.keptHere}"), context)
        }
    }
}

private fun FlowContent.cartForm(store: PublicStore, menu: StoreMenu, now: ZonedDateTime, context: PageContext) {
    val texts = context.texts.cart
    form(classes = "columns") {
        id = "cart"
        hide()
        attributes["data-store"] = store.slug
        attributes["data-currency"] = store.currency
        div {
            id = "cart-items"
            closedNotice(menu, now, context)
            div("notices") {
                id = "notices"
                role = "status"
            }
            ul("lines") { id = "lines" }
            a(href = "/${store.slug}", classes = "text-button more") {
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
                    span {
                        +when (menu.availability) {
                            StoreAvailability.Open -> texts.goOn
                            is StoreAvailability.Closed -> texts.goOnWhenOpen
                            StoreAvailability.Paused -> texts.goOnWhenResumed
                        }
                    }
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

private fun FlowContent.line(menuUrl: String, context: PageContext) {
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
                flag("sold-out-flag", Icon.CIRCLE_ALERT, texts.soldOut, context)
                flag("choice-flag", Icon.CIRCLE_ALERT, texts.invalidChoice, context)
                flag("note-flag", Icon.INFO, texts.lostNote, context)
                flag("price-flag", Icon.INFO, texts.oldPrice, context)
                div("line-foot") {
                    id = "foot-{id}"
                    b("price") { +"{price}" }
                    stepperButtons("{quantity}", "{name}", context)
                }
            }
            div("actions") {
                id = "actions-{id}"
                a(href = "$menuUrl/products/{product}?item={id}", classes = "icon-button edit") {
                    attributes["aria-label"] = texts.edit
                    icon(Icon.PENCIL, context)
                }
                button(type = ButtonType.button, classes = "icon-button remove") {
                    attributes["aria-label"] = texts.remove
                    icon(Icon.TRASH, context)
                }
            }
        }
    }
}

private fun FlowContent.flag(kind: String, icon: Icon, text: String, context: PageContext) {
    p("flag $kind") {
        id = "$kind-{id}"
        icon(icon, context)
        span { +text }
    }
}

private fun FlowContent.sum(fulfillment: Fulfillment, context: PageContext) {
    val texts = context.texts
    val areas = (fulfillment.delivery as? Delivery.ByNeighborhood)?.areas.orEmpty()
    val dependsOnNeighborhood = areas.distinctBy { it.fee }.size > 1
    fun amountOf(value: String) = if (dependsOnNeighborhood) texts.store.priceFrom(value) else value
    dl("sum") {
        amount(texts.checkout.subtotal, "{subtotal}")
        if (fulfillment.delivery == null) amount(texts.checkout.pickup, texts.checkout.free) else amount(texts.cart.delivery, amountOf("{fee}"))
        amount(texts.checkout.total, amountOf("{total}"), "total")
    }
}
