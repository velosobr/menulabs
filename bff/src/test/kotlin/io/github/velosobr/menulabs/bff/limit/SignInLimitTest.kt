package io.github.velosobr.menulabs.bff.limit

import io.github.velosobr.menulabs.bff.DASHBOARD_URL
import io.github.velosobr.menulabs.bff.respond
import io.github.velosobr.menulabs.bff.session.ACCESS_TOKEN
import io.github.velosobr.menulabs.bff.session.SessionTest
import io.github.velosobr.menulabs.bff.session.respondWithAccount
import io.github.velosobr.menulabs.bff.session.respondWithProblem
import io.github.velosobr.menulabs.bff.session.respondWithSession
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.client.RestTestClient
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.Executors

private const val RIGHT = "costela na brasa"

class SignInLimitTest : SessionTest() {

    private val email = newEmail()

    @BeforeEach
    fun knowOnePassword() {
        backend.answer = { exchange ->
            val body = backend.requests.last { it.path == exchange.requestURI.path }.body
            when {
                exchange.requestURI.path == "/account" -> exchange.respondWithAccount(id = email)
                RIGHT in body -> exchange.respondWithSession()
                else -> exchange.respondWithProblem(422, "INVALID_CREDENTIALS")
            }
        }
    }

    @Test
    fun `the sixth wrong password waits, and says for how long`() {
        repeat(5) { assertEquals(422, signIn()) }
        backend.requests.clear()

        val refused = attempt()

        assertEquals("TOO_MANY_REQUESTS", refused.json("Problem", 429)["code"].asString())
        assertTrue(retryAfterOf(refused) in 55..60) { "${retryAfterOf(refused)}" }
        assertEquals(429, signIn(password = RIGHT))
        assertTrue(backend.requests.isEmpty())
    }

    @Test
    fun `a neighbor in the same network and the owner in another one still sign in`() {
        repeat(6) { signIn() }

        assertEquals(200, signIn(newEmail(), RIGHT))
        assertEquals(200, signIn(password = RIGHT, from = clientFrom(newNetwork())))
    }

    @Test
    fun `someone who insists while blocked does not block the network`() {
        repeat(150) { signIn() }

        assertEquals(200, signIn(newEmail(), RIGHT))
    }

    @Test
    fun `the right password, a failure of the backend and an invalid field do not count`() {
        repeat(4) { signIn() }
        repeat(10) { assertEquals(200, signIn(password = RIGHT)) }

        val answer = backend.answer
        backend.answer = { it.respondWithProblem(400, "VALIDATION_FAILED") }
        repeat(10) { assertEquals(400, signIn()) }
        backend.answer = { it.sendResponseHeaders(503, -1) }
        repeat(10) { assertEquals(503, signIn()) }
        backend.answer = answer

        assertEquals(listOf(422, 429), List(2) { signIn() })
    }

    @Test
    fun `another way to write the e-mail does not start again`() {
        val versions = listOf(email, email.uppercase(), " $email", "$email ", email.replaceFirstChar(Char::uppercase), "\t$email")

        assertEquals(listOf(422, 422, 422, 422, 422, 429), versions.map { signIn(it) })
    }

    @Test
    fun `simultaneous attempts reach the backend at most five times`() {
        val statuses = Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            List(40) { executor.submit(Callable { signIn() }) }.map { it.get() }
        }

        assertEquals(5, statuses.count { it == 422 })
        assertEquals(35, statuses.count { it == 429 })
        assertEquals(5, backend.requests.size)
    }

    @Test
    fun `the browser and the app share the count`() {
        repeat(3) { signIn() }
        repeat(2) { postFromDashboard("sessions", signInRequest(email, "wrong", "COOKIE")).expectStatus().isEqualTo(422) }

        postFromDashboard("sessions", signInRequest(email, "wrong", "COOKIE")).expectStatus().isEqualTo(429)
    }

    @Test
    fun `one account attacked from many networks waits after fifty mistakes`() {
        val statuses = List(51) { signIn(from = clientFrom(newNetwork())) }

        assertEquals(List(50) { 422 } + 429, statuses)
        assertEquals(200, signIn(newEmail(), RIGHT))
    }

    @Test
    fun `many accounts attacked from one network wait after a hundred attempts`() {
        val statuses = List(101) { signIn(newEmail()) }

        assertEquals(List(100) { 422 } + 429, statuses)
        assertEquals(200, signIn(password = RIGHT, from = clientFrom(newNetwork())))
    }

    @Test
    fun `looking for accounts in the registration waits after twenty answers`() {
        backend.answer = { it.respondWithProblem(400, "VALIDATION_FAILED") }
        repeat(30) { assertEquals(400, register()) }

        backend.answer = { it.respondWithProblem(409, "EMAIL_UNAVAILABLE") }
        repeat(10) { assertEquals(409, register()) }
        backend.answer = { it.respondWithSession(201) }
        repeat(10) { assertEquals(201, register()) }

        assertEquals(429, register())
        assertEquals(201, register(clientFrom(newNetwork())))
    }

    @Test
    fun `wrong confirmations count for the account, with any token and from any network`() {
        val statuses = List(6) { confirmPassword("wrong", token = "$ACCESS_TOKEN$it") }

        assertEquals(List(5) { 422 } + 429, statuses)
        assertEquals(429, confirmPassword(RIGHT, ACCESS_TOKEN))
        assertEquals(200, signIn(password = RIGHT))
    }

    @Test
    fun `asking for links waits after twenty, for any e-mail`() {
        backend.answer = { it.respondWithProblem(400, "VALIDATION_FAILED") }
        repeat(30) { assertEquals(400, requestReset()) }
        backend.answer = { it.respond(503) }
        repeat(30) { assertEquals(503, requestReset()) }
        backend.answer = { it.respond(202) }

        val statuses = List(21) { requestReset() }

        assertEquals(List(20) { 202 } + 429, statuses)
        assertEquals(202, requestReset(clientFrom(newNetwork())))
    }

    @Test
    fun `invalid links wait after twenty, and a refused password does not count`() {
        backend.answer = { it.respondWithProblem(400, "VALIDATION_FAILED") }
        repeat(30) { assertEquals(400, resetPassword()) }
        backend.answer = { it.respond(204) }
        repeat(30) { assertEquals(204, resetPassword()) }
        backend.answer = { it.respondWithProblem(422, "RESET_TOKEN_INVALID") }

        val statuses = List(21) { resetPassword() }

        assertEquals(List(20) { 422 } + 429, statuses)
        assertEquals(422, resetPassword(clientFrom(newNetwork())))
    }

    private fun requestReset(from: RestTestClient = client) =
        statusOf(post("password-reset-requests", """{"email":"${newEmail()}"}""", from = from))

    private fun resetPassword(from: RestTestClient = client) =
        statusOf(post("password-resets", """{"token":"mlp_${UUID.randomUUID()}","newPassword":"$RIGHT"}""", from = from))

    private fun newEmail() = "${UUID.randomUUID()}@example.com"

    private fun signInRequest(email: String, password: String, delivery: String) =
        """{"email":"${email.replace("\t", "\\t")}","password":"$password","refreshTokenDelivery":"$delivery"}"""

    private fun attempt(email: String = this.email, password: String = "wrong", from: RestTestClient = client) =
        post("sessions", signInRequest(email, password, "BODY"), from = from)

    private fun signIn(email: String = this.email, password: String = "wrong", from: RestTestClient = client) = statusOf(attempt(email, password, from))

    private fun register(from: RestTestClient = client) = statusOf(post("registrations", registerRequest("BODY"), from = from))

    private fun confirmPassword(password: String, token: String) = statusOf(
        clientFrom(newNetwork()).post().uri("/api/auth/reauthentication")
            .header(HttpHeaders.ORIGIN, DASHBOARD_URL)
            .headers { it.setBearerAuth(token) }
            .contentType(MediaType.APPLICATION_JSON)
            .body("""{"password":"$password"}""")
            .exchange(),
    )

    private fun retryAfterOf(answer: RestTestClient.ResponseSpec): Int =
        checkNotNull(answer.returnResult(String::class.java).responseHeaders.getFirst(HttpHeaders.RETRY_AFTER)).toInt()

    private fun statusOf(answer: RestTestClient.ResponseSpec): Int = answer.returnResult(String::class.java).status.value()
}

@TestPropertySource(properties = ["menulabs.trusted-proxies="])
class ForgedNetworkTest : SessionTest() {

    @Test
    fun `without a proxy no header starts the count again`() {
        answerWithProblem(422, "INVALID_CREDENTIALS")

        val statuses = List(6) { index ->
            client.post().uri("/api/auth/sessions")
                .header("X-Forwarded-For", "198.51.100.$index")
                .header("X-Real-IP", "198.51.100.$index")
                .header("Forwarded", "for=198.51.100.$index")
                .header("User-Agent", "browser $index")
                .header("Client-Version", "android/1.0.$index")
                .contentType(MediaType.APPLICATION_JSON)
                .body(signInRequest("BODY"))
                .exchange().returnResult(String::class.java).status.value()
        }

        assertEquals(List(5) { 422 } + 429, statuses)
    }
}
