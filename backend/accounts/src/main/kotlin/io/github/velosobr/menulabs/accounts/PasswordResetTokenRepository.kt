package io.github.velosobr.menulabs.accounts

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID

@Repository
class PasswordResetTokenRepository(private val jdbcClient: JdbcClient) {

    fun insertToken(hash: ByteArray, userId: UserId, expiresAt: Instant) {
        jdbcClient.sql("INSERT INTO accounts.password_reset_tokens (token_hash, user_id, expires_at) VALUES (?, ?, ?)")
            .params(hash, userId.value, expiresAt.atOffset(ZoneOffset.UTC))
            .update()
    }

    fun countTokens(userId: UserId): Int =
        jdbcClient.sql("SELECT count(*) FROM accounts.password_reset_tokens WHERE user_id = ?")
            .param(userId.value)
            .query(Int::class.java)
            .single()

    fun findTokenOwner(hash: ByteArray, now: Instant): UserId? =
        jdbcClient.sql("SELECT user_id FROM accounts.password_reset_tokens WHERE token_hash = ? AND expires_at > ?")
            .params(hash, now.atOffset(ZoneOffset.UTC))
            .query { row, _ -> UserId(row.getObject("user_id", UUID::class.java)) }
            .optional()
            .orElse(null)

    fun deleteToken(hash: ByteArray) {
        jdbcClient.sql("DELETE FROM accounts.password_reset_tokens WHERE token_hash = ?").param(hash).update()
    }

    fun deleteTokens(userId: UserId) {
        jdbcClient.sql("DELETE FROM accounts.password_reset_tokens WHERE user_id = ?").param(userId.value).update()
    }

    fun deleteExpiredTokens(userId: UserId, now: Instant) {
        jdbcClient.sql("DELETE FROM accounts.password_reset_tokens WHERE user_id = ? AND expires_at <= ?")
            .params(userId.value, now.atOffset(ZoneOffset.UTC))
            .update()
    }
}
