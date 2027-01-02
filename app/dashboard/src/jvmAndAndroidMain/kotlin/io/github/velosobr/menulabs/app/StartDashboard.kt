package io.github.velosobr.menulabs.app

import io.github.velosobr.menulabs.app.core.data.createHttpEngine
import io.github.velosobr.menulabs.app.core.data.secret.SecretStore
import io.github.velosobr.menulabs.app.orders.domain.AlertSound
import org.koin.core.context.startKoin

/**
 * @param clientVersion Platform and version, such as `android/1.4.0`.
 * @param hasOrderActions The BFF answers to the changes of an order.
 */
class AppConfig(val apiUrl: String, val dashboardUrl: String, val clientVersion: String, val hasOrderActions: Boolean = false)

internal fun startDashboard(config: AppConfig, secretStore: SecretStore, alertSound: AlertSound, hasMapApps: Boolean = false) {
    val module = dashboardModule(
        apiUrl = config.apiUrl,
        dashboardUrl = config.dashboardUrl,
        clientVersion = config.clientVersion,
        engine = createHttpEngine(),
        secretStore = secretStore,
        alertSound = alertSound,
        hasMapApps = hasMapApps,
        hasOrderActions = config.hasOrderActions,
    )
    startKoin { modules(module) }
}
