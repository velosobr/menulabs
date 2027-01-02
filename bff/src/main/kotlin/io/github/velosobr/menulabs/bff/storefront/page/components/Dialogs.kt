package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.DialogTexts
import kotlinx.html.ButtonType
import kotlinx.html.FlowContent
import kotlinx.html.button
import kotlinx.html.dialog
import kotlinx.html.div
import kotlinx.html.h2
import kotlinx.html.id
import kotlinx.html.p

/** The script opens it with `ask`. The first button, which changes nothing, has the focus. */
internal fun FlowContent.dialogTemplate(name: String, texts: DialogTexts) = template("$name-template") {
    dialog("dialog") {
        attributes["aria-labelledby"] = "$name-title"
        h2 {
            id = "$name-title"
            +texts.title
        }
        p { +texts.explanation }
        div("dialog-actions") {
            button(type = ButtonType.button, classes = "text-button") {
                value = "stay"
                +texts.stay
            }
            button(type = ButtonType.button, classes = "button") {
                value = "go"
                +texts.goOn
            }
        }
    }
}
