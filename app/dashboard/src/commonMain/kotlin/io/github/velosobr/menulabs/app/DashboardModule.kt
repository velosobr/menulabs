package io.github.velosobr.menulabs.app

import io.github.velosobr.menulabs.app.core.data.createApiClient
import io.github.velosobr.menulabs.app.orders.data.KtorOrderDataSource
import io.github.velosobr.menulabs.app.orders.domain.OrderDataSource
import io.github.velosobr.menulabs.app.orders.domain.OrderFeed
import io.github.velosobr.menulabs.app.orders.presentation.OrdersViewModel
import io.github.velosobr.menulabs.app.stores.data.KtorAccountDataSource
import io.github.velosobr.menulabs.app.stores.domain.AccountDataSource
import io.github.velosobr.menulabs.app.stores.presentation.StoresViewModel
import io.ktor.client.engine.HttpClientEngine
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal fun dashboardModule(apiUrl: String, clientVersion: String, engine: HttpClientEngine): Module = module {
    single { createApiClient(apiUrl, clientVersion, engine) }
    single<AccountDataSource> { KtorAccountDataSource(get()) }
    single<OrderDataSource> { KtorOrderDataSource(get()) }
    viewModel { StoresViewModel(get()) }
    viewModel { (storeId: String) -> OrdersViewModel(OrderFeed(get(), storeId)) }
}
