package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.support.focusRing
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.loading
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val DISABLED_CONTAINER_ALPHA = 0.12f
private const val DISABLED_CONTENT_ALPHA = 0.38f
private val compactHeight = 44.dp

enum class ActionStyle { PRIMARY, SECONDARY, OUTLINE, TEXT, DANGER, DANGER_TEXT }

/** @param value Shown at the end of the button, such as the total of an order. */
@Composable
fun ActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ActionStyle = ActionStyle.PRIMARY,
    icon: DrawableResource? = null,
    value: String? = null,
    isEnabled: Boolean = true,
    isLoading: Boolean = false,
    isCompact: Boolean = false,
) {
    val interactions = remember { MutableInteractionSource() }
    val loadingText = stringResource(Res.string.loading)
    val colors = style.colors()
    Button(
        onClick = { if (!isLoading) onClick() },
        enabled = isEnabled,
        shape = CircleShape,
        colors = colors,
        border = if (style == ActionStyle.OUTLINE && isEnabled) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
        contentPadding = PaddingValues(horizontal = style.horizontalPadding(isCompact), vertical = DesignTokens.space1),
        interactionSource = interactions,
        modifier = modifier
            .focusRing(interactions, CircleShape)
            .semantics { if (isLoading) stateDescription = loadingText }
            .heightIn(min = if (isCompact) compactHeight else DesignTokens.sizeControl),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.alpha(if (isLoading) 0f else 1f).then(if (value == null) Modifier else Modifier.fillMaxWidth()),
            ) {
                icon?.let { Icon(painterResource(it), contentDescription = null, Modifier.size(18.dp)) }
                Text(
                    text,
                    if (value == null) Modifier.weight(1f, fill = false) else Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = if (value == null) TextAlign.Center else TextAlign.Start,
                )
                value?.let { Text(it, style = MaterialTheme.typography.labelLarge) }
            }
            if (isLoading) {
                CircularProgressIndicator(
                    color = LocalContentColor.current,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp).clearAndSetSemantics {},
                )
            }
        }
    }
}

private fun ActionStyle.horizontalPadding(isCompact: Boolean) = when {
    this == ActionStyle.TEXT || this == ActionStyle.DANGER_TEXT -> DesignTokens.space3
    isCompact -> DesignTokens.space4
    else -> 20.dp
}

@Composable
private fun ActionStyle.colors(): ButtonColors {
    val scheme = MaterialTheme.colorScheme
    val (container, content) = when (this) {
        ActionStyle.PRIMARY -> scheme.primary to scheme.onPrimary
        ActionStyle.SECONDARY -> scheme.primaryContainer to scheme.onPrimaryContainer
        ActionStyle.OUTLINE, ActionStyle.TEXT -> Color.Transparent to scheme.primary
        ActionStyle.DANGER -> scheme.error to scheme.onError
        ActionStyle.DANGER_TEXT -> Color.Transparent to scheme.error
    }
    val isTextOnly = this == ActionStyle.TEXT || this == ActionStyle.DANGER_TEXT
    return ButtonDefaults.buttonColors(
        containerColor = container,
        contentColor = content,
        disabledContainerColor = if (isTextOnly) Color.Transparent else scheme.onSurface.copy(alpha = DISABLED_CONTAINER_ALPHA),
        disabledContentColor = scheme.onSurface.copy(alpha = DISABLED_CONTENT_ALPHA),
    )
}
