package io.github.velosobr.menulabs.shared

import io.github.velosobr.menulabs.shared.DomainErrorCode.BRAND_COLOR_INVALID
import kotlin.math.pow

private const val MIN_TEXT_CONTRAST = 4.5
private const val MIN_COMPONENT_CONTRAST = 3.0
private const val PRESSED_PERCENT = 12
private const val SELECTED_PERCENT = 8

private val white = RgbColor(255, 255, 255)
private val black = RgbColor(0, 0, 0)
private val hexColor = Regex("#[0-9A-Fa-f]{6}")
private val wordSeparator = Regex("\\s+")

public val defaultBrandColor: RgbColor = RgbColor(0x17, 0x20, 0x2A)

public enum class ColorTheme { LIGHT, DARK }

public class RgbColor internal constructor(private val red: Int, private val green: Int, private val blue: Int) {

    public val hex: String
        get() = channels.joinToString("", prefix = "#") { it.toString(16).padStart(2, '0') }.uppercase()

    private val channels: List<Int> get() = listOf(red, green, blue)

    private val luminance: Double
        get() {
            val (linearRed, linearGreen, linearBlue) = channels.map { channel ->
                val value = channel / 255.0
                if (value <= 0.04045) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)
            }
            return 0.2126 * linearRed + 0.7152 * linearGreen + 0.0722 * linearBlue
        }

    internal fun mixedWith(target: RgbColor, percent: Int): RgbColor {
        val (mixedRed, mixedGreen, mixedBlue) = channels.zip(target.channels) { from, to ->
            (from * (100 - percent) + to * percent + 50) / 100
        }
        return RgbColor(mixedRed, mixedGreen, mixedBlue)
    }

    internal fun contrastWith(other: RgbColor): Double =
        (maxOf(luminance, other.luminance) + 0.05) / (minOf(luminance, other.luminance) + 0.05)

    internal fun reaches(contrast: Double, surfaces: List<RgbColor>): Boolean = surfaces.all { contrastWith(it) >= contrast }

    public companion object {

        public fun parse(hex: String): RgbColor? {
            if (!hexColor.matches(hex)) return null
            val (red, green, blue) = hex.drop(1).chunked(2).map { it.toInt(16) }
            return RgbColor(red, green, blue)
        }
    }
}

public data class ButtonColors(val background: RgbColor, val text: RgbColor, val pressedBackground: RgbColor)

public fun parseBrandColor(value: String?): Validated<RgbColor> {
    val color = if (value == null) defaultBrandColor else RgbColor.parse(value)
    return color?.let { Validated.Valid(it) }
        ?: Validated.Invalid(listOf(DomainError(BRAND_COLOR_INVALID, "brandColor")))
}

public fun RgbColor.button(): ButtonColors {
    val (text, pressedTarget) = if (contrastWith(white) >= MIN_TEXT_CONTRAST) white to black else black to white
    return ButtonColors(background = this, text = text, pressedBackground = mixedWith(pressedTarget, PRESSED_PERCENT))
}

public fun RgbColor.selectedBackground(): RgbColor = white.mixedWith(this, SELECTED_PERCENT)

public fun RgbColor.textOn(surfaces: List<RgbColor>, theme: ColorTheme = ColorTheme.LIGHT): RgbColor =
    closestThatReaches(MIN_TEXT_CONTRAST, surfaces, theme)

public fun RgbColor.buttonBorderOn(surfaces: List<RgbColor>, theme: ColorTheme = ColorTheme.LIGHT): RgbColor? =
    if (reaches(MIN_COMPONENT_CONTRAST, surfaces)) null else closestThatReaches(MIN_COMPONENT_CONTRAST, surfaces, theme)

public fun monogramOf(storeName: String): String? {
    val initials = storeName.split(wordSeparator).mapNotNull { word -> word.firstOrNull(Char::isLetterOrDigit) }
    return when (initials.size) {
        0 -> null
        1 -> initials.single().uppercase()
        else -> initials.first().uppercase() + initials.last().uppercase()
    }
}

private fun RgbColor.closestThatReaches(contrast: Double, surfaces: List<RgbColor>, theme: ColorTheme): RgbColor {
    val target = if (theme == ColorTheme.LIGHT) black else white
    return (0..100).asSequence().map { mixedWith(target, it) }.firstOrNull { it.reaches(contrast, surfaces) } ?: target
}
