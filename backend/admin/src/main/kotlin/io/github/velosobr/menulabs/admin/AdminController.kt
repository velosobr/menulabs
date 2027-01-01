package io.github.velosobr.menulabs.admin

import io.github.velosobr.menulabs.common.access.SensitiveAction
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.security.Principal
import java.util.UUID

// Not data classes: their text would show the e-mail.
class PersonRequest(@field:NotBlank @field:Email @field:Size(max = 254) val email: String)

class EmailChangeRequest(
    @field:NotBlank @field:Email @field:Size(max = 254) val email: String,
    @field:NotBlank @field:Email @field:Size(max = 254) val newEmail: String,
)

data class BlockRequest(val reason: BlockReason)

data class OperationsResponse(val operations: List<RecordedOperation>)

@RestController
@RequestMapping("/admin")
class AdminController(
    private val accountOperations: AccountOperations,
    private val storeOperations: StoreOperations,
    private val operationRecord: OperationRecord,
) {

    @SensitiveAction
    @GetMapping("/operations")
    fun getOperations() = OperationsResponse(operationRecord.findLatestOperations())

    @SensitiveAction
    @PostMapping("/recovery-links")
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun sendRecoveryLink(administrator: Principal, @Valid @RequestBody request: PersonRequest) =
        accountOperations.sendRecoveryLink(administrator.id, request.email)

    @SensitiveAction
    @PostMapping("/email-changes")
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun startEmailChange(administrator: Principal, @Valid @RequestBody request: EmailChangeRequest) =
        accountOperations.startEmailChange(administrator.id, request.email, request.newEmail)

    @SensitiveAction
    @PostMapping("/email-changes/finish")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun finishEmailChange(administrator: Principal, @Valid @RequestBody request: PersonRequest) =
        accountOperations.finishEmailChange(administrator.id, request.email)

    @SensitiveAction
    @PostMapping("/email-changes/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun cancelEmailChange(administrator: Principal, @Valid @RequestBody request: PersonRequest) =
        accountOperations.cancelEmailChange(administrator.id, request.email)

    @SensitiveAction
    @GetMapping("/stores/{slug}")
    fun getStore(@PathVariable slug: String): FoundStore = storeOperations.findStore(slug)

    @SensitiveAction
    @PostMapping("/stores/{slug}/block")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun blockStore(administrator: Principal, @PathVariable slug: String, @RequestBody request: BlockRequest) =
        storeOperations.blockStore(administrator.id, slug, request.reason)

    @SensitiveAction
    @PostMapping("/stores/{slug}/unblock")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun unblockStore(administrator: Principal, @PathVariable slug: String) = storeOperations.unblockStore(administrator.id, slug)

    private val Principal.id: UUID get() = UUID.fromString(name)
}
