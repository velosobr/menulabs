package io.github.velosobr.menulabs.app

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.github.velosobr.menulabs.app.access.presentation.SignInRoot
import io.github.velosobr.menulabs.app.core.domain.Device
import io.github.velosobr.menulabs.app.core.domain.session.Session
import io.github.velosobr.menulabs.app.core.domain.session.SessionState
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import io.github.velosobr.menulabs.app.core.presentation.LocalHasMapApps
import io.github.velosobr.menulabs.app.orders.presentation.OrdersRoot
import io.github.velosobr.menulabs.app.orders.presentation.OrdersRoute
import io.github.velosobr.menulabs.app.orders.presentation.SeenOrdersViewModel
import io.github.velosobr.menulabs.app.stores.presentation.StoresRoot
import io.github.velosobr.menulabs.app.stores.presentation.StoresRoute
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DashboardApp(session: Session = koinInject(), device: Device = koinInject()) {
    DashboardTheme {
        CompositionLocalProvider(LocalHasMapApps provides device.hasMapApps) {
            Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                val state by session.state.collectAsStateWithLifecycle()
                when (val current = state) {
                    SessionState.Opening -> Unit
                    is SessionState.SignedOut -> OwnViewModels { SignInRoot(current.isExpired) }
                    is SessionState.SignedIn -> key(current.id) { OwnViewModels { SignedInApp(current.lastStoreId) } }
                }
            }
        }
    }
}

/** The ViewModels of [content] end with it. */
@Composable
private fun OwnViewModels(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalViewModelStoreOwner provides rememberViewModelStoreOwner(), content = content)
}

@Composable
private fun SignedInApp(lastStoreId: String?) {
    val navController = rememberNavController()
    val seenOrders = koinViewModel<SeenOrdersViewModel>().seenOrders
    val start = remember { lastStoreId?.let(::OrdersRoute) ?: StoresRoute() }
    NavHost(navController, startDestination = start, enterTransition = { EnterTransition.None }, exitTransition = { ExitTransition.None }) {
        composable<StoresRoute> { entry ->
            StoresRoot(
                isChoosing = entry.toRoute<StoresRoute>().isChoosing,
                onOpenStore = { navController.navigate(OrdersRoute(it)) { popUpTo(navController.graph.id) { inclusive = true } } },
                onBackClick = { navController.popBackStack() },
            )
        }
        composable<OrdersRoute> { entry ->
            val storeId = entry.toRoute<OrdersRoute>().storeId
            StoreMenu(storeId) {
                OrdersRoot(storeId, seenOrders, onStoresClick = { navController.navigate(StoresRoute(isChoosing = true)) { launchSingleTop = true } })
            }
        }
    }
}
