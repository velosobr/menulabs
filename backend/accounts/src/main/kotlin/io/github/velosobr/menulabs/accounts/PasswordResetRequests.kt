package io.github.velosobr.menulabs.accounts

import org.slf4j.LoggerFactory
import org.springframework.core.retry.RetryException
import org.springframework.stereotype.Service
import org.springframework.transaction.support.TransactionOperations
import java.time.Duration
import java.time.Instant

private val LINK_LIFETIME: Duration = Duration.ofHours(1)
private const val MAX_LINKS = 3

@Service
class PasswordResetRequests(
    private val accountRepository: AccountRepository,
    private val tokenRepository: PasswordResetTokenRepository,
    private val transactions: TransactionOperations,
    private val emailQueue: EmailQueue,
    private val dashboardAddress: DashboardAddress,
) {

    private val logger = LoggerFactory.getLogger(javaClass)

    /** Returns before looking for the account. */
    fun requestLink(email: String) = emailQueue.runLater { sendLink(normalizeEmail(email)) }

    private fun sendLink(email: String) {
        val token = createToken(email) ?: return
        try {
            emailQueue.deliver(passwordResetEmail(email, dashboardAddress.resetPasswordUrl(token)))
        } catch (failure: RetryException) {
            tokenRepository.deleteToken(hashOf(token))
            logger.error("The e-mail of a password reset was not sent", failure.cause)
        }
    }

    private fun createToken(email: String): String? = transactions.execute {
        accountRepository.lockAccount(email)?.let { userId ->
            val now = Instant.now()
            tokenRepository.deleteExpiredTokens(userId, now)
            if (tokenRepository.countTokens(userId) >= MAX_LINKS) return@let null
            newPasswordResetToken().also { tokenRepository.insertToken(hashOf(it), userId, expiresAt = now + LINK_LIFETIME) }
        }
    }
}
