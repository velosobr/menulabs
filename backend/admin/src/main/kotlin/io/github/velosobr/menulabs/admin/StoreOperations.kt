package io.github.velosobr.menulabs.admin

import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.store.StoreBlockChanged
import io.github.velosobr.menulabs.common.store.StoreBlocks
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreLinks
import io.github.velosobr.menulabs.common.store.StoreNames
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.springframework.context.ApplicationEventPublisher
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import java.util.UUID

data class FoundStore(val id: UUID, val name: String, val blocked: Boolean)

@Service
class StoreOperations(
    private val storeTransactions: StoreTransactions,
    private val storeBlocks: StoreBlocks,
    private val storeBlockRepository: StoreBlockRepository,
    private val storeLinks: StoreLinks,
    private val storeNames: StoreNames,
    private val operationRecord: OperationRecord,
    private val eventPublisher: ApplicationEventPublisher,
) {

    fun findStore(slug: String): FoundStore {
        val storeId = storeIdOf(slug)
        val name = storeNames.findStoreName(storeId) ?: throw notFound()
        return FoundStore(storeId.value, name, storeBlocks.isBlocked(storeId))
    }

    fun blockStore(administratorId: UUID, slug: String, reason: BlockReason) {
        val storeId = storeIdOf(slug)
        storeTransactions.inStore(storeId) {
            if (!storeBlockRepository.insertBlock(storeId, reason)) throw ProblemException(HttpStatus.CONFLICT, "STORE_ALREADY_BLOCKED")
            operationRecord.recordOperation(Operation(administratorId, OperationType.BLOCK_STORE, storeId = storeId.value, reason = reason))
            eventPublisher.publishEvent(StoreBlockChanged(storeId, blocked = true))
        }
    }

    fun unblockStore(administratorId: UUID, slug: String) {
        val storeId = storeIdOf(slug)
        storeTransactions.inStore(storeId) {
            if (!storeBlockRepository.deleteBlock(storeId)) throw ProblemException(HttpStatus.CONFLICT, "STORE_NOT_BLOCKED")
            operationRecord.recordOperation(Operation(administratorId, OperationType.UNBLOCK_STORE, storeId = storeId.value))
            eventPublisher.publishEvent(StoreBlockChanged(storeId, blocked = false))
        }
    }

    private fun storeIdOf(slug: String): StoreId = storeLinks.findStoreId(slug) ?: throw notFound()
}
