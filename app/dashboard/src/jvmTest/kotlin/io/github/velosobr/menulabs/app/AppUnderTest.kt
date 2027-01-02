package io.github.velosobr.menulabs.app

import io.github.velosobr.menulabs.app.core.data.secret.SecretStore
import io.github.velosobr.menulabs.app.orders.FakeAlertSound
import io.github.velosobr.menulabs.app.orders.domain.AlertSound
import io.github.velosobr.menulabs.app.session.FakeSecretStore
import io.ktor.client.engine.HttpClientEngine
import org.koin.core.context.startKoin

const val API_URL = "https://api.example.com/api"

internal fun startTestApp(
    engine: HttpClientEngine,
    store: SecretStore = FakeSecretStore(),
    sound: AlertSound = FakeAlertSound(),
    hasOrderActions: Boolean = false,
) {
    val module = dashboardModule(API_URL, "https://menulabs.example", "desktop/0.1.0", engine, store, sound, hasMapApps = false, hasOrderActions)
    startKoin { modules(module) }
}
