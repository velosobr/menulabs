package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.support.focusRing
import io.github.velosobr.menulabs.app.core.presentation.isFontLarge

private val rowShape = RoundedCornerShape(20.dp)

/** @param footer A button that the touch on the card does not reach. Receives the width that it should have. */
@Composable
fun ContentCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    footer: (@Composable (Modifier) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val shape = MaterialTheme.shapes.large
    Surface(shape = shape, shadowElevation = 1.dp, modifier = modifier.fillMaxWidth().focusRing(interactions, shape)) {
        Column {
            Column(
                verticalArrangement = Arrangement.spacedBy(DesignTokens.space2),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (onClick == null) Modifier else Modifier.clickable(interactions, ripple(), role = Role.Button, onClick = onClick))
                    .padding(start = DesignTokens.space4, top = DesignTokens.space4, end = DesignTokens.space4, bottom = if (footer == null) DesignTokens.space4 else DesignTokens.space3),
                content = content,
            )
            footer?.invoke(Modifier.fillMaxWidth().padding(start = DesignTokens.space4, end = DesignTokens.space4, bottom = DesignTokens.space4))
        }
    }
}

@Composable
fun Section(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(horizontal = DesignTokens.space4, vertical = 18.dp), Arrangement.spacedBy(14.dp)) {
            FlowRow(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically) {
                Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                trailing?.invoke()
            }
            content()
        }
    }
}

@Composable
fun ListRow(
    lead: String,
    title: String,
    detail: String?,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: @Composable ColumnScope.() -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    Surface(
        shape = rowShape,
        border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = modifier.fillMaxWidth().focusRing(interactions, rowShape),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .then(if (onClick == null) Modifier.semantics(mergeDescendants = true) {} else Modifier.selectable(isSelected, interactions, ripple(), onClick = onClick))
                .heightIn(min = 68.dp)
                .padding(horizontal = DesignTokens.space4, vertical = DesignTokens.space3),
        ) {
            Text(lead, Modifier.widthIn(min = 42.dp), style = MaterialTheme.typography.titleLarge)
            val isFontLarge = isFontLarge()
            Column(Modifier.weight(1f)) {
                RowText(title, isTitle = true, canWrap = isFontLarge)
                detail?.let { RowText(it, isTitle = false, canWrap = isFontLarge) }
                if (isFontLarge) trailing()
            }
            if (!isFontLarge) {
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(DesignTokens.space1), content = trailing)
            }
        }
    }
}

@Composable
private fun RowText(text: String, isTitle: Boolean, canWrap: Boolean) {
    Text(
        text,
        color = if (isTitle) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = if (isTitle) DesignTokens.fontWeightBold else null,
        maxLines = if (canWrap) Int.MAX_VALUE else 1,
        overflow = TextOverflow.Ellipsis,
        style = if (isTitle) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
    )
}
