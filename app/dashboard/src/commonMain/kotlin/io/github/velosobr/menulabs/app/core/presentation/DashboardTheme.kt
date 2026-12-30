package io.github.velosobr.menulabs.app.core.presentation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens as Tokens

private val lightColors = lightColorScheme(
    primary = Tokens.colorActionBackground,
    onPrimary = Tokens.colorActionText,
    primaryContainer = Tokens.colorSelectedBackground,
    onPrimaryContainer = Tokens.colorSelectedText,
    tertiaryContainer = Tokens.colorAttentionBackground,
    onTertiaryContainer = Tokens.colorAttentionText,
    background = Tokens.colorSurfaceBase,
    onBackground = Tokens.colorTextPrimary,
    surface = Tokens.colorSurfaceRaised,
    onSurface = Tokens.colorTextPrimary,
    onSurfaceVariant = Tokens.colorTextSecondary,
    surfaceContainer = Tokens.colorSurfaceSunken,
    outline = Tokens.colorBorderControl,
    outlineVariant = Tokens.colorBorderDivider,
    error = Tokens.colorErrorText,
    errorContainer = Tokens.colorErrorBackground,
    onErrorContainer = Tokens.colorErrorText,
)

private val darkColors = darkColorScheme(
    primary = Tokens.darkColorActionBackground,
    onPrimary = Tokens.darkColorActionText,
    primaryContainer = Tokens.darkColorSelectedBackground,
    onPrimaryContainer = Tokens.darkColorSelectedText,
    tertiaryContainer = Tokens.darkColorAttentionBackground,
    onTertiaryContainer = Tokens.darkColorAttentionText,
    background = Tokens.darkColorSurfaceBase,
    onBackground = Tokens.darkColorTextPrimary,
    surface = Tokens.darkColorSurfaceRaised,
    onSurface = Tokens.darkColorTextPrimary,
    onSurfaceVariant = Tokens.darkColorTextSecondary,
    surfaceContainer = Tokens.darkColorSurfaceSunken,
    outline = Tokens.darkColorBorderControl,
    outlineVariant = Tokens.darkColorBorderDivider,
    error = Tokens.darkColorErrorText,
    errorContainer = Tokens.darkColorErrorBackground,
    onErrorContainer = Tokens.darkColorErrorText,
)

private val typography = Typography(
    headlineLarge = textStyle(Tokens.textDisplaySize, Tokens.textDisplayLine, Tokens.fontWeightBold),
    headlineMedium = textStyle(Tokens.textHeadlineSize, Tokens.textHeadlineLine, Tokens.fontWeightBold),
    titleLarge = textStyle(Tokens.textTitleSize, Tokens.textTitleLine, Tokens.fontWeightBold),
    titleMedium = textStyle(Tokens.textSubtitleSize, Tokens.textSubtitleLine, Tokens.fontWeightSemibold),
    bodyLarge = textStyle(Tokens.textBodySize, Tokens.textBodyLine, Tokens.fontWeightRegular),
    bodyMedium = textStyle(Tokens.textSmallSize, Tokens.textSmallLine, Tokens.fontWeightRegular),
    bodySmall = textStyle(Tokens.textCaptionSize, Tokens.textCaptionLine, Tokens.fontWeightRegular),
    labelLarge = textStyle(Tokens.textLabelSize, Tokens.textLabelLine, Tokens.fontWeightSemibold),
)

private val shapes = Shapes(
    small = RoundedCornerShape(Tokens.radiusTag),
    medium = RoundedCornerShape(Tokens.radiusControl),
    large = RoundedCornerShape(Tokens.radiusCard),
)

private fun textStyle(size: TextUnit, line: TextUnit, weight: FontWeight) =
    TextStyle(fontSize = size, lineHeight = line, fontWeight = weight)

@Composable
fun DashboardTheme(content: @Composable () -> Unit) {
    MaterialTheme(if (isSystemInDarkTheme()) darkColors else lightColors, shapes, typography, content)
}
