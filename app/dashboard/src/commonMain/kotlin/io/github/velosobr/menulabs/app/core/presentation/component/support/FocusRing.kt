package io.github.velosobr.menulabs.app.core.presentation.component.support

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.LocalIsDark

private val ringWidth = 2.dp
private val ringDistance = 3.dp

@Composable
internal fun Modifier.focusRing(interactions: InteractionSource, shape: Shape): Modifier {
    val isFocused by interactions.collectIsFocusedAsState()
    val color = if (LocalIsDark.current) DesignTokens.darkColorFocus else DesignTokens.colorFocus
    if (!isFocused) return this
    return drawWithContent {
        drawContent()
        val distance = ringDistance.toPx()
        val outline = shape.createOutline(Size(size.width + 2 * distance, size.height + 2 * distance), layoutDirection, this)
        translate(-distance, -distance) { drawOutline(outline, color, style = Stroke(ringWidth.toPx())) }
    }
}
