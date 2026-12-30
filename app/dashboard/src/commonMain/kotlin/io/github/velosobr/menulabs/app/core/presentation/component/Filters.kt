package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.support.focusRing
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun FilterRow(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2),
        modifier = modifier.horizontalScroll(rememberScrollState()).selectableGroup(),
    ) {
        options.forEachIndexed { index, text -> Filter(text, index == selected, onSelect = { onSelect(index) }) }
    }
}

@Composable
private fun Filter(text: String, isSelected: Boolean, onSelect: () -> Unit) {
    val interactions = remember { MutableInteractionSource() }
    val colors = MaterialTheme.colorScheme
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .focusRing(interactions, CircleShape)
            .clip(CircleShape)
            .background(if (isSelected) colors.primary else colors.surfaceContainer)
            .selectable(isSelected, interactions, ripple(), role = Role.RadioButton, onClick = onSelect)
            .heightIn(min = 44.dp)
            .padding(horizontal = 18.dp),
    ) {
        Text(text, color = if (isSelected) colors.onPrimary else colors.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
    }
}

data class Segment(val text: String, val icon: DrawableResource)

/** Two or three choices that change what the screen asks. */
@Composable
fun SegmentedRow(segments: List<Segment>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(DesignTokens.space1),
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, CircleShape)
            .padding(DesignTokens.space1)
            .selectableGroup(),
    ) {
        segments.forEachIndexed { index, segment -> SegmentButton(segment, index == selected, { onSelect(index) }, Modifier.weight(1f)) }
    }
}

@Composable
private fun SegmentButton(segment: Segment, isSelected: Boolean, onSelect: () -> Unit, modifier: Modifier) {
    val interactions = remember { MutableInteractionSource() }
    val colors = MaterialTheme.colorScheme
    val content = if (isSelected) colors.onPrimaryContainer else colors.onSurface
    Row(
        horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .focusRing(interactions, CircleShape)
            .clip(CircleShape)
            .background(if (isSelected) colors.primaryContainer else colors.surfaceContainer)
            .selectable(isSelected, interactions, ripple(), role = Role.RadioButton, onClick = onSelect)
            .heightIn(min = DesignTokens.sizeTouch)
            .padding(horizontal = DesignTokens.space2),
    ) {
        Icon(painterResource(segment.icon), contentDescription = null, Modifier.size(18.dp), tint = content)
        Text(segment.text, color = content, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}
