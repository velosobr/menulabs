package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import io.github.velosobr.menulabs.bff.storefront.page.canBeOrderedIn
import io.github.velosobr.menulabs.bff.storefront.page.format
import io.github.velosobr.menulabs.bff.storefront.page.initialVariant
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.Option
import io.github.velosobr.menulabs.shared.OptionGroup
import io.github.velosobr.menulabs.shared.Product
import kotlinx.html.FIELDSET
import kotlinx.html.FlowContent
import kotlinx.html.INPUT
import kotlinx.html.InputType
import kotlinx.html.div
import kotlinx.html.fieldSet
import kotlinx.html.input
import kotlinx.html.label
import kotlinx.html.legend
import kotlinx.html.p
import kotlinx.html.small
import kotlinx.html.span

internal fun FlowContent.sizes(product: Product, currency: String, context: PageContext) {
    if (product.variants.isEmpty()) return
    group(context.texts.product.size) {
        p("rule") { +context.texts.ruleOf(minimum = 1, maximum = 1, included = 0) }
        div("options") {
            product.variants.forEach { variant ->
                if (product.canBeOrderedIn(variant)) {
                    choice(InputType.radio, "variant", variant.id, variant.name, variant.price.format(currency, context.texts.locale)) {
                        checked = variant == product.initialVariant
                    }
                } else {
                    soldOutChoice(variant.name, context)
                }
            }
        }
    }
}

internal fun FlowContent.optionGroup(group: OptionGroup, currency: String, context: PageContext) {
    val isSingleChoice = group.min == 1 && group.max == 1
    group(group.name, group.id) {
        p("rule") { +context.texts.ruleOf(group.min, group.max, group.includedQuantity) }
        if (group.min > 0) {
            p("tag required") { +context.texts.product.required }
        } else {
            p("tag") {
                span("count") { +"0" }
                +" ${context.texts.ofMaximum(group.max)}"
            }
        }
        div("options") {
            group.options.forEach { option ->
                if (option.available) {
                    val type = if (isSingleChoice) InputType.radio else InputType.checkBox
                    choice(type, "group-${group.id}", option.id, option.name, group.priceTextOf(option, currency, context))
                } else {
                    soldOutChoice(option.name, context)
                }
            }
        }
    }
}

private fun OptionGroup.priceTextOf(option: Option, currency: String, context: PageContext): String? = when {
    options.all { it.price == Money.ZERO } -> null
    option.price == Money.ZERO -> context.texts.checkout.free
    else -> "+ ${option.price.format(currency, context.texts.locale)}"
}

private fun FlowContent.group(name: String, id: String? = null, content: FIELDSET.() -> Unit) {
    fieldSet("group") {
        id?.let { attributes["data-group"] = it }
        legend { +name }
        content()
    }
}

private fun FlowContent.choice(
    type: InputType,
    group: String,
    id: String,
    name: String,
    price: String?,
    configure: INPUT.() -> Unit = {},
) {
    label("option") {
        span { +name }
        price?.let {
            +" "
            small { +it }
        }
        input(type = type, name = group) {
            value = id
            configure()
        }
    }
}

private fun FlowContent.soldOutChoice(name: String, context: PageContext) {
    div("option sold-out") {
        span { +name }
        +" "
        span("tag") { +context.texts.store.soldOut }
    }
}
