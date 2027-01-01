package io.github.velosobr.menulabs.admin

import io.github.velosobr.menulabs.common.access.SensitiveAction
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.security.Principal
import java.util.UUID

// Not a data class: its text would show the e-mail.
class RecoveryLinkRequest(@field:NotBlank @field:Email @field:Size(max = 254) val email: String)

data class OperationsResponse(val operations: List<RecordedOperation>)

@RestController
@RequestMapping("/admin")
class AdminController(private val accountOperations: AccountOperations, private val operationRecord: OperationRecord) {

    @SensitiveAction
    @GetMapping("/operations")
    fun getOperations() = OperationsResponse(operationRecord.findLatestOperations())

    @SensitiveAction
    @PostMapping("/recovery-links")
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun sendRecoveryLink(administrator: Principal, @Valid @RequestBody request: RecoveryLinkRequest) =
        accountOperations.sendRecoveryLink(administrator.id, request.email)

    private val Principal.id: UUID get() = UUID.fromString(name)
}
