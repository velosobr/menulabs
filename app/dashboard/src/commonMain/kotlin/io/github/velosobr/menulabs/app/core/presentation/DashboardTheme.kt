package io.github.velosobr.menulabs.app.core.presentation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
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
    surfaceContainerHigh = Tokens.colorSurfaceFloating,
    inverseSurface = Tokens.colorInverseBackground,
    inverseOnSurface = Tokens.colorInverseText,
    inversePrimary = Tokens.colorInverseAction,
    scrim = Tokens.colorScrim,
    outline = Tokens.colorBorderControl,
    outlineVariant = Tokens.colorBorderDivider,
    error = Tokens.colorErrorText,
    onError = Tokens.colorDangerText,
    errorContainer = Tokens.colorErrorBackground,
    onErrorContainer = Tokens.colorErrorNotice,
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
    surfaceContainerHigh = Tokens.darkColorSurfaceFloating,
    inverseSurface = Tokens.darkColorInverseBackground,
    inverseOnSurface = Tokens.darkColorInverseText,
    inversePrimary = Tokens.darkColorInverseAction,
    scrim = Tokens.darkColorScrim,
    outline = Tokens.darkColorBorderControl,
    outlineVariant = Tokens.darkColorBorderDivider,
    error = Tokens.darkColorErrorText,
    onError = Tokens.darkColorDangerText,
    errorContainer = Tokens.darkColorErrorBackground,
    onErrorContainer = Tokens.darkColorErrorNotice,
)

private val shapes = Shapes(
    small = RoundedCornerShape(Tokens.radiusTag),
    medium = RoundedCornerShape(Tokens.radiusControl),
    large = RoundedCornerShape(Tokens.radiusCard),
)

internal val LocalIsDark = staticCompositionLocalOf { false }

@Composable
fun DashboardTheme(isDark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalIsDark provides isDark, LocalNoticeColors provides if (isDark) darkNoticeColors else lightNoticeColors) {
        MaterialTheme(if (isDark) darkColors else lightColors, shapes, dashboardTypography(), content)
    }
}
