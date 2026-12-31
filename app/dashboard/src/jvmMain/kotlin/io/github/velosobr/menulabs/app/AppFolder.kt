package io.github.velosobr.menulabs.app

import io.github.velosobr.menulabs.app.core.data.secret.DesktopSystem
import java.io.IOException
import java.nio.channels.FileChannel
import java.nio.channels.OverlappingFileLockException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption.CREATE
import java.nio.file.StandardOpenOption.WRITE

internal fun appFolder(
    system: DesktopSystem = DesktopSystem.current(),
    home: String = System.getProperty("user.home"),
    environment: Map<String, String> = System.getenv(),
): Path = when (system) {
    DesktopSystem.MACOS -> Path.of(home, "Library", "Application Support", "MenuLabs")
    DesktopSystem.WINDOWS -> Path.of(environment["LOCALAPPDATA"] ?: "$home/AppData/Local", "MenuLabs")
    DesktopSystem.LINUX -> Path.of(environment["XDG_STATE_HOME"]?.ifEmpty { null } ?: "$home/.local/state", "menulabs")
}

/** Belongs to the only process that uses the session, until it is closed or the process ends. */
internal class SingleInstance private constructor(private val channel: FileChannel?) : AutoCloseable {

    override fun close() {
        channel?.close()
    }

    companion object {
        /** Null when another process has it. A folder that cannot be written does not stop the app. */
        fun acquire(folder: Path, name: String): SingleInstance? {
            val channel = try {
                Files.createDirectories(folder)
                FileChannel.open(folder.resolve("$name.lock"), CREATE, WRITE)
            } catch (_: IOException) {
                return SingleInstance(channel = null)
            }
            val lock = try {
                channel.tryLock()
            } catch (_: OverlappingFileLockException) {
                null
            }
            if (lock == null) channel.close()
            return lock?.let { SingleInstance(channel) }
        }
    }
}
