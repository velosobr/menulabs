package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import kotlinx.html.FlowOrPhrasingContent
import kotlinx.html.HTMLTag
import kotlinx.html.TagConsumer
import kotlinx.html.svg
import kotlinx.html.visit

enum class Icon(val fileName: String) {
    ARROW_LEFT("arrow-left"),
    CIRCLE_ALERT("circle-alert"),
    CLOUD_OFF("cloud-off"),
    IMAGE_OFF("image-off"),
    MAP_PIN("map-pin"),
    PLUS("plus"),
    RECEIPT_TEXT("receipt-text"),
    STORE("store"),
    UTENSILS("utensils"),
    WALLET("wallet"),
}

internal fun FlowOrPhrasingContent.icon(icon: Icon, context: PageContext, classes: String? = null) {
    svg(listOfNotNull("icon", classes).joinToString(" ")) {
        attributes["aria-hidden"] = "true"
        UseTag("${context.iconsUrl}#${icon.fileName}", consumer).visit {}
    }
}

private class UseTag(href: String, consumer: TagConsumer<*>) :
    HTMLTag("use", consumer, mapOf("href" to href), inlineTag = true, emptyTag = false)
