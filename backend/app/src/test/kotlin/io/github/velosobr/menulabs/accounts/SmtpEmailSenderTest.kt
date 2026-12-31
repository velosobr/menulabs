package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.BackendTest
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTimeoutPreemptively
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.mail.MailException
import org.springframework.mail.javamail.JavaMailSenderImpl
import org.springframework.test.web.servlet.client.RestTestClient
import org.testcontainers.containers.GenericContainer
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.net.ServerSocket
import java.time.Duration

class SmtpEmailSenderTest : BackendTest() {

    @Autowired
    private lateinit var configured: JavaMailSenderImpl

    private val email = Email("beatriz@brasa27.example", "Recuperação da conta", "Olá, em texto simples.", "<p>Olá, <b>ação</b>.</p>")

    @Test
    fun `the message arrives with accents, both versions and the sender`() {
        mailSender(encrypted = false).sendEmail(email)

        val id = mailbox("/api/v1/messages")["messages"][0]["ID"].asString()
        val message = mailbox("/api/v1/message/$id")
        assertEquals(email.subject, message["Subject"].asString())
        assertEquals("nao-responda@menulabs.example", message["From"]["Address"].asString())
        assertEquals("MenuLabs", message["From"]["Name"].asString())
        assertEquals(email.recipient, message["To"][0]["Address"].asString())
        assertEquals(email.text, message["Text"].asString().trim())
        assertTrue(email.html in message["HTML"].asString()) { "$message" }
    }

    @Test
    fun `without the local profile, a server that does not encrypt receives nothing`() {
        val before = mailbox("/api/v1/messages")["total"].asInt()

        assertThrows(MailException::class.java) { mailSender(encrypted = true).sendEmail(email) }

        assertEquals(before, mailbox("/api/v1/messages")["total"].asInt())
    }

    @Test
    fun `every step of the sending has a time limit`() {
        val limits = listOf("connectiontimeout", "timeout", "writetimeout").map { configured.javaMailProperties["mail.smtp.$it"] }

        assertEquals(listOf("10000", "10000", "10000"), limits)
    }

    @Test
    fun `a server that never answers does not hold the sending forever`() {
        ServerSocket(0).use { silent ->
            val sender = mailSender(encrypted = false, host = "127.0.0.1", port = silent.localPort, "mail.smtp.timeout" to "200")

            assertTimeoutPreemptively(Duration.ofSeconds(5)) {
                assertThrows(MailException::class.java) { sender.sendEmail(email) }
            }
        }
    }

    private fun mailSender(
        encrypted: Boolean,
        host: String = mailpit.host,
        port: Int = mailpit.getMappedPort(1025),
        vararg properties: Pair<String, String>,
    ): EmailSender {
        val sender = JavaMailSenderImpl()
        sender.host = host
        sender.port = port
        sender.javaMailProperties.putAll(configured.javaMailProperties)
        if (!encrypted) sender.javaMailProperties["mail.smtp.starttls.required"] = "false"
        sender.javaMailProperties.putAll(properties)
        return SmtpEmailSender(sender, "MenuLabs <nao-responda@menulabs.example>")
    }

    private fun mailbox(path: String): JsonNode = JsonMapper.shared().readTree(
        RestTestClient.bindToServer().baseUrl("http://${mailpit.host}:${mailpit.getMappedPort(8025)}").build()
            .get().uri(path).exchange().expectStatus().isOk.expectBody(String::class.java).returnResult().responseBody,
    )

    companion object {

        private val mailpit = GenericContainer(System.getProperty("menulabs.mailbox.image")).withExposedPorts(1025, 8025)

        @BeforeAll
        @JvmStatic
        fun startMailbox() = mailpit.start()

        @AfterAll
        @JvmStatic
        fun stopMailbox() = mailpit.stop()
    }
}
