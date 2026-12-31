package io.github.velosobr.menulabs.app

import io.github.velosobr.menulabs.app.core.data.createHttpEngine
import io.github.velosobr.menulabs.app.core.data.secret.SecretStore
import org.koin.core.context.startKoin

/** @param clientVersion Platform and version, such as `android/1.4.0`. */
class AppConfig(val apiUrl: String, val dashboardUrl: String, val clientVersion: String)

internal fun startDashboard(config: AppConfig, secretStore: SecretStore) {
    startKoin { modules(dashboardModule(config.apiUrl, config.dashboardUrl, config.clientVersion, createHttpEngine(), secretStore)) }
}
