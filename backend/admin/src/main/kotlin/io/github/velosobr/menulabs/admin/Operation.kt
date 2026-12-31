package io.github.velosobr.menulabs.admin

import java.time.Instant
import java.util.UUID

enum class OperationType { BLOCK_STORE, CANCEL_EMAIL_CHANGE, FINISH_EMAIL_CHANGE, RECOVERY_LINK, START_EMAIL_CHANGE, UNBLOCK_STORE }

/** A closed list, because a text could have personal data. */
enum class BlockReason { FRAUD, ILLEGAL_CONTENT, STOLEN_ACCESS, OWNER_REQUEST, OTHER }

data class Operation(
    val administratorId: UUID,
    val type: OperationType,
    val storeId: UUID? = null,
    val accountId: UUID? = null,
    val reason: BlockReason? = null,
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
