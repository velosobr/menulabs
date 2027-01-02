package io.github.velosobr.menulabs.accounts

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID

@Repository
class AccountRepository(private val jdbcClient: JdbcClient) {

    fun insertAccount(account: Account, passwordHash: String, createdAt: Instant): Boolean = jdbcClient.sql(
        """
        INSERT INTO accounts.users (id, name, email, password_hash, created_at) VALUES (?, ?, ?, ?, ?)
        ON CONFLICT (email) DO NOTHING
        """,
    ).params(account.id.value, account.name, account.email, passwordHash, createdAt.atOffset(ZoneOffset.UTC)).update() == 1

    fun findAccount(userId: UserId): Account? =
        jdbcClient.sql("SELECT name, email FROM accounts.users WHERE id = ?")
            .param(userId.value)
            .query { row, _ -> Account(userId, row.getString("name"), row.getString("email")) }
            .optional()
            .orElse(null)

    fun findNames(accountIds: Set<UUID>): Map<UUID, String> =
        jdbcClient.sql("SELECT id, name FROM accounts.users WHERE id IN (:ids)")
            .param("ids", accountIds)
            .query { row, _ -> row.getObject("id", UUID::class.java) to row.getString("name") }
            .list()
            .toMap()

    fun findPasswordHash(userId: UserId): String? =
        jdbcClient.sql("SELECT password_hash FROM accounts.users WHERE id = ?")
            .param(userId.value)
            .query(String::class.java)
            .optional()
            .orElse(null)

    fun lockAccount(email: String): UserId? =
        jdbcClient.sql("SELECT id FROM accounts.users WHERE email = ? FOR NO KEY UPDATE")
            .param(email)
            .query { row, _ -> UserId(row.getObject("id", UUID::class.java)) }
            .optional()
            .orElse(null)

    fun lockPasswordHash(userId: UserId): String? =
        jdbcClient.sql("SELECT password_hash FROM accounts.users WHERE id = ? FOR SHARE")
            .param(userId.value)
            .query(String::class.java)
            .optional()
            .orElse(null)

    fun updatePasswordHash(userId: UserId, passwordHash: String) {
        jdbcClient.sql("UPDATE accounts.users SET password_hash = ? WHERE id = ?").params(passwordHash, userId.value).update()
    }

    fun updateEmail(userId: UserId, email: String) {
        jdbcClient.sql("UPDATE accounts.users SET email = ? WHERE id = ?").params(email, userId.value).update()
    }

    fun findCredentials(email: String): Credentials? =
        jdbcClient.sql("SELECT id, password_hash FROM accounts.users WHERE email = ?")
            .param(email)
            .query { row, _ -> Credentials(UserId(row.getObject("id", UUID::class.java)), row.getString("password_hash")) }
            .optional()
            .orElse(null)
}
