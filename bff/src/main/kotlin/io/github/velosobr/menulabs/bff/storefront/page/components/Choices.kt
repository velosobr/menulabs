package io.github.velosobr.menulabs.bff.storefront.page.components

import kotlinx.html.FlowContent
import kotlinx.html.INPUT
import kotlinx.html.InputType
import kotlinx.html.div
import kotlinx.html.fieldSet
import kotlinx.html.input
import kotlinx.html.label
import kotlinx.html.legend
import kotlinx.html.p
import kotlinx.html.small
import kotlinx.html.span

internal fun FlowContent.choiceGroup(
    name: String,
    rule: String,
    groupId: String? = null,
    ofMaximum: String? = null,
    choices: FlowContent.() -> Unit,
) {
    fieldSet("group") {
        groupId?.let { attributes["data-group"] = it }
        legend { +name }
        p("rule") { +rule }
        ofMaximum?.let {
            p("tag") {
                span("count") { +"0" }
                +" $it"
            }
        }
        div("options") { choices() }
    }
}

internal fun FlowContent.choice(
    type: InputType,
    group: String,
    id: String,
    name: String,
    price: String,
    configure: INPUT.() -> Unit,
) {
    label("option") {
        span { +name }
        +" "
        small { +price }
        input(type = type, name = group) {
            value = id
            configure()
        }
    }
}
