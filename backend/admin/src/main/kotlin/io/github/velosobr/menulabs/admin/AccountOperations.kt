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
    fun sendRecoveryLink(administratorId: UUID, email: String) {
        val accountId = accountSupport.findAccountId(email) ?: throw notFound()
        operationRecord.recordOperation(Operation(administratorId, OperationType.RECOVERY_LINK, accountId = accountId))
        accountSupport.sendRecoveryLink(email)
    }
}

internal fun notFound() = ProblemException(HttpStatus.NOT_FOUND, "NOT_FOUND")
