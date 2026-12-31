package io.github.velosobr.menulabs.app.core.data.secret

/** One text in the protected storage of the system. Every operation blocks, and fails with [SecretStoreException]. */
internal interface SecretStore {
    fun read(): String?
    fun write(secret: String)
    fun delete()
}

internal class SecretStoreException(message: String?, cause: Throwable? = null) : Exception(message, cause)
