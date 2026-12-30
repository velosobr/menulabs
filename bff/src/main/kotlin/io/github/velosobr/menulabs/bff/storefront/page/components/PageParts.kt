package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.ErrorTexts
import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import kotlinx.html.FlowContent
import kotlinx.html.a
import kotlinx.html.h1
import kotlinx.html.main
import kotlinx.html.p
import kotlinx.html.span

private const val SAME_PAGE = ""

internal fun FlowContent.errorScreen(icon: Icon, texts: ErrorTexts, context: PageContext, canTryAgain: Boolean = false) {
    main("error-screen") {
        span("badge") { icon(icon, context) }
        h1 { +texts.title }
        p { +texts.explanation }
        if (canTryAgain) a(href = SAME_PAGE, classes = "button") { +context.texts.tryAgain }
    }
}
