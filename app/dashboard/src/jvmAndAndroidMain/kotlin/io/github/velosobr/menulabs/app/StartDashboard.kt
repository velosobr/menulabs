package io.github.velosobr.menulabs.app

import io.github.velosobr.menulabs.app.core.data.createHttpEngine
import org.koin.core.context.startKoin

fun startDashboard(apiUrl: String, clientVersion: String) {
    startKoin { modules(dashboardModule(apiUrl, clientVersion, createHttpEngine())) }
}
