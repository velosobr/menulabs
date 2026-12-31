package io.github.velosobr.menulabs.app.core.domain.session

class StoredSession(val refreshToken: String, val storeId: String?)

/** Keeps the session between two openings of the app, when the system can protect it. */
interface SessionVault {
    suspend fun getSession(): StoredSession?
    suspend fun saveSession(session: StoredSession)
    suspend fun deleteSession()
}
