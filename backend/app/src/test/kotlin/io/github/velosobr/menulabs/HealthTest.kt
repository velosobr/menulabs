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
    fun `without the database the application is alive but not ready`() {
        assertHealth("readiness", expectedStatus = 200, expected = "UP")

        postgres.stop()

        assertHealth("readiness", expectedStatus = 503, expected = "DOWN")
        assertHealth("liveness", expectedStatus = 200, expected = "UP")
    }

    @Test
    fun `an e-mail server out of reach does not change the health`() {
        assertHealth("", expectedStatus = 200, expected = "UP")
    }

    private fun assertHealth(probe: String, expectedStatus: Int, expected: String) {
        client.get().uri("/actuator/health/$probe").exchange()
            .expectStatus().isEqualTo(expectedStatus)
            .expectBody().jsonPath("$.status").isEqualTo(expected)
    }
}
