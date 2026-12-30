package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.bff.storefront.page.components.Icon
import io.github.velosobr.menulabs.bff.storefront.page.components.choice
import io.github.velosobr.menulabs.bff.storefront.page.components.choiceGroup
import io.github.velosobr.menulabs.bff.storefront.page.components.credit
import io.github.velosobr.menulabs.bff.storefront.page.components.cup
import io.github.velosobr.menulabs.bff.storefront.page.components.icon
import io.github.velosobr.menulabs.bff.storefront.page.components.notice
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.Product
import io.github.velosobr.menulabs.shared.ProductSelection
import io.github.velosobr.menulabs.shared.ProductVariant
import io.github.velosobr.menulabs.shared.Validated
import io.github.velosobr.menulabs.shared.priceProduct
import kotlinx.html.BODY
import kotlinx.html.FlowContent
import kotlinx.html.InputType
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

internal fun BODY.productPage(store: Store, details: ProductDetails, data: String, context: PageContext) {
    val product = details.product
    val drawing = details.drawingIn(store)
    header("topbar") {
        a(href = "/${store.profile.slug}", classes = "icon-button") {
            attributes["aria-label"] = context.texts.checkout.back
            icon(Icon.ARROW_LEFT, context)
        }
        span("title") { +store.profile.name }
    }
    main {
        form(classes = if (drawing == null) "assembly" else "assembly animated") {
            id = "product"
            attributes["data-product"] = data
            attributes["data-currency"] = store.profile.currency
            drawing?.let { cup(it) }
            div("choices") {
                h1 { +product.name }
                details.description?.let { p("description") { +it } }
                noScript { notice("warning", context.texts.product.scriptsNeeded, context) }
                choices(product, store.profile.currency, context)
            }
            // TODO(site-assembly): add the product to the cart, with the quantity.
            div("total") {
                span { +context.texts.checkout.total }
                +" "
                output { +product.initialPrice.format(store.profile.currency, context.texts.locale) }
            }
        }
    }
    credit(context)
}

internal fun ProductDetails.drawingIn(store: Store): CupDrawing? = drawing.takeIf { store.assemblyAnimationEnabled }

private fun FlowContent.choices(product: Product, currency: String, context: PageContext) {
    val texts = context.texts.product
    val initialVariant = product.initialVariant
    if (product.variants.isNotEmpty()) {
        choiceGroup(texts.size, texts.chooseOne) {
            product.variants.forEach {
                choice(InputType.radio, "variant", it.id, it.name, it.price.format(currency, context.texts.locale)) {
                    checked = it == initialVariant
                    disabled = !it.available
                }
            }
        }
    }
    product.groups.forEach { group ->
        choiceGroup(group.name, context.texts.ruleOf(group.max, group.includedQuantity), group.id, context.texts.ofMaximum(group.max)) {
            group.options.forEach {
                choice(InputType.checkBox, "group-${group.id}", it.id, it.name, "+ ${it.price.format(currency, context.texts.locale)}") {
                    disabled = !it.available
                    if (!it.available) attributes["data-sold-out"] = ""
                }
            }
        }
    }
}

private val Product.initialVariant: ProductVariant? get() = variants.firstOrNull { it.available }

private val Product.initialPrice: Money
    get() = when (val price = priceProduct(this, ProductSelection(initialVariant?.id))) {
        is Validated.Valid -> price.value.unitPrice
        is Validated.Invalid -> initialVariant?.price ?: this.price ?: Money.ZERO
    }
