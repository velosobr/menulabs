package io.github.velosobr.menulabs.admin

import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.event.TransactionalEventListener

private const val LATEST_OPERATIONS = 100

@Service
class OperationRecord(private val operationRepository: OperationRepository, private val eventPublisher: ApplicationEventPublisher) {

    private val logger = LoggerFactory.getLogger(javaClass)

    /** Call it in the transaction of the operation, so that neither exists without the other. */
    @Transactional(propagation = Propagation.MANDATORY)
    fun recordOperation(operation: Operation) {
        operationRepository.insertOperation(operation)
        eventPublisher.publishEvent(operation)
    }

    fun findLatestOperations(): List<RecordedOperation> = operationRepository.findLatestOperations(LATEST_OPERATIONS)

    @TransactionalEventListener
    fun logOperation(operation: Operation) {
        logger.info("Administrative operation recorded: {}", operation)
    }
}
