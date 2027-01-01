package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.api.ProblemException
import org.springframework.context.ApplicationEventPublisher
import org.springframework.dao.DuplicateKeyException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.event.TransactionalEventListener
import java.time.Duration
import java.time.Instant

private val WAIT: Duration = Duration.ofDays(3)

// Not a data class: its text would show the e-mail.
class EmailChangeStarted(val currentEmail: String)

@Service
class EmailChanges(
    private val accountRepository: AccountRepository,
    private val emailChangeRepository: EmailChangeRepository,
    private val tokenRepository: PasswordResetTokenRepository,
    private val sessionRepository: SessionRepository,
    private val emailQueue: EmailQueue,
    private val eventPublisher: ApplicationEventPublisher,
) {

    @Transactional
    fun startChange(userId: UserId, newEmail: String) {
        val account = accountRepository.findAccount(userId) ?: throw notFound()
        val change = EmailChange(normalizeEmail(newEmail), allowedAt = Instant.now() + WAIT)
        if (accountRepository.findCredentials(change.newEmail) != null) throw emailUnavailable()
        if (!emailChangeRepository.insertChange(userId, change)) throw ProblemException(HttpStatus.CONFLICT, "EMAIL_CHANGE_PENDING")
        eventPublisher.publishEvent(EmailChangeStarted(account.email))
    }

    @Transactional
    fun finishChange(userId: UserId) {
        val account = accountRepository.findAccount(userId) ?: throw notFound()
        accountRepository.lockAccount(account.email)
        val change = emailChangeRepository.findChange(userId) ?: throw notFound()
        if (change.allowedAt > Instant.now()) throw ProblemException(HttpStatus.CONFLICT, "EMAIL_CHANGE_TOO_EARLY")
        try {
            accountRepository.updateEmail(userId, change.newEmail)
        } catch (_: DuplicateKeyException) {
            throw emailUnavailable()
        }
        emailChangeRepository.deleteChange(userId)
        tokenRepository.deleteTokens(userId)
        sessionRepository.deleteSessions(userId)
        eventPublisher.publishEvent(RecoveryLinkAsked(change.newEmail))
    }

    @Transactional
    fun cancelChange(userId: UserId) {
        if (!emailChangeRepository.deleteChange(userId)) throw notFound()
    }

    @TransactionalEventListener
    fun warnCurrentAddress(started: EmailChangeStarted) = emailQueue.runLater { emailQueue.deliver(emailChangeWarning(started.currentEmail)) }

    private fun notFound() = ProblemException(HttpStatus.NOT_FOUND, "NOT_FOUND")
}

private fun emailChangeWarning(recipient: String) = noticeEmail(
    recipient,
    subject = "Pediram para trocar o e-mail da sua conta no MenuLabs",
    heading = "Pediram para trocar o e-mail da sua conta",
    paragraphs = listOf(
        "A equipe do MenuLabs recebeu um pedido para trocar o e-mail da sua conta. A troca pode acontecer daqui a 3 dias. Depois dela, este endereço não entra mais na conta.",
        "Não foi você? Abra o painel, toque em “Esqueci minha senha” e crie uma nova senha com o link que chegar aqui. Isso cancela a troca.",
    ),
    footer = "Foi você? Não precisa fazer nada.",
)
