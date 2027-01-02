package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import io.github.velosobr.menulabs.bff.storefront.page.PaymentMethod
import io.github.velosobr.menulabs.bff.storefront.page.PaymentText
import kotlinx.html.FlowContent
import kotlinx.html.InputType
import kotlinx.html.LABEL
import kotlinx.html.div
import kotlinx.html.fieldSet
import kotlinx.html.h2
import kotlinx.html.hiddenInput
import kotlinx.html.id
import kotlinx.html.input
import kotlinx.html.label
import kotlinx.html.legend
import kotlinx.html.small
import kotlinx.html.span

internal const val DELIVERY = "DELIVERY"
internal const val PICKUP = "PICKUP"

private const val FULFILLMENT = "fulfillment"
private const val PAYMENT = "payment"

/** With a single way to receive, there is nothing to choose. */
internal fun FlowContent.fulfillmentChoice(delivers: Boolean, hasPickup: Boolean, context: PageContext) {
    val texts = context.texts.checkout
    if (!delivers || !hasPickup) {
        hiddenInput(name = FULFILLMENT) { value = if (delivers) DELIVERY else PICKUP }
        return
    }
    fieldSet("segmented") {
        id = "receive"
        legend("spoken") { +texts.howToReceive }
        label {
            id = "receive-delivery"
            radio(FULFILLMENT, DELIVERY, isChecked = true)
            icon(Icon.BIKE, context)
            +texts.delivery
        }
        label {
            id = "receive-pickup"
            radio(FULFILLMENT, PICKUP, isChecked = false)
            icon(Icon.STORE, context)
            +texts.pickup
        }
    }
}

internal fun FlowContent.paymentChoice(methods: List<PaymentMethod>, context: PageContext, change: FlowContent.() -> Unit) {
    val texts = context.texts.checkout
    fieldSet("box payment") {
        id = "payment"
        legend("spoken") { +texts.payment }
        h2 {
            attributes["aria-hidden"] = "true"
            +texts.payment
        }
        if (methods.isEmpty()) {
            div {
                id = "no-payment"
                attributes["tabindex"] = "-1"
                notice("info", texts.noPayment, context)
            }
        }
        methods.forEach { method ->
            val text = texts.payments.getValue(method)
            label("option pay") {
                id = "pay-${method.name}"
                icon(method.icon, context)
                span { +text.name }
                +" "
                small { +text.explanation }
                radio(PAYMENT, method.name, isChecked = method == methods.first())
            }
        }
        if (PaymentMethod.CASH in methods) {
            div {
                id = "change-box"
                hide()
                change()
            }
        }
    }
}

/** How an order that was sent is paid. The script shows only the line of the order. */
internal fun FlowContent.paymentLines(payments: Map<PaymentMethod, PaymentText>, context: PageContext) {
    payments.forEach { (method, text) ->
        sentLine("$DELIVERY ${method.name}", method.icon, text.onDelivery, context)
        sentLine("$PICKUP ${method.name}", method.icon, text.onPickup, context)
    }
}

internal fun FlowContent.sentLine(situation: String, icon: Icon, text: String, context: PageContext) {
    div {
        attributes["data-sent"] = situation
        hide()
        iconLine(icon, context) { +text }
    }
}

private val PaymentMethod.icon: Icon
    get() = when (this) {
        PaymentMethod.PIX -> Icon.QR_CODE
        PaymentMethod.CASH -> Icon.BANKNOTE
        PaymentMethod.CARD -> Icon.CREDIT_CARD
    }

private fun LABEL.radio(group: String, choice: String, isChecked: Boolean) {
    input(type = InputType.radio, name = group) {
        value = choice
        checked = isChecked
    }
}
