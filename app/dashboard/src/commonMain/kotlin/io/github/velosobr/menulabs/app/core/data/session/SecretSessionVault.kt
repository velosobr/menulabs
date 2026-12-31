package io.github.velosobr.menulabs.app.core.data.session

import io.github.velosobr.menulabs.app.core.data.apiJson
import io.github.velosobr.menulabs.app.core.data.secret.SecretStore
import io.github.velosobr.menulabs.app.core.data.secret.SecretStoreException
import io.github.velosobr.menulabs.app.core.domain.session.SessionVault
import io.github.velosobr.menulabs.app.core.domain.session.StoredSession
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException

internal class SecretSessionVault(private val store: SecretStore, private val dispatcher: CoroutineDispatcher) : SessionVault {

    override suspend fun getSession(): StoredSession? = unlessUnavailable {
        store.read()?.let { apiJson.decodeFromString<StoredSessionDto>(it).toDomain() }
    }

    override suspend fun saveSession(session: StoredSession) {
        unlessUnavailable { store.write(apiJson.encodeToString(session.toDto())) }
    }

    override suspend fun deleteSession() {
        unlessUnavailable { store.delete() }
    }

    private suspend fun <T> unlessUnavailable(action: () -> T): T? = withContext(dispatcher) {
        try {
            action()
        } catch (_: SecretStoreException) {
            null
        } catch (_: SerializationException) {
            null
        }
    }
}
