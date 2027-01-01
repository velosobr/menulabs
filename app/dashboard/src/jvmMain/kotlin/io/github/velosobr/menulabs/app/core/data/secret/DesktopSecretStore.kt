package io.github.velosobr.menulabs.app.core.data.secret

import java.nio.file.Path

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

internal inline fun <T> usingSystemLibrary(action: () -> T): T = try {
    action()
} catch (ex: LinkageError) {
    throw SecretStoreException("The library of the system is missing", ex)
}
