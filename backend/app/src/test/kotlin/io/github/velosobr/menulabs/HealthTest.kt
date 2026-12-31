package io.github.velosobr.menulabs

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.annotation.DirtiesContext
import org.testcontainers.postgresql.PostgreSQLContainer

@DirtiesContext
class HealthTest : BackendTest() {

    @Autowired
    private lateinit var postgres: PostgreSQLContainer

    @Test
    fun `without the database the application is alive but not ready, and the e-mail server does not matter`() {
        assertHealth("readiness", expectedStatus = 200, expected = "UP")
        assertHealth("", expectedStatus = 200, expected = "UP")

        postgres.stop()

        assertHealth("readiness", expectedStatus = 503, expected = "DOWN")
        assertHealth("liveness", expectedStatus = 200, expected = "UP")
    }

    private fun assertHealth(probe: String, expectedStatus: Int, expected: String) {
        client.get().uri("/actuator/health/$probe").exchange()
            .expectStatus().isEqualTo(expectedStatus)
            .expectBody().jsonPath("$.status").isEqualTo(expected)
    }
}
