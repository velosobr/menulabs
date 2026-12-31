package io.github.velosobr.menulabs.app.stores.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.DashboardSite
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import io.github.velosobr.menulabs.app.stores.domain.StoreMembership
import io.github.velosobr.menulabs.app.stores.domain.StoreRole

@Preview
@Composable
private fun LoadedPreview() = StoresPreview(
    StoresState.Loaded(
        listOf(
            StoreMembership("store-1", "Brasa 27", StoreRole.OWNER),
            StoreMembership("store-2", "Massa da Praça", StoreRole.UNKNOWN),
        ),
    ),
)

@Preview
@Composable
private fun FailedPreview() = StoresPreview(StoresState.Failed(ApiError.NETWORK))

@Composable
private fun StoresPreview(state: StoresState) {
    DashboardTheme {
        Surface(color = MaterialTheme.colorScheme.background) { StoresScreen(state, DashboardSite("https://menulabs.example"), onAction = {}) }
    }
}
