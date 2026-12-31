package io.github.velosobr.menulabs.app.core.data.secret

import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.ptr.PointerByReference

private const val ATTRIBUTE = "account"

// SecretSchema of libsecret: a name, the flags, 32 pairs of name and type, and 8 reserved fields.
private const val SCHEMA_SIZE = 592L
private const val SCHEMA_FIRST_ATTRIBUTE = 16L

@Suppress("FunctionName", "LongParameterList")
private interface SecretService : Library {
    fun secret_password_store_sync(
        schema: Pointer, collection: String?, label: String, password: String, cancellable: Pointer?, error: PointerByReference,
        vararg attributes: String?,
    ): Boolean

    fun secret_password_lookup_sync(schema: Pointer, cancellable: Pointer?, error: PointerByReference, vararg attributes: String?): Pointer?
    fun secret_password_clear_sync(schema: Pointer, cancellable: Pointer?, error: PointerByReference, vararg attributes: String?): Boolean
    fun secret_password_free(password: Pointer)
}

internal class SecretServiceStore(private val name: String, library: String = "libsecret-1.so.0") : SecretStore {

    private val service by lazy { Native.load(library, SecretService::class.java) }

    private val schemaName = cString("io.github.velosobr.menulabs.Session")
    private val attributeName = cString(ATTRIBUTE)
    private val schema = Memory(SCHEMA_SIZE).apply {
        clear()
        setPointer(0, schemaName)
        setPointer(SCHEMA_FIRST_ATTRIBUTE, attributeName)
    }

    override fun read(): String? = calling { error ->
        service.secret_password_lookup_sync(schema, null, error, ATTRIBUTE, name, null)?.let { password ->
            try {
                password.getString(0, Charsets.UTF_8.name())
            } finally {
                service.secret_password_free(password)
            }
        }
    }

    override fun write(secret: String) {
        val wasStored = calling { service.secret_password_store_sync(schema, null, SECRET_LABEL, secret, null, it, ATTRIBUTE, name, null) }
        if (!wasStored) throw SecretStoreException("The Secret Service did not store the session")
    }

    override fun delete() {
        calling { service.secret_password_clear_sync(schema, null, it, ATTRIBUTE, name, null) }
    }

    private inline fun <T> calling(action: (PointerByReference) -> T): T = usingSystemLibrary {
        val error = PointerByReference()
        val answer = action(error)
        if (error.value != null) throw SecretStoreException("The Secret Service is not available")
        answer
    }

    private fun cString(text: String) = Memory(text.length + 1L).apply { setString(0, text) }
}
