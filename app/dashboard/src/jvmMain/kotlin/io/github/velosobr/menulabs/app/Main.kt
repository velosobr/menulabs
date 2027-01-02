package io.github.velosobr.menulabs.app

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import io.github.velosobr.menulabs.app.core.data.secret.createSecretStore
import io.github.velosobr.menulabs.app.core.data.secret.fileNameOf
import io.github.velosobr.menulabs.app.orders.data.DesktopAlertSound
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.app_name
import io.github.velosobr.menulabs.app.resources.symbol
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

fun main() {
    val config = AppConfig(
        apiUrl = System.getProperty("menulabs.api-url"),
        dashboardUrl = System.getProperty("menulabs.dashboard-url"),
        clientVersion = "desktop/${System.getProperty("menulabs.version")}",
        hasOrderActions = System.getProperty("menulabs.order-actions").toBoolean(),
    )
    val folder = appFolder()
    SingleInstance.acquire(folder, fileNameOf(config.apiUrl))?.use {
        startDashboard(config, createSecretStore(config.apiUrl, folder), DesktopAlertSound())
        openWindow()
    }
}

private fun openWindow() = application {
    Window(
        onCloseRequest = ::exitApplication,
        state = rememberWindowState(size = DpSize(1024.dp, 720.dp)),
        title = stringResource(Res.string.app_name),
        icon = painterResource(Res.drawable.symbol),
    ) {
        DashboardApp()
    }
}
