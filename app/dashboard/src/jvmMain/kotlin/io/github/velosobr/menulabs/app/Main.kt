package io.github.velosobr.menulabs.app

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.app_name
import io.github.velosobr.menulabs.app.resources.symbol
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

fun main() {
    startDashboard(
        apiUrl = System.getProperty("menulabs.api-url"),
        clientVersion = "desktop/${System.getProperty("menulabs.version")}",
    )
    application {
        Window(
            onCloseRequest = ::exitApplication,
            state = rememberWindowState(size = DpSize(1024.dp, 720.dp)),
            title = stringResource(Res.string.app_name),
            icon = painterResource(Res.drawable.symbol),
        ) {
            DashboardApp(storeId = System.getProperty("menulabs.store-id"))
        }
    }
}
