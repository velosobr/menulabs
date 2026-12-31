package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.ErrorTexts
import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import kotlinx.html.ButtonType
import kotlinx.html.CommonAttributeGroupFacade
import kotlinx.html.FlowContent
import kotlinx.html.INPUT
import kotlinx.html.InputType
import kotlinx.html.button
import kotlinx.html.div
import kotlinx.html.id
import kotlinx.html.input
import kotlinx.html.label
import kotlinx.html.p
import kotlinx.html.span
import kotlinx.html.strong

internal fun FlowContent.textField(
    name: String,
    label: String,
    error: String,
    context: PageContext,
    hint: String? = null,
    type: InputType = InputType.text,
    configure: INPUT.() -> Unit = {},
) {
    val messageId = "$name-message"
    div("field") {
        label {
            htmlFor = name
            +label
        }
        input(type = type, name = name) {
            id = name
            required = true
            attributes["aria-describedby"] = messageId
            configure()
        }
        p("message") {
            id = messageId
            hint?.let { span("hint") { +it } }
            span("error") {
                hide()
                icon(Icon.CIRCLE_ALERT, context)
                +error
            }
        }
    }
}

internal fun FlowContent.notice(
    kind: String,
    texts: ErrorTexts,
    context: PageContext,
    failure: String? = null,
    canTryAgain: Boolean = false,
    isHidden: Boolean = false,
    action: FlowContent.() -> Unit = {},
) {
    div("notice $kind") {
        if (isHidden) hide()
        failure?.let {
            attributes["data-failure"] = it
            attributes["tabindex"] = "-1"
            hide()
        }
        icon(if (kind == "info") Icon.INFO else Icon.CIRCLE_ALERT, context)
        div {
            strong { +texts.title }
            p { +texts.explanation }
            if (canTryAgain) {
                button(type = ButtonType.submit, classes = "text-button") {
                    disabled = true
                    +context.texts.tryAgain
                }
            }
            action()
        }
    }
}

internal fun CommonAttributeGroupFacade.hide() {
    attributes["hidden"] = ""
}
