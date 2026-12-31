package io.github.velosobr.menulabs.app.stores.presentation

import androidx.lifecycle.viewModelScope
import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.github.velosobr.menulabs.app.stores.domain.AccountDataSource
import io.github.velosobr.menulabs.app.stores.domain.StoreMembership
import io.github.velosobr.menulabs.app.stores.domain.StoreRole
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StoreNameViewModelTest {

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `asks again until the account answers, and then stops`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        var requests = 0
        var answer: ApiResult<List<StoreMembership>> = ApiResult.Failure(ApiError.NETWORK)
        val viewModel = StoreNameViewModel("massa", object : AccountDataSource {
            override suspend fun getStores() = answer.also { requests++ }
        })
        backgroundScope.launch { viewModel.name.collect {} }
        runCurrent()
        assertEquals(null, viewModel.name.value)

        answer = ApiResult.Success(listOf("brasa" to "Brasa 27", "massa" to "Massa da Praça").map { (id, name) -> StoreMembership(id, name, StoreRole.OWNER) })
        advanceTimeBy(31.seconds)
        assertEquals("Massa da Praça", viewModel.name.value)

        advanceTimeBy(300.seconds)
        assertEquals(2, requests)
        viewModel.viewModelScope.cancel()
    }
}
