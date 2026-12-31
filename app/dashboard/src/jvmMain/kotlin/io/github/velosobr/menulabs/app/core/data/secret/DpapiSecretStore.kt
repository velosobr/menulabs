package io.github.velosobr.menulabs.app.core.data.secret

import com.sun.jna.platform.win32.Crypt32Util
import com.sun.jna.platform.win32.Win32Exception
import java.io.IOException
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

internal class DpapiSecretStore(private val file: Path) : SecretStore {

    override fun read(): String? = protecting {
        val encrypted = try {
            Files.readAllBytes(file)
        } catch (_: NoSuchFileException) {
            return null
        }
        Crypt32Util.cryptUnprotectData(encrypted).decodeToString()
    }

    override fun write(secret: String) = protecting {
        val encrypted = Crypt32Util.cryptProtectData(secret.encodeToByteArray())
        Files.createDirectories(file.parent)
        val next = file.resolveSibling("${file.fileName}.new")
        Files.write(next, encrypted)
        Files.move(next, file, ATOMIC_MOVE, REPLACE_EXISTING)
        Unit
    }

    override fun delete() = protecting {
        Files.deleteIfExists(file)
        Unit
    }

    private inline fun <T> protecting(action: () -> T): T = try {
        usingSystemLibrary(action)
    } catch (ex: IOException) {
        throw SecretStoreException("The file of the session failed", ex)
    } catch (ex: Win32Exception) {
        throw SecretStoreException("Windows refused the session", ex)
    }
}
