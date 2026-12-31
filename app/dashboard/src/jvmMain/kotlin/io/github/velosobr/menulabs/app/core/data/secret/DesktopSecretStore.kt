package io.github.velosobr.menulabs.app.core.data.secret

import java.nio.file.Path
import java.security.MessageDigest
import java.util.HexFormat

internal const val SECRET_LABEL = "MenuLabs"

internal enum class DesktopSystem {
    MACOS,
    WINDOWS,
    LINUX;

    companion object {
        fun current(name: String = System.getProperty("os.name")): DesktopSystem = when {
            name.startsWith("Mac") -> MACOS
            name.startsWith("Windows") -> WINDOWS
            else -> LINUX
        }
    }
}

internal fun createSecretStore(name: String, folder: Path, system: DesktopSystem = DesktopSystem.current()): SecretStore = when (system) {
    DesktopSystem.MACOS -> KeychainSecretStore(name)
    DesktopSystem.WINDOWS -> DpapiSecretStore(folder.resolve("session-${fileNameOf(name)}"))
    DesktopSystem.LINUX -> SecretServiceStore(name)
}

internal fun fileNameOf(name: String): String =
    HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(name.encodeToByteArray())).take(16)

internal inline fun <T> usingSystemLibrary(action: () -> T): T = try {
    action()
} catch (ex: LinkageError) {
    throw SecretStoreException("The library of the system is missing", ex)
}
