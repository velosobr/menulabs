package io.github.velosobr.menulabs.accounts

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID

class Session(val id: UUID, val userId: UserId, val authenticatedAt: Instant, val expiresAt: Instant)

@Repository
class SessionRepository(private val jdbcClient: JdbcClient) {

    fun insertSession(session: Session) {
        jdbcClient.sql("INSERT INTO accounts.sessions (id, user_id, authenticated_at, expires_at) VALUES (?, ?, ?, ?)")
            .params(session.id, session.userId.value, session.authenticatedAt.atUtc(), session.expiresAt.atUtc())
            .update()
    }

    fun insertRefreshToken(sessionId: UUID, tokenHash: ByteArray, createdAt: Instant) {
        jdbcClient.sql("INSERT INTO accounts.refresh_tokens (token_hash, session_id, created_at) VALUES (?, ?, ?)")
            .params(tokenHash, sessionId, createdAt.atUtc())
            .update()
    }

    fun existsActiveSession(sessionId: UUID, userId: UserId, now: Instant): Boolean =
        jdbcClient.sql("SELECT EXISTS (SELECT FROM accounts.sessions WHERE id = ? AND user_id = ? AND expires_at > ?)")
            .params(sessionId, userId.value, now.atUtc())
            .query(Boolean::class.java)
            .single()

    fun deleteExpiredSessions(userId: UserId, now: Instant) {
        jdbcClient.sql("DELETE FROM accounts.sessions WHERE user_id = ? AND expires_at <= ?").params(userId.value, now.atUtc()).update()
    }
}

private fun Instant.atUtc() = atOffset(ZoneOffset.UTC)
