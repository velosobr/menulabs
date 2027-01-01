package io.github.velosobr.menulabs.admin

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.time.OffsetDateTime
import java.util.UUID

@Repository
class OperationRepository(private val jdbcClient: JdbcClient) {

    fun insertOperation(operation: Operation) {
        jdbcClient.sql("INSERT INTO admin.operations (id, administrator_id, type, store_id, account_id, reason) VALUES (?, ?, ?, ?, ?, ?)")
            .param(operation.id)
            .param(operation.administratorId)
            .param(operation.type.name)
            .param(operation.storeId)
            .param(operation.accountId)
            .param(operation.reason?.name)
            .update()
    }

    fun findLatestOperations(limit: Int): List<RecordedOperation> =
        jdbcClient.sql("SELECT * FROM admin.operations ORDER BY performed_at DESC, id LIMIT ?")
            .param(limit)
            .query { row, _ ->
                RecordedOperation(
                    id = row.getObject("id", UUID::class.java),
                    performedAt = row.getObject("performed_at", OffsetDateTime::class.java).toInstant(),
                    administratorId = row.getObject("administrator_id", UUID::class.java),
                    type = row.getString("type"),
                    storeId = row.getObject("store_id", UUID::class.java),
                    accountId = row.getObject("account_id", UUID::class.java),
                    reason = row.getString("reason"),
                )
            }
            .list()
}
