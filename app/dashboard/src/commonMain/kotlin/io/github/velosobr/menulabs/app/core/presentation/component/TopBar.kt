package io.github.velosobr.menulabs.app.core.presentation.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.ui.unit.dp
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.LocalIsDark
import io.github.velosobr.menulabs.app.core.presentation.component.support.LocalShell
import io.github.velosobr.menulabs.app.core.presentation.isWindowWide
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.arrow_left
import io.github.velosobr.menulabs.app.resources.back
import io.github.velosobr.menulabs.app.resources.symbol
import io.github.velosobr.menulabs.app.resources.symbol_dark
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** @param onBackClick Null on a main screen, which shows the situation of the store instead. */
@Composable
fun TopBar(title: String, modifier: Modifier = Modifier, onBackClick: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    val shell = LocalShell.current
    FlowRow(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(DesignTokens.space2),
        itemVerticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(horizontal = if (isWindowWide()) DesignTokens.space5 else DesignTokens.space4, vertical = DesignTokens.space3),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            when {
                onBackClick != null -> ActionIconButton(Res.drawable.arrow_left, stringResource(Res.string.back), onBackClick)
                shell?.hasSideMenu != true -> BrandSymbol()
            }
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2), verticalAlignment = Alignment.CenterVertically) {
            if (shell?.storeStatus != null && !shell.hasSideMenu && onBackClick == null) StoreStatusButton(shell.storeStatus, shell.onStoreStatusClick)
            actions()
        }
    }
}

@Composable
fun BrandSymbol(modifier: Modifier = Modifier) {
    val symbol = if (LocalIsDark.current) Res.drawable.symbol_dark else Res.drawable.symbol
    Image(painterResource(symbol), contentDescription = null, modifier.size(30.dp))
}
