package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.support.InlineAction
import io.github.velosobr.menulabs.app.core.presentation.isFontLarge

@Composable
fun QuickNoticeHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(state, modifier) { data ->
        QuickNotice(
            text = data.visuals.message,
            modifier = Modifier.padding(DesignTokens.space4),
            actionText = data.visuals.actionLabel,
            onActionClick = data::performAction,
        )
    }
}

/** Says that something happened, and leaves by itself. */
@Composable
fun QuickNotice(text: String, modifier: Modifier = Modifier, actionText: String? = null, onActionClick: () -> Unit = {}) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.small,
        color = colors.inverseSurface,
        contentColor = colors.inverseOnSurface,
        shadowElevation = 6.dp,
        modifier = modifier.widthIn(max = 440.dp).fillMaxWidth(),
    ) {
        val size = Modifier.heightIn(min = DesignTokens.sizeTouch).padding(horizontal = DesignTokens.space4, vertical = DesignTokens.space1)
        val action = @Composable { actionText?.let { InlineAction(it, onActionClick, colors.inversePrimary) } }
        if (isFontLarge()) {
            Column(size, Arrangement.Center) {
                Text(text, style = MaterialTheme.typography.bodyMedium)
                action()
            }
        } else {
            Row(size, Arrangement.spacedBy(DesignTokens.space3), Alignment.CenterVertically) {
                Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                action()
            }
        }
    }
}
