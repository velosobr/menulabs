package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.bff.storefront.page.components.Icon
import io.github.velosobr.menulabs.bff.storefront.page.components.allergens
import io.github.velosobr.menulabs.bff.storefront.page.components.credit
import io.github.velosobr.menulabs.bff.storefront.page.components.hide
import io.github.velosobr.menulabs.bff.storefront.page.components.icon
import io.github.velosobr.menulabs.bff.storefront.page.components.notice
import io.github.velosobr.menulabs.bff.storefront.page.components.optionGroup
import io.github.velosobr.menulabs.bff.storefront.page.components.photoOrIcon
import io.github.velosobr.menulabs.bff.storefront.page.components.sizes
import io.github.velosobr.menulabs.bff.storefront.page.components.stepper
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.Product
import kotlinx.html.BODY
import kotlinx.html.ButtonType
import kotlinx.html.FlowContent
import kotlinx.html.a
import kotlinx.html.b
import kotlinx.html.button
import kotlinx.html.div
import kotlinx.html.form
import kotlinx.html.h1
import kotlinx.html.header
import kotlinx.html.id
import kotlinx.html.label
import kotlinx.html.main
import kotlinx.html.noScript
import kotlinx.html.output
import kotlinx.html.p
import kotlinx.html.role
import kotlinx.html.span
import kotlinx.html.strong
import kotlinx.html.textArea

private const val PHOTO_SIZES = "(min-width: 900px) 50vw, (min-resolution: 2.5dppx) 67vw, 100vw"

private const val MAX_NOTE_LENGTH = 200
private const val MAX_QUANTITY = 50

internal fun BODY.productPage(
    store: Store,
    product: MenuProduct,
    data: String,
    context: PageContext,
    storeNotice: FlowContent.() -> Unit,
) {
    val menuUrl = "/${store.profile.slug}"
    header("topbar") {
        a(href = menuUrl, classes = "icon-button") {
            attributes["aria-label"] = context.texts.checkout.back
            icon(Icon.ARROW_LEFT, context)
        }
        span("title") { +store.profile.name }
    }
    main {
        form(classes = "assembly") {
            id = "product"
            novalidate = true
            attributes["data-store"] = store.profile.slug
            attributes["data-currency"] = store.profile.currency
            attributes["data-cart"] = "$menuUrl/cart"
            div {
                id = "product-data"
                hide()
                attributes["data-product"] = data
            }
            div("build") {
                id = "build"
                product.photo?.let { image ->
                    div("visual") {
                        id = "photo"
                        span("photo") { photoOrIcon(image, PHOTO_SIZES, context) { attributes["fetchpriority"] = "high" } }
                    }
                }
                div("choices") {
                    id = "choices"
                    div("urgent") {
                        id = "sold-out"
                        role = "status"
                        if (product.isSoldOut) soldOutNotice(menuUrl, context)
                    }
                    lostChoices(context)
                    div("urgent") {
                        id = "not-kept"
                        role = "status"
                        notice("error", context.texts.product.notKept, context, isHidden = true)
                    }
                    storeNotice()
                    h1 { +product.name }
                    product.description?.let {
                        p("description") {
                            id = "description"
                            +it
                        }
                    }
                    div {
                        id = "allergens"
                        allergens(product, context)
                    }
                    noScript { notice("warning", context.texts.product.scriptsNeeded, context) }
                    sizes(product.product, store.profile.currency, context)
                    product.product.groups.forEach { optionGroup(product.product, it, store.profile.currency, context) }
                    noteField(context)
                }
            }
            addBar(product, store.profile.currency, context)
        }
    }
    credit(context)
}

private fun FlowContent.noteField(context: PageContext) {
    div("field note") {
        id = "note-field"
        label {
            htmlFor = "note"
            +context.texts.product.note
        }
        textArea(rows = "2") {
            id = "note"
            name = "note"
            maxLength = MAX_NOTE_LENGTH.toString()
            placeholder = context.texts.product.noteExample
            attributes["aria-describedby"] = "note-length"
        }
        p("message") {
            id = "note-length"
            span { +"0" }
            +"/$MAX_NOTE_LENGTH"
        }
    }
}

private fun FlowContent.addBar(product: MenuProduct, currency: String, context: PageContext) {
    val texts = context.texts.product
    val price = product.product.initialPrice.takeIf { it > Money.ZERO || product.product.groups.none { group -> group.min > 0 } }
        ?.format(currency, context.texts.locale).orEmpty()
    div("add-bar") {
        id = "add-bar"
        stepper("quantity", value = 1, what = texts.quantity, context) { max = MAX_QUANTITY.toString() }
        button(type = ButtonType.submit, classes = if (product.isSoldOut) "button unavailable" else "button") {
            disabled = true
            span("to-add") { +texts.add }
            span("to-save") {
                hide()
                +texts.save
            }
            +" "
            b("price") { +price }
        }
        output("spoken") {
            +"${context.texts.checkout.total} "
            span("price") { +price }
        }
    }
}

private fun FlowContent.lostChoices(context: PageContext) {
    val texts = context.texts.product
    div("urgent") {
        id = "lost-choices"
        role = "status"
        div("notice warning") {
            hide()
            icon(Icon.CIRCLE_ALERT, context)
            div {
                strong { +texts.lostChoices.title }
                p {
                    +"${texts.removed} "
                    b("names") {}
                    +". ${texts.lostChoices.explanation}"
                }
                button(type = ButtonType.button, classes = "text-button") { +texts.understood }
            }
        }
    }
}

private fun FlowContent.soldOutNotice(menuUrl: String, context: PageContext) {
    notice("error", context.texts.product.soldOut, context) {
        a(href = menuUrl, classes = "text-button") { +context.texts.product.seeMenu }
    }
}

private val Product.initialPrice: Money get() = initialVariant?.price ?: price ?: variants.first().price
