package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.ErrorTexts
import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import kotlinx.html.FlowContent
import kotlinx.html.a
import kotlinx.html.div
import kotlinx.html.footer
import kotlinx.html.h1
import kotlinx.html.h2
import kotlinx.html.main
import kotlinx.html.p
import kotlinx.html.span

private const val SOURCE_CODE_URL = "https://github.com/velosobr/menulabs"
private const val SAME_PAGE = ""

internal fun FlowContent.skipLink(target: String, context: PageContext) {
    a(href = "#$target", classes = "skip") { +context.texts.skipToMenu }
}

internal fun FlowContent.credit(context: PageContext) {
    footer("credit") { a(href = SOURCE_CODE_URL) { +context.texts.madeWithMenuLabs } }
}

internal fun FlowContent.emptyMenu(context: PageContext) {
    div("empty") {
        span("badge") { icon(Icon.UTENSILS, context) }
        h2 { +context.texts.store.emptyMenu.title }
        p { +context.texts.store.emptyMenu.explanation }
    }
}

internal fun FlowContent.errorScreen(icon: Icon, texts: ErrorTexts, context: PageContext, canTryAgain: Boolean = false) {
    main("error-screen") {
        span("badge") { icon(icon, context) }
        h1 { +texts.title }
        p { +texts.explanation }
        if (canTryAgain) a(href = SAME_PAGE, classes = "button") { +context.texts.tryAgain }
    }
}
