package io.github.velosobr.menulabs.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import io.github.velosobr.menulabs.app.stores.presentation.StoresRoot
import io.github.velosobr.menulabs.app.stores.presentation.StoresRoute

@Composable
fun DashboardApp() {
    DashboardTheme {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            NavHost(rememberNavController(), startDestination = StoresRoute) {
                composable<StoresRoute> { StoresRoot() }
            }
        }
    }
}
