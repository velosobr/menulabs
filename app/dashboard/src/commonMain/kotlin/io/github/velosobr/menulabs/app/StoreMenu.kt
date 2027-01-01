package io.github.velosobr.menulabs.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.velosobr.menulabs.app.core.presentation.component.DashboardShell
import io.github.velosobr.menulabs.app.core.presentation.component.MenuItem
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.orders_title
import io.github.velosobr.menulabs.app.resources.receipt_text
import io.github.velosobr.menulabs.app.stores.presentation.StoreNameViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun StoreMenu(
    storeId: String,
    viewModel: StoreNameViewModel = koinViewModel { parametersOf(storeId) },
    content: @Composable () -> Unit,
) {
    val storeName by viewModel.name.collectAsStateWithLifecycle()
    DashboardShell(
        items = listOf(MenuItem(stringResource(Res.string.orders_title), Res.drawable.receipt_text)),
        selected = 0,
        onSelect = {},
        storeName = storeName,
        // TODO(app-availability): read whether the store is open, paused or closed.
        storeStatus = null,
        onStoreStatusClick = {},
        content = content,
    )
}
