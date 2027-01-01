package io.github.velosobr.menulabs.app.stores.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.github.velosobr.menulabs.app.core.domain.session.Session
import io.github.velosobr.menulabs.app.stores.domain.AccountDataSource
import io.github.velosobr.menulabs.app.stores.domain.StoreMembership
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface StoresState {
    data object Loading : StoresState
    data class Loaded(val stores: List<StoreMembership>) : StoresState
    data class Failed(val error: ApiError) : StoresState
}

sealed interface StoresAction {
    data object OnRetryClick : StoresAction
    data object OnSignOutClick : StoresAction
    data class OnStoreClick(val storeId: String) : StoresAction
}

sealed interface StoresEvent {
    data class OpenStore(val storeId: String) : StoresEvent
}

/** @param isChoosing The person asked for the list, so a single store does not open by itself. */
class StoresViewModel(private val isChoosing: Boolean, private val account: AccountDataSource, private val session: Session) : ViewModel() {

    private val _state = MutableStateFlow<StoresState>(StoresState.Loading)
    val state = _state.asStateFlow()

    private val _events = Channel<StoresEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadStores()
    }

    fun onAction(action: StoresAction) {
        when (action) {
            StoresAction.OnRetryClick -> loadStores()
            StoresAction.OnSignOutClick -> viewModelScope.launch { session.signOut() }
            is StoresAction.OnStoreClick -> viewModelScope.launch { openStore(action.storeId) }
        }
    }

    private fun loadStores() {
        _state.value = StoresState.Loading
        viewModelScope.launch {
            when (val result = account.getStores()) {
                is ApiResult.Failure -> _state.value = StoresState.Failed(result.error)
                is ApiResult.Success -> {
                    val onlyStore = result.value.singleOrNull()
                    if (onlyStore == null || isChoosing) _state.value = StoresState.Loaded(result.value) else openStore(onlyStore.id)
                }
            }
        }
    }

    private suspend fun openStore(storeId: String) {
        session.rememberStore(storeId)
        _events.send(StoresEvent.OpenStore(storeId))
    }
}
