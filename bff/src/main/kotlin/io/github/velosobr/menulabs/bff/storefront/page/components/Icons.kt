package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import kotlinx.html.FlowOrPhrasingContent
import kotlinx.html.HTMLTag
import kotlinx.html.TagConsumer
import kotlinx.html.svg
import kotlinx.html.visit

enum class Icon(val fileName: String) {
    CLOUD_OFF("cloud-off"),
    STORE("store"),
}

internal fun FlowOrPhrasingContent.icon(icon: Icon, context: PageContext) {
    svg("icon") {
        attributes["aria-hidden"] = "true"
        UseTag("${context.iconsUrl}#${icon.fileName}", consumer).visit {}
    }
}

private class UseTag(href: String, consumer: TagConsumer<*>) :
    HTMLTag("use", consumer, mapOf("href" to href), inlineTag = true, emptyTag = false)
