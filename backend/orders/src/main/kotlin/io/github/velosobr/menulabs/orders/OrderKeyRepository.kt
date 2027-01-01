package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.http.HttpStatus
import org.springframework.jdbc.UncategorizedSQLException
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.util.UUID

// The BFF gives up after 5 seconds.
private const val MAX_WAIT = "3s"
private const val LOCK_NOT_AVAILABLE = "55P03"

class SavedRequest(val orderId: UUID, val hash: ByteArray?)

@Repository
class OrderKeyRepository(private val jdbcClient: JdbcClient) {

    /** Waits for another request with the same key, until the end of its transaction. */
    fun lockKey(storeId: StoreId, key: UUID) {
        limitLockWait(MAX_WAIT)
        try {
            jdbcClient.sql("SELECT pg_advisory_xact_lock(hashtextextended(?, 0))").param("${storeId.value} $key").query { _, _ -> }.list()
        } catch (ex: UncategorizedSQLException) {
            throw if (ex.sqlException?.sqlState == LOCK_NOT_AVAILABLE) ProblemException(HttpStatus.CONFLICT, "REQUEST_IN_PROGRESS") else ex
        }
        limitLockWait("0")
    }

    fun findSavedRequest(storeId: StoreId, key: UUID): SavedRequest? =
        jdbcClient.sql("SELECT id, request_hash FROM orders.orders WHERE store_id = ? AND idempotency_key = ?")
            .params(storeId.value, key)
            .query { row, _ -> SavedRequest(row.getObject("id", UUID::class.java), row.getBytes("request_hash")) }
            .optional()
            .orElse(null)

    private fun limitLockWait(limit: String) {
        jdbcClient.sql("SELECT set_config('lock_timeout', ?, true)").param(limit).query(String::class.java).single()
    }
}
