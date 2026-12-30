package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.MenuProduct
import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import io.github.velosobr.menulabs.bff.storefront.page.format
import kotlinx.html.FlowContent
import kotlinx.html.a
import kotlinx.html.article
import kotlinx.html.div
import kotlinx.html.h3
import kotlinx.html.id
import kotlinx.html.p
import kotlinx.html.span

internal fun FlowContent.productCard(product: MenuProduct, currency: String, menuHasPhotos: Boolean, context: PageContext) {
    article(if (menuHasPhotos) "product" else "product plain") {
        id = product.anchor
        if (menuHasPhotos) productPhoto(product, context)
        div {
            h3 { +product.name }
            product.description?.let { p("description") { +it } }
            p("price") { +product.price.format(currency, context.texts.locale) }
        }
        // TODO(site-assembly): open the page where the product is chosen.
        a(href = "#${product.anchor}", classes = "add") {
            attributes["aria-label"] = context.texts.choose(product.name)
            icon(Icon.PLUS, context)
        }
    }
}

private fun FlowContent.productPhoto(product: MenuProduct, context: PageContext) {
    val image = product.photo
    span("photo") {
        if (image == null) {
            icon(Icon.UTENSILS, context)
        } else {
            icon(Icon.IMAGE_OFF, context, "missing")
            photo(image, sizes = "104px") { attributes["loading"] = "lazy" }
        }
    }
}

private val MenuProduct.anchor: String get() = "product-$id"
