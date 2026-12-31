package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import io.github.velosobr.menulabs.bff.storefront.page.canBeOrderedIn
import io.github.velosobr.menulabs.bff.storefront.page.format
import io.github.velosobr.menulabs.bff.storefront.page.initialVariant
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.Option
import io.github.velosobr.menulabs.shared.OptionGroup
import io.github.velosobr.menulabs.shared.Product
import io.github.velosobr.menulabs.shared.ProductVariant
import kotlinx.html.ButtonType
import kotlinx.html.FIELDSET
import kotlinx.html.FlowContent
import kotlinx.html.INPUT
import kotlinx.html.InputType
import kotlinx.html.SPAN
import kotlinx.html.b
import kotlinx.html.button
import kotlinx.html.div
import kotlinx.html.fieldSet
import kotlinx.html.id
import kotlinx.html.input
import kotlinx.html.label
import kotlinx.html.legend
import kotlinx.html.p
import kotlinx.html.small
import kotlinx.html.span

internal fun FlowContent.sizes(product: Product, currency: String, context: PageContext) {
    if (product.variants.isEmpty()) return
    group(context.texts.product.size, "sizes") {
        div {
            id = "limits-sizes"
            p("rule") { +context.texts.ruleOf(minimum = 1, maximum = 1, included = 0) }
            groupError("missing", context) { +context.texts.chooseMore(minimum = 1, maximum = 1) }
        }
        div("options") {
            product.variants.forEach { variant ->
                if (product.canBeOrderedIn(variant)) {
                    choice("size-${variant.id}", InputType.radio, "variant", variant.id, variant.name, variant.price.format(currency, context.texts.locale)) {
                        checked = variant == product.initialVariant
                    }
                } else {
                    soldOutChoice("size-${variant.id}", variant.name, context)
                }
            }
        }
    }
}

internal fun FlowContent.optionGroup(product: Product, group: OptionGroup, currency: String, context: PageContext) {
    val limits = product.limitsOf(group)
    val isSingleChoice = limits.all { it.group.min == 1 && it.group.max == 1 }
    val canRepeat = group.allowRepeat && limits.any { it.group.max > 1 }
    val initial = limits.find { it.variant == product.initialVariant } ?: limits.first()
    group(group.name, "group-${group.id}", group.id) {
        div {
            id = "limits-group-${group.id}"
            limits.forEach { limitsText(it, isSingleChoice, isHidden = it != initial, context) }
        }
        div("options") {
            group.options.forEach { option ->
                val price = group.priceTextOf(option, currency, context)
                when {
                    !option.available -> soldOutChoice("option-${group.id}-${option.id}", option.name, context)
                    canRepeat -> repeatableChoice("option-${group.id}-${option.id}", "group-${group.id}", option, price, context)
                    else -> {
                        val type = if (isSingleChoice) InputType.radio else InputType.checkBox
                        choice("option-${group.id}-${option.id}", type, "group-${group.id}", option.id, option.name, price)
                    }
                }
            }
        }
    }
}

private class Limits(val variant: ProductVariant?, val group: OptionGroup)

private fun Product.limitsOf(group: OptionGroup): List<Limits> {
    if (variants.none { group.id in it.groupOverrides }) return listOf(Limits(variant = null, group))
    return variants.map { variant ->
        val override = variant.groupOverrides[group.id]
        Limits(
            variant,
            group.copy(
                min = override?.min ?: group.min,
                max = override?.max ?: group.max,
                includedQuantity = override?.includedQuantity ?: group.includedQuantity,
            ),
        )
    }
}

private fun FlowContent.limitsText(limits: Limits, isSingleChoice: Boolean, isHidden: Boolean, context: PageContext) {
    val group = limits.group
    div("limits") {
        limits.variant?.let { attributes["data-size"] = it.id }
        if (isHidden) hide()
        p("rule") {
            limits.variant?.let { span("size-name") { +context.texts.forSize(it.name) } }
            +context.texts.ruleOf(group.min, group.max, group.includedQuantity)
        }
        if (group.min > 0) p("tag required") { +context.texts.product.required }
        if (!isSingleChoice) {
            p("tag units") {
                if (group.min > 0) hide()
                span { +"0" }
                +" ${context.texts.ofMaximum(group.max)}"
            }
        }
        groupError("missing", context) { +context.texts.chooseMore(group.min, group.max) }
        groupError("excess", context) {
            +"${context.texts.tooMany(group.max)} "
            span("excess-units") {}
            +"."
        }
    }
}

private fun FlowContent.groupError(kind: String, context: PageContext, text: SPAN.() -> Unit) {
    p("group-error") {
        attributes["data-error"] = kind
        hide()
        icon(Icon.CIRCLE_ALERT, context)
        span { text() }
    }
}

private fun OptionGroup.priceTextOf(option: Option, currency: String, context: PageContext): String? = when {
    options.all { it.price == Money.ZERO } -> null
    option.price == Money.ZERO -> context.texts.checkout.free
    else -> "+ ${option.price.format(currency, context.texts.locale)}"
}

private fun FlowContent.group(name: String, partId: String, groupId: String? = null, content: FIELDSET.() -> Unit) {
    fieldSet("group") {
        id = partId
        groupId?.let { attributes["data-group"] = it }
        attributes["aria-describedby"] = "limits-$partId"
        legend { +name }
        content()
    }
}

private fun FlowContent.choice(
    partId: String,
    type: InputType,
    group: String,
    id: String,
    name: String,
    price: String?,
    configure: INPUT.() -> Unit = {},
) {
    label("option") {
        this.id = partId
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

private fun FlowContent.repeatableChoice(partId: String, group: String, option: Option, price: String?, context: PageContext) {
    div("option repeatable") {
        id = partId
        span { +option.name }
        price?.let {
            +" "
            small { +it }
        }
        button(type = ButtonType.button, classes = "add") {
            attributes["data-step"] = "1"
            attributes["aria-label"] = context.texts.add(option.name)
            icon(Icon.PLUS, context)
        }
        stepper(group, value = 0, what = option.name, context) { attributes["data-option"] = option.id }
    }
}

internal fun FlowContent.stepper(name: String, value: Int, what: String, context: PageContext, configure: INPUT.() -> Unit) {
    stepperButtons(value.toString(), what, context, isHidden = value == 0) {
        input(type = InputType.number, name = name) {
            hide()
            this.value = value.toString()
            configure()
        }
    }
}

internal fun FlowContent.stepperButtons(
    value: String,
    what: String,
    context: PageContext,
    isHidden: Boolean = false,
    content: SPAN.() -> Unit = {},
) {
    span("stepper") {
        if (isHidden) hide()
        stepButton(-1, Icon.MINUS, context.texts.decrease(what), context)
        b { +value }
        stepButton(1, Icon.PLUS, context.texts.increase(what), context)
        content()
    }
}

private fun SPAN.stepButton(step: Int, icon: Icon, label: String, context: PageContext) {
    button(type = ButtonType.button) {
        attributes["data-step"] = step.toString()
        attributes["aria-label"] = label
        icon(icon, context)
    }
}

private fun FlowContent.soldOutChoice(partId: String, name: String, context: PageContext) {
    div("option sold-out") {
        id = partId
        span { +name }
        +" "
        span("tag") { +context.texts.store.soldOut }
    }
}
