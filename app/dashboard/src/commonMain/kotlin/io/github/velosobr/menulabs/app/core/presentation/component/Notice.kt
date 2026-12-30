package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.support.InlineAction
import io.github.velosobr.menulabs.app.core.presentation.noticeColors
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.circle_alert
import io.github.velosobr.menulabs.app.resources.circle_check
import io.github.velosobr.menulabs.app.resources.info
import org.jetbrains.compose.resources.painterResource

enum class NoticeStyle { INFO, SUCCESS, WARNING, ERROR }

/** Stays on the screen while the situation lasts. */
@Composable
fun Notice(
    title: String,
    text: String,
    style: NoticeStyle,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: () -> Unit = {},
) {
    val colors = MaterialTheme.noticeColors
    val (container, content) = when (style) {
        NoticeStyle.INFO -> colors.info to colors.onInfo
        NoticeStyle.SUCCESS -> colors.success to colors.onSuccess
        NoticeStyle.WARNING -> colors.warning to colors.onWarning
        NoticeStyle.ERROR -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }
    val icon = when (style) {
        NoticeStyle.INFO -> Res.drawable.info
        NoticeStyle.SUCCESS -> Res.drawable.circle_check
        NoticeStyle.WARNING, NoticeStyle.ERROR -> Res.drawable.circle_alert
    }
    Surface(shape = MaterialTheme.shapes.medium, color = container, contentColor = content, modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.space3),
            modifier = Modifier.padding(horizontal = DesignTokens.space4, vertical = DesignTokens.space3),
        ) {
            Icon(painterResource(icon), contentDescription = null, Modifier.size(20.dp))
            Column {
                Column(Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
                    Text(title, style = MaterialTheme.typography.labelLarge)
                    Text(text, style = MaterialTheme.typography.bodyMedium)
                }
                actionText?.let { InlineAction(it, onActionClick, content, isUnderlined = true) }
            }
        }
    }
}
