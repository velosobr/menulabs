package io.github.velosobr.menulabs.accounts

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.mail.MailException
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.JavaMailSenderImpl
import org.springframework.mail.javamail.MimeMessageHelper
import java.time.Duration

// Not a data class: the text of a data class shows the address and the link.
class Email(val recipient: String, val subject: String, val text: String, val html: String)

interface EmailSender {

    @Throws(MailException::class)
    fun sendEmail(email: Email)
}

class SmtpEmailSender(private val mailSender: JavaMailSender, private val from: String) : EmailSender {

    override fun sendEmail(email: Email) = mailSender.send { message ->
        // Asks automatic replies, such as vacation notices, not to answer.
        message.setHeader("Auto-Submitted", "auto-generated")
        MimeMessageHelper(message, true, Charsets.UTF_8.name()).apply {
            setFrom(from)
            setTo(email.recipient)
            setSubject(email.subject)
            setText(email.text, email.html)
        }
    }
}

@ConfigurationProperties("menulabs.email")
class EmailProperties(val from: String = "", val retryDelay: Duration = Duration.ofSeconds(2))

@ConfigurationProperties("menulabs.dashboard")
class DashboardProperties(val publicUrl: String = "")

class DashboardAddress(publicUrl: String) {

    private val baseUrl = publicUrl.removeSuffix("/")

    fun resetPasswordUrl(token: String): String = "$baseUrl/reset-password#token=$token"
}

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(EmailProperties::class, DashboardProperties::class)
class EmailConfig {

    @Bean
    fun smtpEmailSender(mailSender: JavaMailSenderImpl, properties: EmailProperties): EmailSender {
        check(!mailSender.host.isNullOrBlank()) { "The recovery of an account needs an e-mail server. Set MENULABS_SMTP_HOST." }
        check(properties.from.isNotBlank()) {
            "The e-mails need a sender. Set MENULABS_EMAIL_FROM, such as MenuLabs <no-reply@menulabs.example>."
        }
        return SmtpEmailSender(mailSender, properties.from)
    }

    @Bean
    fun dashboardAddress(properties: DashboardProperties): DashboardAddress {
        check(properties.publicUrl.isNotBlank()) {
            "The e-mails need the public address of the dashboard. Set MENULABS_DASHBOARD_URL, such as https://dashboard.menulabs.example."
        }
        return DashboardAddress(properties.publicUrl)
    }
}
