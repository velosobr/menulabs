package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.ErrorTexts
import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import kotlinx.html.FlowContent
import kotlinx.html.HTMLTag
import kotlinx.html.HtmlBlockTag
import kotlinx.html.TagConsumer
import kotlinx.html.a
import kotlinx.html.div
import kotlinx.html.footer
import kotlinx.html.h1
import kotlinx.html.h2
import kotlinx.html.main
import kotlinx.html.p
import kotlinx.html.span
import kotlinx.html.visit

private const val SOURCE_CODE_URL = "https://github.com/velosobr/menulabs"
private const val SAME_PAGE = ""

internal fun FlowContent.skipLink(target: String, context: PageContext) {
    a(href = "#$target", classes = "skip") { +context.texts.skipToMenu }
}

internal fun FlowContent.credit(context: PageContext) {
    footer("credit") { a(href = SOURCE_CODE_URL) { +context.texts.madeWithMenuLabs } }
}

internal fun FlowContent.emptyMenu(context: PageContext) {
    div("empty") { emptyState(Icon.UTENSILS, context.texts.store.emptyMenu, context) }
}

internal fun FlowContent.emptyState(icon: Icon, texts: ErrorTexts, context: PageContext) {
    span("badge") { icon(icon, context) }
    h2 { +texts.title }
    p { +texts.explanation }
}

/** The scripts copy it and fill each `{name}`. */
internal fun FlowContent.template(id: String, content: FlowContent.() -> Unit) = TemplateTag(id, consumer).visit(content)

private class TemplateTag(id: String, consumer: TagConsumer<*>) :
    HTMLTag("template", consumer, mapOf("id" to id), inlineTag = false, emptyTag = false),
    HtmlBlockTag

internal fun FlowContent.errorScreen(icon: Icon, texts: ErrorTexts, context: PageContext, canTryAgain: Boolean = false) {
    main("error-screen") {
        span("badge") { icon(icon, context) }
        h1 { +texts.title }
        p { +texts.explanation }
        if (canTryAgain) a(href = SAME_PAGE, classes = "button") { +context.texts.tryAgain }
    }
}
