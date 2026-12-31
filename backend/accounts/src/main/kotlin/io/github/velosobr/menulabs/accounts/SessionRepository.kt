package io.github.velosobr.menulabs.accounts

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

class Session(
    val id: UUID,
    val userId: UserId,
    val authenticatedAt: Instant,
    val expiresAt: Instant,
    val lastUsedTokenHash: ByteArray? = null,
)

class StoredRefreshToken(val hash: ByteArray, val sessionId: UUID, val previousHash: ByteArray?, val createdAt: Instant)

@Repository
class SessionRepository(private val jdbcClient: JdbcClient) {

    fun insertSession(session: Session) {
        jdbcClient.sql("INSERT INTO accounts.sessions (id, user_id, authenticated_at, expires_at) VALUES (?, ?, ?, ?)")
            .params(session.id, session.userId.value, session.authenticatedAt.atUtc(), session.expiresAt.atUtc())
            .update()
    }

    fun existsActiveSession(sessionId: UUID, userId: UserId, now: Instant): Boolean =
        jdbcClient.sql("SELECT EXISTS (SELECT FROM accounts.sessions WHERE id = ? AND user_id = ? AND expires_at > ?)")
            .params(sessionId, userId.value, now.atUtc())
            .query(Boolean::class.java)
            .single()

    fun findSessionForUpdate(sessionId: UUID): Session? =
        jdbcClient.sql("SELECT * FROM accounts.sessions WHERE id = ? FOR UPDATE")
            .param(sessionId)
            .query { row, _ -> row.toSession() }
            .optional()
            .orElse(null)

    fun updateSession(sessionId: UUID, lastUsedTokenHash: ByteArray, expiresAt: Instant) {
        jdbcClient.sql("UPDATE accounts.sessions SET last_used_token_hash = ?, expires_at = ? WHERE id = ?")
            .params(lastUsedTokenHash, expiresAt.atUtc(), sessionId)
            .update()
    }

    fun updateAuthenticatedAt(sessionId: UUID, authenticatedAt: Instant): Session? =
        jdbcClient.sql("UPDATE accounts.sessions SET authenticated_at = ? WHERE id = ? RETURNING *")
            .params(authenticatedAt.atUtc(), sessionId)
            .query { row, _ -> row.toSession() }
            .optional()
            .orElse(null)

    fun deleteSession(sessionId: UUID) {
        jdbcClient.sql("DELETE FROM accounts.sessions WHERE id = ?").param(sessionId).update()
    }

    fun deleteSessions(userId: UserId) {
        jdbcClient.sql("DELETE FROM accounts.sessions WHERE user_id = ?").param(userId.value).update()
    }

    fun deleteExpiredSessions(userId: UserId, now: Instant) {
        jdbcClient.sql("DELETE FROM accounts.sessions WHERE user_id = ? AND expires_at <= ?").params(userId.value, now.atUtc()).update()
    }

    fun insertRefreshToken(token: StoredRefreshToken) {
        jdbcClient.sql("INSERT INTO accounts.refresh_tokens (token_hash, session_id, previous_hash, created_at) VALUES (?, ?, ?, ?)")
            .param(token.hash)
            .param(token.sessionId)
            .param(token.previousHash)
            .param(token.createdAt.atUtc())
            .update()
    }

    fun findRefreshToken(hash: ByteArray): StoredRefreshToken? =
        jdbcClient.sql("SELECT session_id, previous_hash, created_at FROM accounts.refresh_tokens WHERE token_hash = ?")
            .param(hash)
            .query { row, _ ->
                StoredRefreshToken(hash, row.getObject("session_id", UUID::class.java), row.getBytes("previous_hash"), row.getInstant("created_at"))
            }
            .optional()
            .orElse(null)

    fun deleteOldRefreshTokens(sessionId: UUID, createdBefore: Instant, except: ByteArray) {
        jdbcClient.sql("DELETE FROM accounts.refresh_tokens WHERE session_id = ? AND created_at < ? AND token_hash <> ?")
            .params(sessionId, createdBefore.atUtc(), except)
            .update()
    }
}

private fun ResultSet.toSession() = Session(
    id = getObject("id", UUID::class.java),
    userId = UserId(getObject("user_id", UUID::class.java)),
    authenticatedAt = getInstant("authenticated_at"),
    expiresAt = getInstant("expires_at"),
    lastUsedTokenHash = getBytes("last_used_token_hash"),
)

private fun ResultSet.getInstant(column: String): Instant = getObject(column, OffsetDateTime::class.java).toInstant()

private fun Instant.atUtc() = atOffset(ZoneOffset.UTC)
