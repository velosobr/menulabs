package io.github.velosobr.menulabs.app.core.presentation.component.support

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens

/** An action inside a notice, which decides the color. */
@Composable
internal fun InlineAction(text: String, onClick: () -> Unit, color: Color, modifier: Modifier = Modifier, isUnderlined: Boolean = false) {
    val interactions = remember { MutableInteractionSource() }
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier
            .focusRing(interactions, MaterialTheme.shapes.small)
            .clickable(interactions, ripple(), role = Role.Button, onClick = onClick)
            .defaultMinSize(DesignTokens.sizeTouch, DesignTokens.sizeTouch),
    ) {
        Text(
            text,
            color = color,
            style = MaterialTheme.typography.labelLarge,
            textDecoration = if (isUnderlined) TextDecoration.Underline else null,
        )
    }
}
