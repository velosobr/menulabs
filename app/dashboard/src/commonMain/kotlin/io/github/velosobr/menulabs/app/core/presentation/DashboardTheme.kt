package io.github.velosobr.menulabs.app.core.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens as Tokens

private val colors = lightColorScheme(
    primary = Tokens.colorActionBackground,
    onPrimary = Tokens.colorActionText,
    background = Tokens.colorSurfaceBase,
    onBackground = Tokens.colorTextPrimary,
    surface = Tokens.colorSurfaceRaised,
    onSurface = Tokens.colorTextPrimary,
    onSurfaceVariant = Tokens.colorTextSecondary,
    outline = Tokens.colorBorderControl,
    outlineVariant = Tokens.colorBorderDivider,
    error = Tokens.colorErrorText,
    errorContainer = Tokens.colorErrorBackground,
)

private val typography = Typography(
    headlineLarge = textStyle(Tokens.textDisplaySize, Tokens.textDisplayLine, Tokens.fontWeightBold),
    titleLarge = textStyle(Tokens.textTitleSize, Tokens.textTitleLine, Tokens.fontWeightBold),
    titleMedium = textStyle(Tokens.textSubtitleSize, Tokens.textSubtitleLine, Tokens.fontWeightSemibold),
    bodyLarge = textStyle(Tokens.textBodySize, Tokens.textBodyLine, Tokens.fontWeightRegular),
    bodySmall = textStyle(Tokens.textCaptionSize, Tokens.textCaptionLine, Tokens.fontWeightRegular),
    labelLarge = textStyle(Tokens.textBodySize, Tokens.textBodyLine, Tokens.fontWeightSemibold),
)

private val shapes = Shapes(
    small = RoundedCornerShape(Tokens.radiusTag),
    medium = RoundedCornerShape(Tokens.radiusControl),
)

private fun textStyle(size: TextUnit, line: TextUnit, weight: FontWeight) =
    TextStyle(fontSize = size, lineHeight = line, fontWeight = weight)

@Composable
fun DashboardTheme(content: @Composable () -> Unit) {
    MaterialTheme(colors, shapes, typography, content)
}
