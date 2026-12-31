package io.github.velosobr.menulabs.accounts

import jakarta.annotation.PreDestroy
import org.slf4j.LoggerFactory
import org.springframework.core.retry.RetryException
import org.springframework.core.retry.RetryPolicy
import org.springframework.core.retry.RetryTemplate
import org.springframework.mail.MailException
import org.springframework.stereotype.Service
import org.springframework.transaction.support.TransactionOperations
import java.time.Duration
import java.time.Instant
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

private val LINK_LIFETIME: Duration = Duration.ofHours(1)
private const val MAX_LINKS = 3
private const val CONCURRENT_EMAILS = 4
private const val WAITING_EMAILS = 1000
private const val RETRIES = 2L
private const val RETRY_DELAY_MULTIPLIER = 5.0
private const val SHUTDOWN_SECONDS = 20L

@Service
class PasswordResetRequests(
    private val accountRepository: AccountRepository,
    private val tokenRepository: PasswordResetTokenRepository,
    private val transactions: TransactionOperations,
    private val emailSender: EmailSender,
    private val dashboardAddress: DashboardAddress,
    emailProperties: EmailProperties,
) {

    private val logger = LoggerFactory.getLogger(javaClass)

    private val executor = ThreadPoolExecutor(
        CONCURRENT_EMAILS, CONCURRENT_EMAILS, 1, TimeUnit.MINUTES, ArrayBlockingQueue(WAITING_EMAILS),
    ).apply { allowCoreThreadTimeOut(true) }

    private val retries = RetryTemplate(
        RetryPolicy.builder()
            .includes(MailException::class.java)
            .maxRetries(RETRIES)
            .delay(emailProperties.retryDelay)
            .multiplier(RETRY_DELAY_MULTIPLIER)
            .build(),
    )

    /** Returns before looking for the account, so the answer and its time do not reveal whether it exists. */
    fun requestLink(email: String) {
        try {
            executor.execute { sendLink(normalizeEmail(email)) }
        } catch (_: RejectedExecutionException) {
            logger.warn("Too many password resets are waiting. One was discarded")
        }
    }

    @PreDestroy
    fun finishSending() {
        executor.shutdown()
        if (!executor.awaitTermination(SHUTDOWN_SECONDS, TimeUnit.SECONDS)) executor.shutdownNow()
    }

    @Suppress("TooGenericExceptionCaught")
    private fun sendLink(email: String) {
        try {
            val token = createToken(email) ?: return
            sendToken(email, token)
        } catch (failure: Exception) {
            logger.error("A password reset failed", failure)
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

    private fun sendToken(email: String, token: String) {
        try {
            retries.execute<Unit> { emailSender.sendEmail(passwordResetEmail(email, dashboardAddress.resetPasswordUrl(token))) }
        } catch (failure: RetryException) {
            tokenRepository.deleteToken(hashOf(token))
            logger.error("The e-mail of a password reset was not sent", failure.cause)
        }
    }
}
