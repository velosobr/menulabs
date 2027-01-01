package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class StoreMemberRepository(private val jdbcClient: JdbcClient) {

    /** Makes the simultaneous stores of the same account wait for each other, until the end of the transaction. */
    fun lockStoresOf(userId: UserId) {
        jdbcClient.sql("SELECT pg_advisory_xact_lock(hashtextextended(?, 0))")
            .param("stores of ${userId.value}")
            .query { _, _ -> true }
            .single()
    }

    fun countOwnedStores(userId: UserId): Int =
        jdbcClient.sql("SELECT count(*) FROM accounts.store_members WHERE user_id = ? AND role = ?")
            .params(userId.value, StoreRole.OWNER.name)
            .query(Int::class.java)
            .single()

    fun insertOwner(userId: UserId, storeId: StoreId) {
        jdbcClient.sql("INSERT INTO accounts.store_members (user_id, store_id, role) VALUES (?, ?, ?) ON CONFLICT DO NOTHING")
            .params(userId.value, storeId.value, StoreRole.OWNER.name)
            .update()
    }

    fun existsMember(userId: UserId, storeId: StoreId): Boolean =
        jdbcClient.sql("SELECT EXISTS (SELECT FROM accounts.store_members WHERE user_id = ? AND store_id = ?)")
            .params(userId.value, storeId.value)
            .query(Boolean::class.java)
            .single()

    fun findOwnerEmails(storeId: StoreId): List<String> =
        jdbcClient.sql("SELECT u.email FROM accounts.store_members m JOIN accounts.users u ON u.id = m.user_id WHERE m.store_id = ? AND m.role = ?")
            .params(storeId.value, StoreRole.OWNER.name)
            .query(String::class.java)
            .list()
            .filterNotNull()

    fun findMemberships(userId: UserId): List<StoreMembership> =
        jdbcClient.sql("SELECT store_id, role FROM accounts.store_members WHERE user_id = ? ORDER BY store_id")
            .param(userId.value)
            .query { row, _ -> StoreMembership(StoreId(row.getObject("store_id", UUID::class.java)), StoreRole.valueOf(row.getString("role"))) }
            .list()
}
