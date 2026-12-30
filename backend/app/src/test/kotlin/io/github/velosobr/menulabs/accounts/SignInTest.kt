package io.github.velosobr.menulabs.accounts

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.time.Duration
import kotlin.time.measureTime

class SignInTest : AccountsTest() {

    @Test
    fun `the right password opens a session`() {
        openSession()

        val session = signIn(email = email.uppercase()).json(expectedStatus = 200)

        getAccount(session.accessToken).expectStatus().isOk
    }

    @Test
    fun `an e-mail without an account gets the answer of a wrong password`() {
        openSession()

        val wrongPassword = signIn(password = "wrong password").returnResult(String::class.java)
        val unknownEmail = signIn(email = "nobody-$email").returnResult(String::class.java)

        assertEquals(422, wrongPassword.status.value())
        assertEquals("INVALID_CREDENTIALS", parse(requireNotNull(wrongPassword.responseBody))["code"].asString())
        assertEquals(wrongPassword.status, unknownEmail.status)
        assertEquals(wrongPassword.responseBody, unknownEmail.responseBody)
        assertEquals(wrongPassword.responseHeaders.headerNames(), unknownEmail.responseHeaders.headerNames())
    }

    @Test
    fun `an e-mail without an account takes as long as a wrong password`() {
        openSession()

        val wrongPassword = fastestOf { signIn(password = "wrong password").expectStatus().isEqualTo(422) }
        val unknownEmail = fastestOf { signIn(email = "nobody-$email").expectStatus().isEqualTo(422) }

        assertTrue(unknownEmail > wrongPassword / 2) { "$unknownEmail for an unknown e-mail, $wrongPassword for a wrong password" }
    }

    private fun fastestOf(request: () -> Unit): Duration = List(10) { measureTime(request) }.min()
}
