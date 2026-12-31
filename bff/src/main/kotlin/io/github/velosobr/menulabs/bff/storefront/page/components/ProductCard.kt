package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.store.PublicStore
import io.github.velosobr.menulabs.bff.storefront.page.MenuProduct
import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import io.github.velosobr.menulabs.bff.storefront.page.format
import kotlinx.html.ARTICLE
import kotlinx.html.FlowContent
import kotlinx.html.a
import kotlinx.html.article
import kotlinx.html.div
import kotlinx.html.h3
import kotlinx.html.id
import kotlinx.html.p
import kotlinx.html.span

private const val CARD_SIZES = "104px"
private const val HIGHLIGHT_SIZES = "(min-width: 700px) 570px, (min-resolution: 2.5dppx) 62vw, calc(100vw - 32px)"

internal fun FlowContent.productCard(product: MenuProduct, store: PublicStore, menuHasPhotos: Boolean, context: PageContext) {
    val classes = when {
        !menuHasPhotos -> "product plain"
        product.isHighlighted && product.photo != null -> "product highlight"
        else -> "product"
    }
    article(if (product.isSoldOut) "$classes sold-out" else classes) {
        id = product.anchor
        if (menuHasPhotos) productPhoto(product, context)
        div {
            h3 { +product.name }
            product.description?.let { p("description") { +it } }
            allergens(product, context)
            price(product, store.currency, context)
        }
        if (product.isSoldOut) {
            span("tag") { +context.texts.store.soldOut }
        } else {
            a(href = "/${store.slug}/products/${product.id}", classes = "add") {
                attributes["aria-label"] = context.texts.choose(product.name)
                icon(Icon.PLUS, context)
            }
        }
    }
}

private fun ARTICLE.productPhoto(product: MenuProduct, context: PageContext) {
    val image = product.photo
    span("photo") {
        if (image == null) {
            icon(Icon.UTENSILS, context)
        } else {
            photoOrIcon(image, sizes = if (product.isHighlighted) HIGHLIGHT_SIZES else CARD_SIZES, context) { attributes["loading"] = "lazy" }
        }
    }
}

internal fun FlowContent.allergens(product: MenuProduct, context: PageContext) {
    val allergens = product.allergens ?: return
    p("allergens") {
        icon(Icon.INFO, context)
        span { +allergens }
    }
}

private fun FlowContent.price(product: MenuProduct, currency: String, context: PageContext) {
    val price = product.startingPrice ?: return
    val value = price.value.format(currency, context.texts.locale)
    p("price") { +if (price.dependsOnChoices) context.texts.store.priceFrom(value) else value }
}

private val MenuProduct.anchor: String get() = "product-$id"
