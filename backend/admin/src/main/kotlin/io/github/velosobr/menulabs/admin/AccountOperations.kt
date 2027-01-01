package io.github.velosobr.menulabs.admin

import io.github.velosobr.menulabs.common.access.AccountSupport
import io.github.velosobr.menulabs.common.api.ProblemException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class AccountOperations(private val accountSupport: AccountSupport, private val operationRecord: OperationRecord) {

    @Transactional
    fun sendRecoveryLink(administratorId: UUID, email: String) = perform(administratorId, OperationType.RECOVERY_LINK, email) {
        accountSupport.sendRecoveryLink(email)
    }

    @Transactional
    fun startEmailChange(administratorId: UUID, email: String, newEmail: String) =
        perform(administratorId, OperationType.START_EMAIL_CHANGE, email) { accountSupport.startEmailChange(it, newEmail) }

    @Transactional
    fun finishEmailChange(administratorId: UUID, email: String) =
        perform(administratorId, OperationType.FINISH_EMAIL_CHANGE, email, accountSupport::finishEmailChange)

    @Transactional
    fun cancelEmailChange(administratorId: UUID, email: String) =
        perform(administratorId, OperationType.CANCEL_EMAIL_CHANGE, email, accountSupport::cancelEmailChange)

    private fun perform(administratorId: UUID, type: OperationType, email: String, operation: (UUID) -> Unit) {
        val accountId = accountSupport.findAccountId(email) ?: throw notFound()
        operation(accountId)
        operationRecord.recordOperation(Operation(administratorId, type, accountId = accountId))
    }
}

internal fun notFound() = ProblemException(HttpStatus.NOT_FOUND, "NOT_FOUND")
