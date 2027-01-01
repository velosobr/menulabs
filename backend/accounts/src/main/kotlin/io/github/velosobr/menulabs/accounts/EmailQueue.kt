package io.github.velosobr.menulabs.accounts

import jakarta.annotation.PreDestroy
import org.slf4j.LoggerFactory
import org.springframework.core.retry.RetryPolicy
import org.springframework.core.retry.RetryTemplate
import org.springframework.mail.MailException
import org.springframework.stereotype.Component
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

private const val CONCURRENT_EMAILS = 4
private const val WAITING_EMAILS = 1000
private const val RETRIES = 2L
private const val RETRY_DELAY_MULTIPLIER = 5.0
private const val SHUTDOWN_SECONDS = 20L

/** Sends e-mails after the answer, so that a slow server delays nobody. */
@Component
class EmailQueue(private val emailSender: EmailSender, emailProperties: EmailProperties) {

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

    @Suppress("TooGenericExceptionCaught")
    fun runLater(task: () -> Unit) {
        try {
            executor.execute {
                try {
                    task()
                } catch (failure: Exception) {
                    logger.error("An e-mail was not sent", failure)
                }
            }
        } catch (_: RejectedExecutionException) {
            logger.warn("Too many e-mails are waiting. One was discarded")
        }
    }

    /** Waits for the server and tries again. Call it inside [runLater]. */
    fun deliver(email: Email) = retries.execute<Unit> { emailSender.sendEmail(email) }

    @PreDestroy
    fun finishSending() {
        executor.shutdown()
        if (!executor.awaitTermination(SHUTDOWN_SECONDS, TimeUnit.SECONDS)) executor.shutdownNow()
    }
}
