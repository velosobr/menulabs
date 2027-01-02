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
import kotlinx.html.option
import kotlinx.html.p
import kotlinx.html.select
import kotlinx.html.span
import kotlinx.html.strong

internal fun FlowContent.textField(
    name: String,
    label: String,
    error: String?,
    context: PageContext,
    hint: String? = null,
    type: InputType = InputType.text,
    configure: INPUT.() -> Unit = {},
) {
    field(name, label, error, context, hint) {
        input(type = type, name = name) {
            id = name
            required = error != null
            attributes["aria-describedby"] = messageIdOf(name)
            configure()
        }
    }
}

internal fun FlowContent.selectField(
    name: String,
    label: String,
    error: String,
    placeholder: String,
    options: Map<String, String>,
    context: PageContext,
) {
    field(name, label, error, context, hint = "") {
        span("select") {
            select {
                id = name
                this.name = name
                required = true
                attributes["aria-describedby"] = messageIdOf(name)
                option {
                    value = ""
                    +placeholder
                }
                options.forEach { (id, text) ->
                    option {
                        value = id
                        +text
                    }
                }
            }
            icon(Icon.CHEVRON_DOWN, context)
        }
    }
}

private fun messageIdOf(field: String) = "$field-message"

private fun FlowContent.field(name: String, label: String, error: String?, context: PageContext, hint: String?, control: FlowContent.() -> Unit) {
    div("field") {
        id = "$name-field"
        label {
            htmlFor = name
            +label
        }
        control()
        p("message") {
            id = messageIdOf(name)
            hint?.let { span("hint") { +it } }
            error?.let {
                span("error") {
                    hide()
                    icon(Icon.CIRCLE_ALERT, context)
                    span { +it }
                }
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
            id = "failure-$it"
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
