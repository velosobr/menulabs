package io.github.velosobr.menulabs.catalog

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main(arguments: Array<String>) = application {
    Window(onCloseRequest = ::exitApplication, state = rememberWindowState(size = DpSize(1280.dp, 800.dp)), title = "MenuLabs: catálogo") {
        Catalog(section = arguments.firstOrNull())
    }
}
