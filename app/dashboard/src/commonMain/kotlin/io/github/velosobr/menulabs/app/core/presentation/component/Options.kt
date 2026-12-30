package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.support.focusRing

/** One choice of many. The caller groups the options with `Modifier.selectableGroup()`. */
@Composable
fun RadioOption(text: String, isSelected: Boolean, onSelect: () -> Unit, modifier: Modifier = Modifier, detail: String? = null) {
    val interactions = remember { MutableInteractionSource() }
    OptionRow(
        text = text,
        detail = detail,
        isSelected = isSelected,
        interactions = interactions,
        action = Modifier.selectable(isSelected, interactions, ripple(), role = Role.RadioButton, onClick = onSelect),
        modifier = modifier,
    ) {
        RadioButton(isSelected, onClick = null, colors = RadioButtonDefaults.colors(unselectedColor = MaterialTheme.colorScheme.outline))
    }
}

/** A choice that does not depend on the others. */
@Composable
fun CheckOption(
    text: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    detail: String? = null,
    isEnabled: Boolean = true,
) {
    val interactions = remember { MutableInteractionSource() }
    OptionRow(
        text = text,
        detail = detail,
        isSelected = isChecked,
        isEnabled = isEnabled,
        interactions = interactions,
        action = Modifier.toggleable(isChecked, interactions, ripple(), isEnabled, Role.Checkbox, onCheckedChange),
        modifier = modifier,
    ) {
        Checkbox(isChecked, onCheckedChange = null, enabled = isEnabled, colors = CheckboxDefaults.colors(uncheckedColor = MaterialTheme.colorScheme.outline))
    }
}

@Composable
private fun OptionRow(
    text: String,
    detail: String?,
    isSelected: Boolean,
    interactions: MutableInteractionSource,
    action: Modifier,
    modifier: Modifier,
    isEnabled: Boolean = true,
    control: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val container = when {
        !isEnabled -> colors.surfaceContainer
        isSelected -> colors.primaryContainer
        else -> colors.surface
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(DesignTokens.space3),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .focusRing(interactions, shape)
            .clip(shape)
            .background(container)
            .border(if (isSelected) 2.dp else 1.dp, if (isSelected) colors.primary else colors.outlineVariant, shape)
            .then(action)
            .heightIn(min = 56.dp)
            .padding(horizontal = 14.dp, vertical = DesignTokens.space2),
    ) {
        CompositionLocalProvider(LocalContentColor provides if (isEnabled) colors.onSurface else colors.onSurfaceVariant) {
            Column(Modifier.weight(1f)) {
                Text(text, style = MaterialTheme.typography.bodyLarge)
                detail?.let { Text(it, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium) }
            }
        }
        control()
    }
}
