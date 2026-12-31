package io.github.velosobr.menulabs.app.session

import io.github.velosobr.menulabs.app.core.data.secret.SecretStore
import io.github.velosobr.menulabs.app.core.data.secret.SecretStoreException

internal class FakeSecretStore(var secret: String? = null) : SecretStore {

    var isAvailable = true

    override fun read(): String? = secret.also { checkAvailable() }

    override fun write(secret: String) {
        checkAvailable()
        this.secret = secret
    }

    override fun delete() {
        checkAvailable()
        secret = null
    }

    private fun checkAvailable() {
        if (!isAvailable) throw SecretStoreException("unavailable")
    }
}
