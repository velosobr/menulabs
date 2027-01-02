package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import kotlinx.html.DL
import kotlinx.html.FlowContent
import kotlinx.html.SPAN
import kotlinx.html.dd
import kotlinx.html.div
import kotlinx.html.dt
import kotlinx.html.h2
import kotlinx.html.p
import kotlinx.html.section
import kotlinx.html.span

internal fun FlowContent.box(title: String, content: FlowContent.() -> Unit) {
    section("box") {
        h2 { +title }
        content()
    }
}

internal fun FlowContent.iconLine(icon: Icon, context: PageContext, content: SPAN.() -> Unit) {
    p("icon-line") {
        icon(icon, context)
        span { content() }
    }
}

internal fun DL.amount(name: String, value: String, classes: String? = null) {
    div(classes) {
        this@amount.dt { +name }
        this@amount.dd { +value }
    }
}
