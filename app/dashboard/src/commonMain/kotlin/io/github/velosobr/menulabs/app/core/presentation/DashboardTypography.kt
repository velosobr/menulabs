package io.github.velosobr.menulabs.app.core.presentation

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.figtree
import io.github.velosobr.menulabs.app.resources.gabarito
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.FontResource
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens as Tokens

@Composable
internal fun dashboardTypography(): Typography {
    val heading = fontFamily(Res.font.gabarito, Tokens.fontWeightSemibold, Tokens.fontWeightBold)
    val body = fontFamily(Res.font.figtree, Tokens.fontWeightRegular, Tokens.fontWeightMedium, Tokens.fontWeightSemibold, Tokens.fontWeightBold)
    return remember(heading, body) {
        Typography(
            headlineLarge = textStyle(heading, Tokens.textDisplaySize, Tokens.textDisplayLine, Tokens.fontWeightBold, spacing = (-0.5).sp),
            headlineMedium = textStyle(heading, Tokens.textHeadlineSize, Tokens.textHeadlineLine, Tokens.fontWeightBold, spacing = (-0.2).sp),
            titleLarge = textStyle(heading, Tokens.textTitleSize, Tokens.textTitleLine, Tokens.fontWeightSemibold),
            titleMedium = textStyle(heading, Tokens.textSubtitleSize, Tokens.textSubtitleLine, Tokens.fontWeightSemibold),
            bodyLarge = textStyle(body, Tokens.textBodySize, Tokens.textBodyLine, Tokens.fontWeightRegular),
            bodyMedium = textStyle(body, Tokens.textSmallSize, Tokens.textSmallLine, Tokens.fontWeightRegular),
            bodySmall = textStyle(body, Tokens.textCaptionSize, Tokens.textCaptionLine, Tokens.fontWeightMedium),
            labelLarge = textStyle(body, Tokens.textLabelSize, Tokens.textLabelLine, Tokens.fontWeightSemibold),
        )
    }
}

@Composable
private fun fontFamily(font: FontResource, vararg weights: FontWeight): FontFamily =
    FontFamily(weights.map { Font(font, it) })

private fun textStyle(family: FontFamily, size: TextUnit, line: TextUnit, weight: FontWeight, spacing: TextUnit = 0.sp) =
    TextStyle(
        fontFamily = family,
        fontSize = size,
        lineHeight = line,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
        fontWeight = weight,
        letterSpacing = spacing,
    )
