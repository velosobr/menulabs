package io.github.velosobr.menulabs.app.orders.presentation

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.support.focusRing
import io.github.velosobr.menulabs.app.orders.domain.Order
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.bell_ring
import io.github.velosobr.menulabs.app.resources.orders_new
import io.github.velosobr.menulabs.app.resources.orders_new_many
import io.github.velosobr.menulabs.app.resources.orders_new_many_text
import io.github.velosobr.menulabs.app.resources.orders_new_text
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** @param waitingOrders From the one that waits the longest, which the touch opens. */
@Composable
internal fun NewOrderNotice(waitingOrders: List<Order>, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val number = waitingOrders.first().number.toString()
    val isSingle = waitingOrders.size == 1
    val interactions = remember { MutableInteractionSource() }
    val shape = MaterialTheme.shapes.medium
    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        interactionSource = interactions,
        modifier = modifier
            .padding(top = DesignTokens.space1, bottom = DesignTokens.space3)
            .fillMaxWidth()
            .focusRing(interactions, shape)
            .semantics {
                role = Role.Button
                liveRegion = LiveRegionMode.Assertive
            },
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.heightIn(min = 64.dp).padding(horizontal = DesignTokens.space4, vertical = DesignTokens.space3),
        ) {
            Icon(painterResource(Res.drawable.bell_ring), contentDescription = null, Modifier.size(24.dp))
            Column {
                Text(
                    if (isSingle) stringResource(Res.string.orders_new, number) else stringResource(Res.string.orders_new_many, waitingOrders.size),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    if (isSingle) stringResource(Res.string.orders_new_text) else stringResource(Res.string.orders_new_many_text, number),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
