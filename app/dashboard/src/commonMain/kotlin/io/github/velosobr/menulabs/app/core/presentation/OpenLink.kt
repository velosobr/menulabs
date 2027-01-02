package io.github.velosobr.menulabs.app.core.presentation

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.UriHandler
import kotlinx.io.IOException

/** Whether the system opens `geo:` links in a map application, as Android does. */
val LocalHasMapApps = staticCompositionLocalOf { false }

/** Opens the first link that the system accepts, and tells whether there was one. */
fun UriHandler.openFirst(links: List<String>): Boolean = links.any(::open)

// Android throws the first one when nothing opens the link, and the desktop the others.
private fun UriHandler.open(link: String): Boolean = try {
    openUri(link)
    true
} catch (_: IllegalArgumentException) {
    false
} catch (_: UnsupportedOperationException) {
    false
} catch (_: IOException) {
    false
}
