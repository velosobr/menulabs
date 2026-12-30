package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.minus
import io.github.velosobr.menulabs.app.resources.plus
import io.github.velosobr.menulabs.app.resources.quantity_decrease
import io.github.velosobr.menulabs.app.resources.quantity_increase
import org.jetbrains.compose.resources.stringResource

@Composable
fun QuantityStepper(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    itemName: String,
    modifier: Modifier = Modifier,
    range: IntRange = 0..Int.MAX_VALUE,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainer, CircleShape),
    ) {
        ActionIconButton(
            icon = Res.drawable.minus,
            description = stringResource(Res.string.quantity_decrease, itemName),
            onClick = { onQuantityChange(quantity - 1) },
            isEnabled = quantity > range.first,
        )
        Text(
            quantity.toString(),
            Modifier.widthIn(min = 22.dp).semantics { liveRegion = LiveRegionMode.Polite },
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = DesignTokens.fontWeightBold,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        ActionIconButton(
            icon = Res.drawable.plus,
            description = stringResource(Res.string.quantity_increase, itemName),
            onClick = { onQuantityChange(quantity + 1) },
            isEnabled = quantity < range.last,
        )
    }
}
