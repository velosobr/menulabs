package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.access.AccountSupport
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionalEventListener
import java.util.UUID

// Not a data class: its text would show the e-mail.
class RecoveryLinkAsked(val email: String)

@Component
class AccountHelp(
    private val accountRepository: AccountRepository,
    private val passwordResetRequests: PasswordResetRequests,
    private val eventPublisher: ApplicationEventPublisher,
) : AccountSupport {

    override fun findAccountId(email: String): UUID? = accountRepository.findCredentials(normalizeEmail(email))?.userId?.value

    override fun sendRecoveryLink(email: String) = eventPublisher.publishEvent(RecoveryLinkAsked(email))

    @TransactionalEventListener
    fun requestLink(asked: RecoveryLinkAsked) = passwordResetRequests.requestLink(asked.email)
}
