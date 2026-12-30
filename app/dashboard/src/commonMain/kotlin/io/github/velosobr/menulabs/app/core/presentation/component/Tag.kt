package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.noticeColors

enum class TagStyle { NEUTRAL, ATTENTION, POSITIVE }

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, style: TagStyle = TagStyle.NEUTRAL) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (style) {
        TagStyle.NEUTRAL -> colors.surfaceContainer to colors.onSurface
        TagStyle.ATTENTION -> colors.tertiaryContainer to colors.onTertiaryContainer
        TagStyle.POSITIVE -> MaterialTheme.noticeColors.success to MaterialTheme.noticeColors.onSuccess
    }
    Surface(shape = CircleShape, color = container, contentColor = content, modifier = modifier) {
        Text(text, Modifier.padding(horizontal = 10.dp, vertical = DesignTokens.space1), style = MaterialTheme.typography.bodySmall)
    }
}
