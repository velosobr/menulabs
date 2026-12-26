package io.github.velosobr.menulabs.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.app_name
import io.github.velosobr.menulabs.app.resources.symbol
import io.github.velosobr.menulabs.app.stores.presentation.StoresRoot
import io.github.velosobr.menulabs.app.stores.presentation.StoresRoute
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DashboardApp() {
    DashboardTheme {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            Column {
                Header()
                NavHost(rememberNavController(), startDestination = StoresRoute) {
                    composable<StoresRoute> { StoresRoot() }
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Column(Modifier.background(MaterialTheme.colorScheme.surface)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.space2),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(horizontal = DesignTokens.space4, vertical = DesignTokens.space3),
        ) {
            Image(painterResource(Res.drawable.symbol), contentDescription = null, Modifier.size(DesignTokens.space5))
            Text(stringResource(Res.string.app_name), style = MaterialTheme.typography.titleLarge)
        }
        HorizontalDivider()
    }
}
