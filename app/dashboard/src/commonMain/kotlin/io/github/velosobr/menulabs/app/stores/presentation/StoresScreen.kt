package io.github.velosobr.menulabs.app.stores.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.presentation.DashboardTheme
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.TopBar
import io.github.velosobr.menulabs.app.core.presentation.message
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.app_name
import io.github.velosobr.menulabs.app.resources.loading
import io.github.velosobr.menulabs.app.resources.store_role_owner
import io.github.velosobr.menulabs.app.resources.stores_empty
import io.github.velosobr.menulabs.app.resources.stores_failed
import io.github.velosobr.menulabs.app.resources.stores_title
import io.github.velosobr.menulabs.app.resources.try_again
import io.github.velosobr.menulabs.app.stores.domain.StoreMembership
import io.github.velosobr.menulabs.app.stores.domain.StoreRole
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Serializable
data object StoresRoute

@Composable
fun StoresRoot(viewModel: StoresViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StoresScreen(state, viewModel::onAction)
}

@Composable
fun StoresScreen(state: StoresState, onAction: (StoresAction) -> Unit) {
    Column {
        TopBar(stringResource(Res.string.app_name))
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                .padding(horizontal = DesignTokens.space4, vertical = DesignTokens.space5),
        ) {
            when (state) {
                StoresState.Loading -> Loading()
                is StoresState.Loaded -> Stores(state.stores)
                is StoresState.Failed -> Failure(state.error, onRetryClick = { onAction(StoresAction.OnRetryClick) })
            }
        }
    }
}

@Composable
private fun Loading() {
    val description = stringResource(Res.string.loading)
    CircularProgressIndicator(Modifier.semantics { contentDescription = description })
}

@Composable
private fun Stores(stores: List<StoreMembership>) {
    Title(Res.string.stores_title)
    if (stores.isEmpty()) {
        Text(stringResource(Res.string.stores_empty), Modifier.padding(top = DesignTokens.space2))
        return
    }
    Surface(
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.padding(top = DesignTokens.space4).widthIn(max = 640.dp).fillMaxWidth(),
    ) {
        Column {
            stores.forEachIndexed { index, store ->
                if (index > 0) HorizontalDivider()
                Store(store)
            }
        }
    }
}

@Composable
private fun Store(store: StoreMembership) {
    Column(
        Modifier
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = DesignTokens.space4, vertical = DesignTokens.space3),
    ) {
        Text(store.name, style = MaterialTheme.typography.titleMedium)
        when (store.role) {
            StoreRole.OWNER ->
                Text(stringResource(Res.string.store_role_owner), color = MaterialTheme.colorScheme.onSurfaceVariant)
            StoreRole.UNKNOWN -> Unit
        }
    }
}

@Composable
private fun Failure(error: ApiError, onRetryClick: () -> Unit) {
    Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        Title(Res.string.stores_failed)
        Text(stringResource(error.message), Modifier.padding(top = DesignTokens.space2))
    }
    Button(
        onClick = onRetryClick,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.padding(top = DesignTokens.space4).heightIn(min = DesignTokens.sizeTouch),
    ) {
        Text(stringResource(Res.string.try_again))
    }
}

@Composable
private fun Title(text: StringResource) {
    Text(stringResource(text), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
}

@Preview
@Composable
private fun LoadedPreview() = StoresPreview(
    StoresState.Loaded(
        listOf(
            StoreMembership("store-1", "Açaí do Brunão", StoreRole.OWNER),
            StoreMembership("store-2", "Pastel da Praça", StoreRole.UNKNOWN),
        ),
    ),
)

@Preview
@Composable
private fun FailedPreview() = StoresPreview(StoresState.Failed(ApiError.NETWORK))

@Composable
private fun StoresPreview(state: StoresState) {
    DashboardTheme {
        Surface(color = MaterialTheme.colorScheme.background) { StoresScreen(state, onAction = {}) }
    }
}
