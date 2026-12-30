package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.component.support.focusRing
import io.github.velosobr.menulabs.app.core.presentation.noticeColors
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.circle_check
import io.github.velosobr.menulabs.app.resources.circle_pause
import io.github.velosobr.menulabs.app.resources.clock
import io.github.velosobr.menulabs.app.resources.store_closed
import io.github.velosobr.menulabs.app.resources.store_open
import io.github.velosobr.menulabs.app.resources.store_paused
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

enum class StoreStatus(internal val text: StringResource, internal val icon: DrawableResource) {
    OPEN(Res.string.store_open, Res.drawable.circle_check),
    PAUSED(Res.string.store_paused, Res.drawable.circle_pause),
    CLOSED(Res.string.store_closed, Res.drawable.clock),
}

@Composable
fun StoreStatusButton(status: StoreStatus, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interactions = remember { MutableInteractionSource() }
    val colors = MaterialTheme.noticeColors
    val (container, content) = if (status == StoreStatus.OPEN) colors.success to colors.onSuccess else colors.warning to colors.onWarning
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .focusRing(interactions, CircleShape)
            .clip(CircleShape)
            .background(container)
            .clickable(interactions, ripple(), role = Role.Button, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 14.dp),
    ) {
        Icon(painterResource(status.icon), contentDescription = null, Modifier.size(18.dp), tint = content)
        Text(stringResource(status.text), color = content, style = MaterialTheme.typography.labelLarge)
    }
}
