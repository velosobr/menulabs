package io.github.velosobr.menulabs.accounts

import org.awaitility.Awaitility.await
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import org.springframework.mail.MailSendException
import java.time.Duration
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger

const val DASHBOARD_URL = "https://painel.menulabs.example"

private val linkInText = Regex("""$DASHBOARD_URL/reset-password#token=(\S+)""")

/** Keeps the e-mails of the backend in memory. Each test uses an address of its own. */
class TestInbox : EmailSender {

    private val emails = ConcurrentLinkedQueue<Email>()
    private val failuresLeft = ConcurrentHashMap<String, AtomicInteger>()
    private val holds = ConcurrentHashMap<String, CountDownLatch>()
    private val attempts = ConcurrentHashMap<String, AtomicInteger>()

    override fun sendEmail(email: Email) {
        attempts.computeIfAbsent(email.recipient) { AtomicInteger() }.incrementAndGet()
        holds[email.recipient]?.await()
        if ((failuresLeft[email.recipient]?.getAndDecrement() ?: 0) > 0) {
            throw MailSendException("550 <${email.recipient}> refused: ${email.text}")
        }
        emails += email
    }

    fun failFor(recipient: String, times: Int) {
        failuresLeft[recipient] = AtomicInteger(times)
    }

    fun holdFor(recipient: String): CountDownLatch = CountDownLatch(1).also { holds[recipient] = it }

    fun attemptsFor(recipient: String): Int = attempts[recipient]?.get() ?: 0

    fun emailsTo(recipient: String): List<Email> = emails.filter { it.recipient == recipient }

    fun awaitEmails(recipient: String, count: Int = 1): List<Email> {
        await().atMost(Duration.ofSeconds(10)).until { emailsTo(recipient).size >= count }
        return emailsTo(recipient)
    }

    /** Waits a little, to notice an e-mail that should not come. */
    fun assertNoMoreThan(count: Int, recipient: String) {
        await().during(Duration.ofMillis(500)).atMost(Duration.ofSeconds(5)).until { emailsTo(recipient).size <= count }
    }
}

val Email.resetToken: String get() = checkNotNull(linkInText.find(text)) { text }.groupValues[1]

@TestConfiguration(proxyBeanMethods = false)
class EmailTestConfiguration {

    @Bean
    @Primary
    fun testInbox() = TestInbox()
}
