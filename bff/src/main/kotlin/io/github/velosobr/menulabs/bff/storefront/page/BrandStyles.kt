package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.shared.RgbColor
import io.github.velosobr.menulabs.shared.button
import io.github.velosobr.menulabs.shared.buttonBorderOn
import io.github.velosobr.menulabs.shared.defaultBrandColor
import io.github.velosobr.menulabs.shared.selectedBackground
import io.github.velosobr.menulabs.shared.textOn
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper

@Component
class BrandStyles(@Value("classpath:/storefront/menulabs.tokens.json") tokens: Resource, jsonMapper: JsonMapper) {

    private val pageSurfaces: List<RgbColor> = tokens.inputStream.use(jsonMapper::readTree)["color"]["surface"].values()
        .filter { it.has("\$value") }
        .map { surface -> checkNotNull(RgbColor.parse(surface["\$value"]["hex"].asString())) }

    init {
        check(pageSurfaces.isNotEmpty()) { "The tokens have no page surface" }
    }

    fun cssOf(brandColor: String?): String {
        val color = brandColor?.let(RgbColor::parse) ?: defaultBrandColor
        val button = color.button()
        val soft = color.selectedBackground()
        val variables = mapOf(
            "color" to button.background,
            "on-color" to button.text,
            "pressed" to button.pressedBackground,
            "border" to (color.buttonBorderOn(pageSurfaces) ?: color),
            "soft" to soft,
            "text" to color.textOn(pageSurfaces + soft),
        )
        return variables.entries.joinToString("", prefix = ":root{", postfix = "}") { (name, value) -> "--store-$name:${value.hex};" }
    }
}
