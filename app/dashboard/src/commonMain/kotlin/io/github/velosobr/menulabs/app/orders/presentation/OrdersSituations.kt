package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.formatTimeOfDay
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.circle_alert
import io.github.velosobr.menulabs.app.resources.cloud_off
import io.github.velosobr.menulabs.app.resources.loading
import io.github.velosobr.menulabs.app.resources.orders_disconnected
import io.github.velosobr.menulabs.app.resources.orders_disconnected_text
import io.github.velosobr.menulabs.app.resources.orders_empty
import io.github.velosobr.menulabs.app.resources.orders_empty_text
import io.github.velosobr.menulabs.app.resources.orders_failed
import io.github.velosobr.menulabs.app.resources.receipt_text
import io.github.velosobr.menulabs.app.resources.try_again
import kotlin.time.Instant
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DisconnectedNotice(since: Instant, modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        modifier = modifier.padding(top = DesignTokens.space1, bottom = DesignTokens.space3),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.space3),
            modifier = Modifier
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
                .padding(horizontal = DesignTokens.space4, vertical = DesignTokens.space3),
        ) {
            Icon(painterResource(Res.drawable.circle_alert), contentDescription = null, Modifier.size(20.dp))
            Column {
                Text(stringResource(Res.string.orders_disconnected, formatTimeOfDay(since)), style = MaterialTheme.typography.labelLarge)
                Text(stringResource(Res.string.orders_disconnected_text), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
internal fun OrdersEmpty() {
    Situation(Res.drawable.receipt_text, Res.string.orders_empty, Res.string.orders_empty_text)
}

@Composable
internal fun OrdersFailure(error: ApiError, onRetryClick: () -> Unit) {
    Situation(Res.drawable.cloud_off, Res.string.orders_failed, error.ordersMessage) {
        Button(onClick = onRetryClick, modifier = Modifier.heightIn(min = DesignTokens.sizeControl)) {
            Text(stringResource(Res.string.try_again))
        }
    }
}

@Composable
private fun Situation(icon: DrawableResource, title: StringResource, text: StringResource, action: @Composable () -> Unit = {}) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DesignTokens.space3, Alignment.CenterVertically),
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(DesignTokens.space6),
    ) {
        val colors = MaterialTheme.colorScheme
        Box(Modifier.size(72.dp).background(colors.primaryContainer, CircleShape), contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), contentDescription = null, Modifier.size(28.dp), tint = colors.primary)
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DesignTokens.space3),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            Text(stringResource(title), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text(stringResource(text), Modifier.widthIn(max = 320.dp), color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        action()
    }
}

@Composable
internal fun OrdersLoading(modifier: Modifier = Modifier) {
    val description = stringResource(Res.string.loading)
    Column(
        verticalArrangement = Arrangement.spacedBy(DesignTokens.space3),
        modifier = modifier.padding(top = DesignTokens.space1).semantics { contentDescription = description },
    ) {
        repeat(3) {
            Surface(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(DesignTokens.space4), Arrangement.spacedBy(DesignTokens.space3)) {
                    listOf(0.4f, 0.75f, 0.6f).forEach { width -> Placeholder(Modifier.fillMaxWidth(width).height(12.dp)) }
                    Placeholder(Modifier.fillMaxWidth().height(DesignTokens.sizeControl))
                }
            }
        }
    }
}

@Composable
private fun Placeholder(modifier: Modifier) {
    Spacer(modifier.background(MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(DesignTokens.radiusTag)))
}
