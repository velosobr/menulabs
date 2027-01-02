package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import kotlinx.html.FlowOrPhrasingContent
import kotlinx.html.HTMLTag
import kotlinx.html.TagConsumer
import kotlinx.html.svg
import kotlinx.html.visit

enum class Icon(val fileName: String) {
    ARROW_LEFT("arrow-left"),
    BANKNOTE("banknote"),
    BIKE("bike"),
    CHEVRON_DOWN("chevron-down"),
    CIRCLE_ALERT("circle-alert"),
    CLOCK("clock"),
    CLOUD_OFF("cloud-off"),
    CREDIT_CARD("credit-card"),
    IMAGE_OFF("image-off"),
    INFO("info"),
    MAP_PIN("map-pin"),
    MINUS("minus"),
    PENCIL("pencil"),
    PLUS("plus"),
    QR_CODE("qr-code"),
    RECEIPT_TEXT("receipt-text"),
    SHOPPING_BAG("shopping-bag"),
    STORE("store"),
    TRASH("trash-2"),
    UTENSILS("utensils"),
}

internal fun FlowOrPhrasingContent.icon(icon: Icon, context: PageContext, classes: String? = null) {
    svg(listOfNotNull("icon", classes).joinToString(" ")) {
        attributes["aria-hidden"] = "true"
        UseTag("${context.iconsUrl}#${icon.fileName}", consumer).visit {}
    }
}

private class UseTag(href: String, consumer: TagConsumer<*>) :
    HTMLTag("use", consumer, mapOf("href" to href), inlineTag = true, emptyTag = false)
