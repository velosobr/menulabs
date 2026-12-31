package io.github.velosobr.menulabs.admin

import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class StoreBlockRepository(private val jdbcClient: JdbcClient) {

    fun existsBlock(storeId: StoreId): Boolean =
        jdbcClient.sql("SELECT EXISTS (SELECT FROM admin.store_blocks WHERE store_id = ?)")
            .param(storeId.value)
            .query(Boolean::class.java)
            .single()

    fun insertBlock(storeId: StoreId, reason: BlockReason): Boolean =
        jdbcClient.sql("INSERT INTO admin.store_blocks (store_id, reason) VALUES (?, ?) ON CONFLICT DO NOTHING")
            .params(storeId.value, reason.name)
            .update() == 1

    fun deleteBlock(storeId: StoreId): Boolean =
        jdbcClient.sql("DELETE FROM admin.store_blocks WHERE store_id = ?").param(storeId.value).update() == 1
}
