package io.github.velosobr.menulabs.accounts

import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.mail.javamail.JavaMailSenderImpl

class EmailConfigTest {

    private val config = EmailConfig()

    @Test
    fun `the backend does not start without the e-mail server, the sender or the address of the dashboard`() {
        assertMissing("MENULABS_SMTP_HOST") { config.smtpEmailSender(JavaMailSenderImpl(), EmailProperties(from = "a@menulabs.example")) }
        assertMissing("MENULABS_EMAIL_FROM") { config.smtpEmailSender(JavaMailSenderImpl().apply { host = "smtp.example" }, EmailProperties()) }
        assertMissing("MENULABS_DASHBOARD_URL") { config.dashboardAddress(DashboardProperties()) }
    }

    private fun assertMissing(variable: String, start: () -> Unit) {
        val failure = assertThrows(IllegalStateException::class.java, start)
        assertTrue(variable in failure.message.orEmpty()) { "$failure" }
    }
}
