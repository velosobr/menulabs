package io.github.velosobr.menulabs.bff

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class HealthTest : BffTest() {

    @Test
    fun `the full health check asks the backend`() {
        assertHealth("", expectedStatus = 200, expected = "UP")

        assertEquals(listOf("/actuator/health/readiness"), backend.requests.map { it.path })
    }

    @Test
    fun `without the backend the application stays ready to answer with the error of the contract`() {
        backend.answer = { it.respond(503) }

        assertHealth("", expectedStatus = 503, expected = "DOWN")
        assertHealth("/readiness", expectedStatus = 200, expected = "UP")
        assertHealth("/liveness", expectedStatus = 200, expected = "UP")
    }

    private fun assertHealth(probe: String, expectedStatus: Int, expected: String) {
        client.get().uri("/actuator/health$probe").exchange()
            .expectStatus().isEqualTo(expectedStatus)
            .expectBody().jsonPath("$.status").isEqualTo(expected)
    }
}
