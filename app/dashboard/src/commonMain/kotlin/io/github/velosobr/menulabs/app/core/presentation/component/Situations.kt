package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.loading
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Takes the place of the content when there is nothing to show, or when it could not be opened. The caller makes it scroll. */
@Composable
fun Situation(
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    icon: DrawableResource? = null,
    action: @Composable () -> Unit = {},
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DesignTokens.space3, Alignment.CenterVertically),
        modifier = modifier.fillMaxWidth().padding(horizontal = DesignTokens.space5, vertical = DesignTokens.space6),
    ) {
        val colors = MaterialTheme.colorScheme
        icon?.let {
            Box(Modifier.size(72.dp).background(colors.primaryContainer, CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(it), contentDescription = null, Modifier.size(28.dp), tint = colors.primary)
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DesignTokens.space3),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text(text, Modifier.widthIn(max = 320.dp), color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        action()
    }
}

@Composable
fun LoadingCards(modifier: Modifier = Modifier, count: Int = 3) {
    val description = stringResource(Res.string.loading)
    Column(modifier.semantics { contentDescription = description }, Arrangement.spacedBy(DesignTokens.space3)) {
        repeat(count) {
            Surface(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(DesignTokens.space4), Arrangement.spacedBy(DesignTokens.space3)) {
                    listOf(0.4f, 0.75f, 0.6f).forEach { Placeholder(it, 12.dp) }
                    Placeholder(1f, DesignTokens.sizeControl)
                }
            }
        }
    }
}

@Composable
private fun Placeholder(fraction: Float, height: Dp) {
    Spacer(Modifier.fillMaxWidth(fraction).height(height).background(MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small))
}
