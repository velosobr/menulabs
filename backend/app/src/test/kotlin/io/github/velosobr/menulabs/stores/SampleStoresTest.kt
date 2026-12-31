package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.ownerDataSource
import io.github.velosobr.menulabs.sample.SampleStores
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.DefaultApplicationArguments
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import org.testcontainers.postgresql.PostgreSQLContainer

private const val SAMPLE_OWNER = "dono@example.com"
private const val SAMPLE_PASSWORD = "example-password"

class SampleStoresTest {

    @Nested
    @ActiveProfiles("local")
    inner class InTheLocalProfile : StoresTest() {

        @Autowired
        private lateinit var sampleStores: SampleStores

        @Autowired
        private lateinit var postgres: PostgreSQLContainer

        @Test
        fun `the sample account owns the stores of the BFF, and a new account has none`() {
            assertEquals(
                listOf("b0a5a270-0000-4000-8000-000000000027 Brasa 27", "b0a5a270-0000-4000-8000-000000000028 Massa da Praça"),
                sampleStoresOfTheOwner(),
            )
            assertEquals(emptyList<Any>(), storesOf(openAccount()))
        }

        @Test
        fun `starting again keeps what changed`() {
            change("UPDATE stores.profiles SET name = 'Brasa Nova' WHERE slug = 'brasa-27'")
            try {
                sampleStores.run(DefaultApplicationArguments())

                assertEquals("Brasa Nova", sampleStoresOfTheOwner().first().substringAfter(' '))
            } finally {
                change("UPDATE stores.profiles SET name = 'Brasa 27' WHERE slug = 'brasa-27'")
            }
        }

        @Test
        fun `a database from before the stores existed receives them`() {
            val before = sampleStoresOfTheOwner()
            change("DELETE FROM stores.profiles WHERE slug IN ('brasa-27', 'massa-da-praca')")
            change("DELETE FROM stores.links WHERE slug IN ('brasa-27', 'massa-da-praca')")

            sampleStores.run(DefaultApplicationArguments())

            assertEquals(before, sampleStoresOfTheOwner())
        }

        private fun sampleStoresOfTheOwner(): List<String> =
            storesOf(signIn(SAMPLE_OWNER, SAMPLE_PASSWORD).json(expectedStatus = 200).accessToken)
                .map { "${it["id"].asString()} ${it["name"].asString()}" }

        private fun change(sql: String) = postgres.ownerDataSource().use { dataSource ->
            JdbcTemplate(dataSource).execute(
                "ALTER TABLE stores.profiles NO FORCE ROW LEVEL SECURITY; $sql; ALTER TABLE stores.profiles FORCE ROW LEVEL SECURITY",
            )
        }
    }

    @Nested
    inner class OutsideTheLocalProfile : StoresTest() {

        @Test
        fun `the sample account does not exist, and its links are free`() {
            assertEquals("INVALID_CREDENTIALS", signIn(SAMPLE_OWNER, SAMPLE_PASSWORD).code(expectedStatus = 422))
            createStore(openAccount(), slug = "brasa-27").expectStatus().isCreated
        }
    }
}
