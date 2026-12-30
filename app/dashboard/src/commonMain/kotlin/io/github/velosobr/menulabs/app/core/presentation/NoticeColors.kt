package io.github.velosobr.menulabs.app.core.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens as Tokens

@Immutable
data class NoticeColors(
    val success: Color,
    val onSuccess: Color,
    val warning: Color,
    val onWarning: Color,
    val info: Color,
    val onInfo: Color,
)

val MaterialTheme.noticeColors: NoticeColors
    @Composable get() = LocalNoticeColors.current

internal val lightNoticeColors = NoticeColors(
    success = Tokens.colorSuccessBackground,
    onSuccess = Tokens.colorSuccessText,
    warning = Tokens.colorWarningBackground,
    onWarning = Tokens.colorWarningText,
    info = Tokens.colorInfoBackground,
    onInfo = Tokens.colorInfoText,
)

internal val darkNoticeColors = NoticeColors(
    success = Tokens.darkColorSuccessBackground,
    onSuccess = Tokens.darkColorSuccessText,
    warning = Tokens.darkColorWarningBackground,
    onWarning = Tokens.darkColorWarningText,
    info = Tokens.darkColorInfoBackground,
    onInfo = Tokens.darkColorInfoText,
)

internal val LocalNoticeColors = staticCompositionLocalOf { lightNoticeColors }
