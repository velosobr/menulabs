package io.github.velosobr.menulabs.accounts

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset

// Not a data class: its text would show the e-mail.
class EmailChange(val newEmail: String, val allowedAt: Instant)

@Repository
class EmailChangeRepository(private val jdbcClient: JdbcClient) {

    fun insertChange(userId: UserId, change: EmailChange): Boolean =
        jdbcClient.sql("INSERT INTO accounts.email_changes (user_id, new_email, allowed_at) VALUES (?, ?, ?) ON CONFLICT DO NOTHING")
            .params(userId.value, change.newEmail, change.allowedAt.atOffset(ZoneOffset.UTC))
            .update() == 1

    fun findChange(userId: UserId): EmailChange? =
        jdbcClient.sql("SELECT new_email, allowed_at FROM accounts.email_changes WHERE user_id = ?")
            .param(userId.value)
            .query { row, _ -> EmailChange(row.getString("new_email"), row.getObject("allowed_at", OffsetDateTime::class.java).toInstant()) }
            .optional()
            .orElse(null)

    fun deleteChange(userId: UserId): Boolean =
        jdbcClient.sql("DELETE FROM accounts.email_changes WHERE user_id = ?").param(userId.value).update() == 1
}
