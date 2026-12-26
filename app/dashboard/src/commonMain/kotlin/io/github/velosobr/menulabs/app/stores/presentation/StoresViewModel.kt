package io.github.velosobr.menulabs.app.stores.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.github.velosobr.menulabs.app.stores.domain.AccountDataSource
import io.github.velosobr.menulabs.app.stores.domain.StoreMembership
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface StoresState {
    data object Loading : StoresState
    data class Loaded(val stores: List<StoreMembership>) : StoresState
    data class Failed(val error: ApiError) : StoresState
}

sealed interface StoresAction {
    data object OnRetryClick : StoresAction
}

class StoresViewModel(private val account: AccountDataSource) : ViewModel() {

    private val _state = MutableStateFlow<StoresState>(StoresState.Loading)
    val state = _state.asStateFlow()

    init {
        loadStores()
    }

    fun onAction(action: StoresAction) {
        when (action) {
            StoresAction.OnRetryClick -> loadStores()
        }
    }

    private fun loadStores() {
        _state.value = StoresState.Loading
        viewModelScope.launch {
            _state.value = when (val result = account.getStores()) {
                is ApiResult.Success -> StoresState.Loaded(result.value)
                is ApiResult.Failure -> StoresState.Failed(result.error)
            }
        }
    }
}
