package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.TopBar
import io.github.velosobr.menulabs.app.core.presentation.component.TwoColumns
import io.github.velosobr.menulabs.app.core.presentation.dateAndTimeText
import io.github.velosobr.menulabs.app.core.presentation.isFontLarge
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.order_title
import kotlin.time.Instant
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** @param notices Above the order. */
@Composable
internal fun OrderAlone(order: Order, now: Instant, onBackClick: () -> Unit, onFailure: (StringResource) -> Unit, notices: @Composable () -> Unit) {
    NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None), onBackCompleted = onBackClick)
    Column {
        TopBar(stringResource(Res.string.order_title, order.number.toString()), onBackClick = onBackClick)
        val areNoticesFixed = !isFontLarge()
        if (areNoticesFixed) notices()
        Column(Modifier.verticalScroll(rememberScrollState())) {
            if (!areNoticesFixed) notices()
            val sides = WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
            OrderDetails(order, now, hasNumber = false, onFailure, Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(sides)))
        }
    }
}

// TODO(app-order-detail): add the actions.
@Composable
internal fun OrderDetails(order: Order, now: Instant, hasNumber: Boolean, onFailure: (StringResource) -> Unit, modifier: Modifier = Modifier) {
    TwoColumns(
        modifier = modifier.padding(DesignTokens.space4),
        first = {
            Heading(order, now, hasNumber)
            CustomerSection(order, onFailure)
        },
        second = {
            ItemsSection(order)
            PaymentSection(order)
            LogSection(order)
        },
    )
}

@Composable
private fun Heading(order: Order, now: Instant, hasNumber: Boolean) {
    FlowRow(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2), itemVerticalAlignment = Alignment.CenterVertically) {
            if (hasNumber) Text(order.number.toString(), style = MaterialTheme.typography.headlineLarge)
            StatusTag(order.status)
        }
        Text(
            dateAndTimeText(order.placedAt, now),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
