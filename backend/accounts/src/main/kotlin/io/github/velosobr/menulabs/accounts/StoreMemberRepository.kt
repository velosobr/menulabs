package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class StoreMemberRepository(private val jdbcClient: JdbcClient) {

    fun insertOwner(userId: UserId, storeId: StoreId) {
        jdbcClient.sql("INSERT INTO accounts.store_members (user_id, store_id, role) VALUES (?, ?, ?)")
            .params(userId.value, storeId.value, StoreRole.OWNER.name)
            .update()
    }

    fun findMemberships(userId: UserId): List<StoreMembership> =
        jdbcClient.sql("SELECT store_id, role FROM accounts.store_members WHERE user_id = ? ORDER BY store_id")
            .param(userId.value)
            .query { row, _ -> StoreMembership(StoreId(row.getObject("store_id", UUID::class.java)), StoreRole.valueOf(row.getString("role"))) }
            .list()
}
