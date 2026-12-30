package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.storefront.page.CupDrawing
import io.github.velosobr.menulabs.bff.storefront.page.ToppingDrawing
import io.github.velosobr.menulabs.bff.storefront.page.ToppingShape
import kotlinx.html.FlowContent
import kotlinx.html.HTMLTag
import kotlinx.html.TagConsumer
import kotlinx.html.div
import kotlinx.html.svg
import kotlinx.html.visit

private const val PLASTIC = "#cdb7dc"

internal fun FlowContent.cup(drawing: CupDrawing) {
    div("visual") {
        svg("cup") {
            attributes["viewBox"] = "0 0 240 244"
            attributes["aria-hidden"] = "true"
            consumer.shape(
                "path",
                "d" to "M52 70H188L172 222Q171 232 161 232H79Q69 232 68 222Z",
                "fill" to "#ffffffb3",
                "stroke" to PLASTIC,
                "stroke-width" to "3",
            )
            consumer.shape(
                "path",
                "d" to "M54 80Q88 70 120 80T186 80L171 222Q170 228 161 228H79Q70 228 69 222Z",
                "fill" to drawing.baseColor,
            )
            drawing.toppings.entries.sortedBy { it.value.shape }.forEach { (optionId, topping) -> consumer.topping(optionId, topping) }
            consumer.shape("path", "d" to "M48 70H192", "stroke" to PLASTIC, "stroke-width" to "8", "stroke-linecap" to "round")
        }
    }
}

private fun TagConsumer<*>.topping(optionId: String, topping: ToppingDrawing) {
    val color = if (topping.shape == ToppingShape.SAUCE) "stroke" else "fill"
    shape("g", "data-option" to optionId, color to topping.color, "hidden" to "") { pieces(topping.shape) }
}

private fun TagConsumer<*>.pieces(shape: ToppingShape) = when (shape) {
    ToppingShape.SLICE -> listOf(82 to 70, 116 to 62, 152 to 68).forEach { (x, y) ->
        shape(
            "ellipse",
            "cx" to "$x",
            "cy" to "$y",
            "rx" to "17",
            "ry" to "10",
            "stroke" to "#000",
            "stroke-opacity" to ".15",
            "stroke-width" to "2",
        )
    }
    ToppingShape.BERRY -> listOf("M92 40q14-10 22 4-6 16-14 20-12-8-8-24Z", "M136 36q15-8 21 6-8 16-16 18-10-9-5-24Z").forEach {
        shape("path", "d" to it)
    }
    ToppingShape.GRAIN -> listOf(66 to 58, 100 to 76, 132 to 76, 168 to 58, 118 to 44, 76 to 48, 160 to 48, 146 to 80).forEach { (x, y) ->
        shape("rect", "x" to "$x", "y" to "$y", "width" to "9", "height" to "7", "rx" to "3")
    }
    ToppingShape.SAUCE ->
        shape("path", "d" to "M70 66C86 50 98 82 114 60S146 80 170 54", "fill" to "none", "stroke-width" to "7", "stroke-linecap" to "round")
    ToppingShape.POWDER -> powder.forEach { (x, y) -> shape("circle", "cx" to "$x", "cy" to "$y", "r" to "2.5") }
}

private val powder = listOf(
    74 to 62, 84 to 56, 94 to 64, 90 to 74, 104 to 52, 110 to 68, 122 to 54,
    128 to 66, 138 to 58, 142 to 72, 150 to 52, 158 to 62, 166 to 70, 172 to 64,
)

private fun TagConsumer<*>.shape(name: String, vararg attributes: Pair<String, String>, content: () -> Unit = {}) =
    SvgTag(name, attributes.toMap(), this).visit { content() }

private class SvgTag(name: String, attributes: Map<String, String>, consumer: TagConsumer<*>) :
    HTMLTag(name, consumer, attributes, inlineTag = true, emptyTag = false)
