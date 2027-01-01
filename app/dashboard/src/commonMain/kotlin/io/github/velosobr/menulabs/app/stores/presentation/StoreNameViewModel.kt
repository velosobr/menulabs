package io.github.velosobr.menulabs.app.stores.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.github.velosobr.menulabs.app.stores.domain.AccountDataSource
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

private const val STOP_DELAY_MILLIS = 5_000L
private val retryInterval = 30.seconds

class StoreNameViewModel(private val storeId: String, private val account: AccountDataSource) : ViewModel() {

    val name: StateFlow<String?> = flow { emit(awaitName()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_DELAY_MILLIS), null)

    private suspend fun awaitName(): String {
        while (true) {
            val stores = (account.getStores() as? ApiResult.Success)?.value.orEmpty()
            stores.find { it.id == storeId }?.let { return it.name }
            delay(retryInterval)
        }
    }
}
