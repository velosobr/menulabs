package io.github.velosobr.menulabs.app.core.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val LARGE_FONT_SCALE = 1.5f
internal val wideWidth = 700.dp

/** A larger font leaves room for fewer letters, as a narrower window does. */
@Composable
internal fun Dp.forFontScale(): Dp = this / LocalDensity.current.fontScale.coerceAtLeast(1f)

@Composable
internal fun Dp.withFontScale(): Dp = this * LocalDensity.current.fontScale.coerceAtLeast(1f)

@Composable
internal fun isWindowWide(): Boolean {
    val width = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    return width.forFontScale() >= wideWidth
}

@Composable
internal fun isFontLarge(): Boolean = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
