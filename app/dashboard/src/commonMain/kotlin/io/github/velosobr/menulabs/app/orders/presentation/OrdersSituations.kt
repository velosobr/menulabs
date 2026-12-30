package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.ActionButton
import io.github.velosobr.menulabs.app.core.presentation.component.Notice
import io.github.velosobr.menulabs.app.core.presentation.component.NoticeStyle
import io.github.velosobr.menulabs.app.core.presentation.component.Situation
import io.github.velosobr.menulabs.app.core.presentation.formatTimeOfDay
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.cloud_off
import io.github.velosobr.menulabs.app.resources.orders_disconnected
import io.github.velosobr.menulabs.app.resources.orders_disconnected_text
import io.github.velosobr.menulabs.app.resources.orders_empty
import io.github.velosobr.menulabs.app.resources.orders_empty_text
import io.github.velosobr.menulabs.app.resources.orders_failed
import io.github.velosobr.menulabs.app.resources.receipt_text
import io.github.velosobr.menulabs.app.resources.try_again
import kotlin.time.Instant
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DisconnectedNotice(since: Instant, modifier: Modifier = Modifier) {
    Notice(
        title = stringResource(Res.string.orders_disconnected, formatTimeOfDay(since)),
        text = stringResource(Res.string.orders_disconnected_text),
        style = NoticeStyle.ERROR,
        modifier = modifier.padding(top = DesignTokens.space1, bottom = DesignTokens.space3),
    )
}

@Composable
internal fun OrdersEmpty() {
    Situation(
        title = stringResource(Res.string.orders_empty),
        text = stringResource(Res.string.orders_empty_text),
        icon = Res.drawable.receipt_text,
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    )
}

@Composable
internal fun OrdersFailure(error: ApiError, onRetryClick: () -> Unit) {
    Situation(
        title = stringResource(Res.string.orders_failed),
        text = stringResource(error.ordersMessage),
        icon = Res.drawable.cloud_off,
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    ) {
        ActionButton(stringResource(Res.string.try_again), onRetryClick)
    }
}
