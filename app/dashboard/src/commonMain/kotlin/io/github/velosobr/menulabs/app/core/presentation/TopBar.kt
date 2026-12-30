package io.github.velosobr.menulabs.app.core.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.symbol
import io.github.velosobr.menulabs.app.resources.symbol_dark
import org.jetbrains.compose.resources.painterResource

@Composable
fun TopBar(title: String, modifier: Modifier = Modifier, horizontalPadding: Dp = DesignTokens.space4) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(horizontal = horizontalPadding, vertical = DesignTokens.space3),
    ) {
        val symbol = if (LocalIsDark.current) Res.drawable.symbol_dark else Res.drawable.symbol
        Image(painterResource(symbol), contentDescription = null, Modifier.size(30.dp))
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
    }
}
