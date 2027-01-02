package io.github.velosobr.menulabs.app

import io.github.velosobr.menulabs.app.access.presentation.SignInViewModel
import io.github.velosobr.menulabs.app.core.data.createApiClient
import io.github.velosobr.menulabs.app.core.data.secret.SecretStore
import io.github.velosobr.menulabs.app.core.data.session.KtorSessionApi
import io.github.velosobr.menulabs.app.core.data.session.SecretSessionVault
import io.github.velosobr.menulabs.app.core.data.session.signedInWith
import io.github.velosobr.menulabs.app.core.domain.DashboardSite
import io.github.velosobr.menulabs.app.core.domain.Device
import io.github.velosobr.menulabs.app.core.domain.session.Session
import io.github.velosobr.menulabs.app.orders.data.KtorOrderDataSource
import io.github.velosobr.menulabs.app.orders.domain.AlertSound
import io.github.velosobr.menulabs.app.orders.domain.OrderChanger
import io.github.velosobr.menulabs.app.orders.domain.OrderDataSource
import io.github.velosobr.menulabs.app.orders.domain.OrderFeed
import io.github.velosobr.menulabs.app.orders.domain.SeenOrders
import io.github.velosobr.menulabs.app.orders.presentation.OrdersViewModel
import io.github.velosobr.menulabs.app.orders.presentation.SeenOrdersViewModel
import io.github.velosobr.menulabs.app.stores.data.KtorAccountDataSource
import io.github.velosobr.menulabs.app.stores.domain.AccountDataSource
import io.github.velosobr.menulabs.app.stores.presentation.StoreNameViewModel
import io.github.velosobr.menulabs.app.stores.presentation.StoresViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

private class SignedIn

internal fun dashboardModule(
    apiUrl: String,
    dashboardUrl: String,
    clientVersion: String,
    engine: HttpClientEngine,
    secretStore: SecretStore,
    alertSound: AlertSound,
    hasMapApps: Boolean,
    hasOrderActions: Boolean,
): Module = module {
    single { DashboardSite(dashboardUrl) }
    single { Device(hasMapApps) }
    single { createApiClient(apiUrl, clientVersion, engine) }
    single { Session(KtorSessionApi(get()), SecretSessionVault(secretStore, Dispatchers.IO), CoroutineScope(SupervisorJob() + Dispatchers.Default)) }
    single(named<SignedIn>()) { get<HttpClient>().signedInWith(get()) }
    single<AccountDataSource> { KtorAccountDataSource(get(named<SignedIn>())) }
    single<OrderDataSource> { KtorOrderDataSource(get(named<SignedIn>())) }
    viewModel { (isExpired: Boolean) -> SignInViewModel(isExpired, get(), get()) }
    viewModel { (isChoosing: Boolean) -> StoresViewModel(isChoosing, get(), get()) }
    viewModel { (storeId: String) -> StoreNameViewModel(storeId, get()) }
    single { alertSound }
    viewModel { SeenOrdersViewModel() }
    viewModel { (storeId: String, seenOrders: SeenOrders) ->
        OrdersViewModel(OrderFeed(get(), storeId), seenOrders, get(), changer = if (hasOrderActions) OrderChanger(get(), storeId) else null)
    }
}
