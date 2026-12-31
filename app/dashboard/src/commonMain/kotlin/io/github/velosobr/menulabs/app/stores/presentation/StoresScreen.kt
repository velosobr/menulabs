package io.github.velosobr.menulabs.app.stores.presentation

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.DashboardSite
import io.github.velosobr.menulabs.app.core.presentation.DesignTokens
import io.github.velosobr.menulabs.app.core.presentation.ObserveAsEvents
import io.github.velosobr.menulabs.app.core.presentation.component.ActionButton
import io.github.velosobr.menulabs.app.core.presentation.component.ActionStyle
import io.github.velosobr.menulabs.app.core.presentation.component.TopBar
import io.github.velosobr.menulabs.app.core.presentation.component.WebAddressText
import io.github.velosobr.menulabs.app.core.presentation.component.support.focusRing
import io.github.velosobr.menulabs.app.core.presentation.isWindowWide
import io.github.velosobr.menulabs.app.core.presentation.message
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.loading
import io.github.velosobr.menulabs.app.resources.sign_out
import io.github.velosobr.menulabs.app.resources.store_role_owner
import io.github.velosobr.menulabs.app.resources.stores_empty
import io.github.velosobr.menulabs.app.resources.stores_empty_text
import io.github.velosobr.menulabs.app.resources.stores_failed
import io.github.velosobr.menulabs.app.resources.stores_title
import io.github.velosobr.menulabs.app.resources.try_again
import io.github.velosobr.menulabs.app.stores.domain.StoreMembership
import io.github.velosobr.menulabs.app.stores.domain.StoreRole
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val listWidth = 440.dp
private val rowShape = RoundedCornerShape(20.dp)

@Serializable
data class StoresRoute(val isChoosing: Boolean = false)

@Composable
fun StoresRoot(
    isChoosing: Boolean,
    onOpenStore: (String) -> Unit,
    onBackClick: () -> Unit,
    viewModel: StoresViewModel = koinViewModel { parametersOf(isChoosing) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is StoresEvent.OpenStore -> onOpenStore(event.storeId)
        }
    }
    StoresScreen(state, koinInject(), viewModel::onAction, onBackClick.takeIf { isChoosing })
}

@Composable
fun StoresScreen(state: StoresState, site: DashboardSite, onAction: (StoresAction) -> Unit, onBackClick: (() -> Unit)? = null) {
    Column {
        TopBar(stringResource(Res.string.stores_title), onBackClick = onBackClick)
        val side = if (isWindowWide()) DesignTokens.space5 else DesignTokens.space4
        Box(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                .padding(start = side, top = DesignTokens.space1, end = side, bottom = DesignTokens.space5),
        ) {
            Column(Modifier.widthIn(max = listWidth).fillMaxWidth(), Arrangement.spacedBy(DesignTokens.space5)) {
                when (state) {
                    StoresState.Loading -> Loading()
                    is StoresState.Loaded -> if (state.stores.isEmpty()) NoStore(site) else Stores(state.stores, onAction)
                    is StoresState.Failed -> Failure(state.error, onRetryClick = { onAction(StoresAction.OnRetryClick) })
                }
                if (state != StoresState.Loading) {
                    ActionButton(stringResource(Res.string.sign_out), { onAction(StoresAction.OnSignOutClick) }, style = ActionStyle.OUTLINE)
                }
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
private fun Stores(stores: List<StoreMembership>, onAction: (StoresAction) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.space2)) {
        stores.forEach { store -> Store(store, onClick = { onAction(StoresAction.OnStoreClick(store.id)) }) }
    }
}

@Composable
private fun Store(store: StoreMembership, onClick: () -> Unit) {
    val interactions = remember { MutableInteractionSource() }
    Surface(onClick, Modifier.fillMaxWidth().focusRing(interactions, rowShape), shape = rowShape, interactionSource = interactions) {
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.heightIn(min = 68.dp).padding(horizontal = DesignTokens.space4, vertical = DesignTokens.space3),
        ) {
            Text(store.name, fontWeight = DesignTokens.fontWeightBold, style = MaterialTheme.typography.bodyLarge)
            when (store.role) {
                StoreRole.OWNER -> Text(
                    stringResource(Res.string.store_role_owner),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
                StoreRole.UNKNOWN -> Unit
            }
        }
    }
}

@Composable
private fun NoStore(site: DashboardSite) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DesignTokens.space2),
        modifier = Modifier.fillMaxWidth().padding(vertical = DesignTokens.space6),
    ) {
        Title(Res.string.stores_empty, TextAlign.Center)
        WebAddressText(stringResource(Res.string.stores_empty_text, site.address), site.address, site.homeUrl)
    }
}

@Composable
private fun Failure(error: ApiError, onRetryClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.space4)) {
        Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }, Arrangement.spacedBy(DesignTokens.space2)) {
            Title(Res.string.stores_failed)
            Text(stringResource(error.message))
        }
        ActionButton(stringResource(Res.string.try_again), onRetryClick)
    }
}

@Composable
private fun Title(text: StringResource, align: TextAlign? = null) {
    Text(stringResource(text), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, textAlign = align)
}
