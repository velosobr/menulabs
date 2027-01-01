package io.github.velosobr.menulabs.app.core.presentation.component.support

import androidx.compose.runtime.staticCompositionLocalOf
import io.github.velosobr.menulabs.app.core.presentation.component.StoreStatus

internal data class Shell(val hasSideMenu: Boolean, val storeStatus: StoreStatus?, val onStoreStatusClick: () -> Unit)

/** Null on a screen outside of the menu, such as the sign-in. */
internal val LocalShell = staticCompositionLocalOf<Shell?> { null }
