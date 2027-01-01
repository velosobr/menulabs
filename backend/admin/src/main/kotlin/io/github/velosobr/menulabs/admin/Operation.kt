package io.github.velosobr.menulabs.admin

import java.time.Instant
import java.util.UUID

enum class OperationType { RECOVERY_LINK }

data class Operation(
    val administratorId: UUID,
    val type: OperationType,
    val storeId: UUID? = null,
    val accountId: UUID? = null,
    val id: UUID = UUID.randomUUID(),
)

data class RecordedOperation(
    val id: UUID,
    val performedAt: Instant,
    val administratorId: UUID,
    val type: String,
    val storeId: UUID?,
    val accountId: UUID?,
    val reason: String?,
)
