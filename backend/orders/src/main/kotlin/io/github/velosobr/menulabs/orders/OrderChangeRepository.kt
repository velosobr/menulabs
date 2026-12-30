package io.github.velosobr.menulabs.orders

import io.github.velosobr.menulabs.common.store.StoreId
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.util.UUID

data class RecordedChange(val sequence: Long, val orderId: UUID)

@Repository
class OrderChangeRepository(private val jdbcClient: JdbcClient) {

    // The lock on the counter lasts until the commit, so the sequence has no gaps and follows the order of the commits.
    fun insertChange(storeId: StoreId, orderId: UUID) {
        val inserted = jdbcClient.sql(
            """
            WITH counter AS (
                UPDATE orders.store_counters SET last_change = last_change + 1 WHERE store_id = ? RETURNING store_id, last_change
            )
            INSERT INTO orders.order_changes (store_id, sequence, order_id) SELECT store_id, last_change, ? FROM counter
            """,
        ).params(storeId.value, orderId).update()
        check(inserted == 1) { "The store has no counter" }
    }

    fun findLastSequence(storeId: StoreId): Long =
        jdbcClient.sql("SELECT coalesce((SELECT last_change FROM orders.store_counters WHERE store_id = ?), 0)")
            .param(storeId.value)
            .query(Long::class.java)
            .single()

    fun findChangesAfter(storeId: StoreId, sequence: Long, limit: Int): List<RecordedChange> = jdbcClient.sql(
        """
        SELECT sequence, order_id FROM orders.order_changes
        WHERE store_id = ? AND sequence > ? ORDER BY sequence LIMIT ?
        """,
    )
        .params(storeId.value, sequence, limit)
        .query { row, _ -> RecordedChange(row.getLong("sequence"), row.getObject("order_id", UUID::class.java)) }
        .list()
}
