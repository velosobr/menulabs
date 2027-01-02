package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.util.UUID

class SavedRequest(val orderId: UUID, val hash: ByteArray?)

@Repository
class OrderKeyRepository(private val jdbcClient: JdbcClient) {

    /** Waits for another request with the same key, until the end of its transaction. */
    fun lockKey(storeId: StoreId, key: UUID) {
        jdbcClient.waitForLock {
            sql("SELECT pg_advisory_xact_lock(hashtextextended(?, 0))").param("${storeId.value} $key").query { _, _ -> }.list()
        }
    }

    fun findSavedRequest(storeId: StoreId, key: UUID): SavedRequest? =
        jdbcClient.sql("SELECT id, request_hash FROM orders.orders WHERE store_id = ? AND idempotency_key = ?")
            .params(storeId.value, key)
            .query { row, _ -> SavedRequest(row.getObject("id", UUID::class.java), row.getBytes("request_hash")) }
            .optional()
            .orElse(null)
}
