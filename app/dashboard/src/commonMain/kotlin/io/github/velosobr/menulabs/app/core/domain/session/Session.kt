package io.github.velosobr.menulabs.app.core.domain.session

import io.github.velosobr.menulabs.app.core.domain.ApiError
import io.github.velosobr.menulabs.app.core.domain.ApiResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface SessionState {
    data object Opening : SessionState

    /** @param id Different each time someone signs in. */
    data class SignedIn(val id: Int, val lastStoreId: String?) : SessionState

    /** @param isExpired The server ended the session. */
    data class SignedOut(val isExpired: Boolean) : SessionState
}

/** Lets a request in, only in the session where it started. */
class Access internal constructor(internal val sessionId: Int, val token: String)

/**
 * The only owner of the tokens.
 *
 * @param scope Lives as long as the app, so that a renewal ends even when who asked for it is gone.
 */
class Session(private val api: SessionApi, private val vault: SessionVault, private val scope: CoroutineScope) {

    private class OpenSession(val id: Int, var refreshToken: String, var accessToken: String?, var storeId: String?) {
        var renewal: Deferred<ApiResult<Access>>? = null
    }

    private val _state = MutableStateFlow<SessionState>(SessionState.Opening)
    val state = _state.asStateFlow()

    private val changes = Mutex()
    private var current: OpenSession? = null
    private var lastId = 0

    private val opening = scope.launch {
        changes.withLock {
            val stored = vault.getSession()
            if (stored == null) _state.value = SessionState.SignedOut(isExpired = false) else open(stored, accessToken = null)
        }
    }

    suspend fun signIn(email: String, password: String): ApiResult<Unit> = scope.async {
        opening.join()
        when (val answer = api.signIn(email, password)) {
            is ApiResult.Failure -> answer
            is ApiResult.Success -> changes.withLock {
                val stored = StoredSession(answer.value.refreshToken, storeId = null)
                vault.saveSession(stored)
                open(stored, answer.value.accessToken)
                ApiResult.Success(Unit)
            }
        }
    }.await()

    suspend fun signOut() {
        val closed = scope.async { changes.withLock { current?.also { close(isExpired = false) } } }.await() ?: return
        scope.launch {
            closed.renewal?.join()
            api.signOut(closed.refreshToken)
        }
    }

    suspend fun rememberStore(storeId: String) {
        changes.withLock {
            val session = current ?: return
            session.storeId = storeId
            vault.saveSession(StoredSession(session.refreshToken, storeId))
        }
    }

    suspend fun getAccess(): ApiResult<Access> {
        opening.join()
        return accessOf(sessionId = null, refusedToken = null)
    }

    /** The access to repeat a request that the server refused. */
    suspend fun renewAccess(refused: Access): ApiResult<Access> = accessOf(refused.sessionId, refused.token)

    private suspend fun accessOf(sessionId: Int?, refusedToken: String?): ApiResult<Access> {
        val renewal = changes.withLock {
            val session = current?.takeIf { sessionId == null || it.id == sessionId } ?: return ApiResult.Failure(ApiError.UNAUTHORIZED)
            session.accessToken?.takeIf { it != refusedToken }?.let { return ApiResult.Success(Access(session.id, it)) }
            session.renewal?.takeIf { it.isActive } ?: scope.async { renew(session) }.also { session.renewal = it }
        }
        return renewal.await()
    }

    private suspend fun renew(session: OpenSession): ApiResult<Access> {
        val answer = api.renewSession(session.refreshToken)
        return changes.withLock {
            val isOpen = session === current
            when (answer) {
                is ApiResult.Failure -> {
                    if (isOpen && answer.error == ApiError.UNAUTHORIZED) close(isExpired = true)
                    answer
                }
                is ApiResult.Success -> {
                    session.refreshToken = answer.value.refreshToken
                    if (!isOpen) return ApiResult.Failure(ApiError.UNAUTHORIZED)
                    vault.saveSession(StoredSession(session.refreshToken, session.storeId))
                    session.accessToken = answer.value.accessToken
                    ApiResult.Success(Access(session.id, answer.value.accessToken))
                }
            }
        }
    }

    private fun open(stored: StoredSession, accessToken: String?) {
        val session = OpenSession(++lastId, stored.refreshToken, accessToken, stored.storeId)
        current = session
        _state.value = SessionState.SignedIn(session.id, session.storeId)
    }

    private suspend fun close(isExpired: Boolean) {
        current = null
        _state.value = SessionState.SignedOut(isExpired)
        vault.deleteSession()
    }
}
