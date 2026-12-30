package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.component.support.focusRing
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun ActionIconButton(
    icon: DrawableResource,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFilled: Boolean = false,
    isEnabled: Boolean = true,
) {
    val interactions = remember { MutableInteractionSource() }
    val colors = MaterialTheme.colorScheme
    IconButton(
        onClick = onClick,
        enabled = isEnabled,
        interactionSource = interactions,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = if (isFilled) colors.primaryContainer else Color.Transparent,
            contentColor = if (isFilled) colors.onPrimaryContainer else colors.onSurfaceVariant,
        ),
        modifier = modifier.focusRing(interactions, CircleShape).size(DesignTokens.sizeTouch),
    ) {
        Icon(painterResource(icon), description, Modifier.size(20.dp))
    }
}
