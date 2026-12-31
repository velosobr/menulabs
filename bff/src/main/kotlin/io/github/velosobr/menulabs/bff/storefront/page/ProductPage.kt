package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.bff.storefront.page.components.Icon
import io.github.velosobr.menulabs.bff.storefront.page.components.allergens
import io.github.velosobr.menulabs.bff.storefront.page.components.credit
import io.github.velosobr.menulabs.bff.storefront.page.components.icon
import io.github.velosobr.menulabs.bff.storefront.page.components.notice
import io.github.velosobr.menulabs.bff.storefront.page.components.optionGroup
import io.github.velosobr.menulabs.bff.storefront.page.components.photoOrIcon
import io.github.velosobr.menulabs.bff.storefront.page.components.sizes
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.Product
import kotlinx.html.BODY
import kotlinx.html.FlowContent
import kotlinx.html.a
import kotlinx.html.div
import kotlinx.html.form
import kotlinx.html.h1
import kotlinx.html.header
import kotlinx.html.id
import kotlinx.html.main
import kotlinx.html.noScript
import kotlinx.html.output
import kotlinx.html.p
import kotlinx.html.span

private const val PHOTO_SIZES = "(min-width: 900px) 50vw, (min-resolution: 2.5dppx) 67vw, 100vw"

internal fun BODY.productPage(store: Store, product: MenuProduct, data: String, context: PageContext) {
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
            attributes["data-product"] = data
            attributes["data-currency"] = store.profile.currency
            div("build") {
                product.photo?.let { image ->
                    div("visual") {
                        span("photo") { photoOrIcon(image, PHOTO_SIZES, context) { attributes["fetchpriority"] = "high" } }
                    }
                }
                div("choices") {
                    if (product.isSoldOut) soldOutNotice(menuUrl, context)
                    h1 { +product.name }
                    product.description?.let { p("description") { +it } }
                    allergens(product, context)
                    noScript { notice("warning", context.texts.product.scriptsNeeded, context) }
                    sizes(product.product, store.profile.currency, context)
                    product.product.groups.forEach { optionGroup(it, store.profile.currency, context) }
                }
            }
            div("total") {
                span { +context.texts.checkout.total }
                +" "
                output { +product.product.initialPrice.format(store.profile.currency, context.texts.locale) }
            }
        }
    }
    credit(context)
}

private fun FlowContent.soldOutNotice(menuUrl: String, context: PageContext) {
    notice("error", context.texts.product.soldOut, context) {
        a(href = menuUrl, classes = "text-button") { +context.texts.product.seeMenu }
    }
}

private val Product.initialPrice: Money get() = initialVariant?.price ?: price ?: variants.first().price
