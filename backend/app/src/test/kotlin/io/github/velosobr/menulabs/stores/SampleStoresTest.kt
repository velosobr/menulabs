package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.ownerDataSource
import io.github.velosobr.menulabs.sample.SampleStores
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.DefaultApplicationArguments
import org.springframework.http.HttpMethod
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import org.testcontainers.postgresql.PostgreSQLContainer
import tools.jackson.databind.JsonNode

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
            change("DELETE FROM stores.settings WHERE store_id IN (${sampleStoreIds.joinToString { "'$it'" }})", "stores.settings")
            change("DELETE FROM stores.profiles WHERE slug IN ('brasa-27', 'massa-da-praca')")
            change("DELETE FROM stores.links WHERE slug IN ('brasa-27', 'massa-da-praca')")

            sampleStores.run(DefaultApplicationArguments())

            assertEquals(before, sampleStoresOfTheOwner())
        }

        @Test
        fun `both stores sell the products of the BFF`() {
            val expected = listOf(
                "lanches x-salada 2200 true",
                "acompanhamentos batata-frita 1200 true",
                "bebidas suco-de-laranja 800 true",
                "sobremesas brownie 1000 false",
            )

            assertEquals(listOf(expected, expected), sampleStoreIds.map(::menuOf))
        }

        @Test
        fun `a database from before the menus receives them, and a menu that changed stays`() {
            val (first, second) = sampleStoreIds
            val before = menuOf(first)
            change("DELETE FROM catalog.products WHERE store_id = '$first'; DELETE FROM catalog.categories WHERE store_id = '$first'", "catalog.products", "catalog.categories")
            change("UPDATE catalog.products SET price = 2500 WHERE store_id = '$second' AND id = 'x-salada'", "catalog.products")
            try {
                sampleStores.run(DefaultApplicationArguments())

                assertEquals(before, menuOf(first))
                assertEquals("lanches x-salada 2500 true", menuOf(second).first())
            } finally {
                change("UPDATE catalog.products SET price = 2200 WHERE store_id = '$second' AND id = 'x-salada'", "catalog.products")
            }
        }

        @Test
        fun `both stores are open all the time for pickup, at the address of the BFF`() {
            assertEquals(
                List(2) { listOf(parse(allWeek), parse(fulfillment(pickupEnabled = true))) },
                listOf("brasa-27", "massa-da-praca").map(::settingsOf),
            )
        }

        @Test
        fun `a database from before the settings receives them, and one that changed stays`() {
            val before = settingsOf("brasa-27")
            change("UPDATE stores.settings SET hours = '[]', hours_version = 1, fulfillment = '{}', fulfillment_version = 1 WHERE store_id = '${sampleStoreIds[0]}'", "stores.settings")
            change("UPDATE stores.settings SET hours = '[]', hours_version = 3 WHERE store_id = '${sampleStoreIds[1]}'", "stores.settings")
            try {
                sampleStores.run(DefaultApplicationArguments())

                assertEquals(before, settingsOf("brasa-27"))
                assertEquals(parse("[]"), settingsOf("massa-da-praca").first())
            } finally {
                change("UPDATE stores.settings SET hours_version = 1 WHERE store_id = '${sampleStoreIds[1]}'", "stores.settings")
                sampleStores.run(DefaultApplicationArguments())
            }
        }

        @Test
        fun `both stores accept cash and card, and have no Pix account`() {
            val expected = parse("""{"methods":["CASH","CARD"],"pix":null}""")

            assertEquals(listOf(expected, expected), sampleStoreIds.map(::paymentOf))
        }

        @Test
        fun `starting again keeps the payment that someone changed`() {
            val storeId = sampleStoreIds[0]
            val token = signIn(SAMPLE_OWNER, SAMPLE_PASSWORD).json(expectedStatus = 200).accessToken
            val version = getStore(storeId, token).json(expectedStatus = 200)["paymentVersion"].asInt()
            send(HttpMethod.PUT, "/stores/$storeId/payment", token, """{"version":$version,"payment":{"methods":["CASH"],"pix":null}}""")
                .expectStatus().isOk
            try {
                sampleStores.run(DefaultApplicationArguments())

                assertEquals(parse("""{"methods":["CASH"],"pix":null}"""), paymentOf(storeId))
            } finally {
                forgetPayment(storeId)
                sampleStores.run(DefaultApplicationArguments())
            }
        }

        @Test
        fun `a database from before the payment settings receives them`() {
            val before = sampleStoreIds.map(::paymentOf)
            sampleStoreIds.forEach(::forgetPayment)

            sampleStores.run(DefaultApplicationArguments())

            assertEquals(before, sampleStoreIds.map(::paymentOf))
        }

        private fun paymentOf(storeId: String): JsonNode {
            val token = signIn(SAMPLE_OWNER, SAMPLE_PASSWORD).json(expectedStatus = 200).accessToken
            return getStore(storeId, token).json(expectedStatus = 200)["payment"]
        }

        private fun forgetPayment(storeId: String) =
            change("UPDATE stores.settings SET payment = '{}', payment_version = 1 WHERE store_id = '$storeId'", "stores.settings")

        private fun settingsOf(slug: String): List<JsonNode> =
            send(HttpMethod.GET, "/storefront/stores/$slug", accessToken = null).json(expectedStatus = 200).let { listOf(it["hours"], it["fulfillment"]) }

        private val sampleStoreIds = listOf("b0a5a270-0000-4000-8000-000000000027", "b0a5a270-0000-4000-8000-000000000028")

        private fun menuOf(storeId: String): List<String> =
            send(HttpMethod.GET, "/storefront/stores/$storeId/menu", accessToken = null).json(expectedStatus = 200)["categories"].values().flatMap { category ->
                category["products"].values().map { "${category.id} ${it.id} ${it["price"]} ${it["available"]}" }
            }

        private fun sampleStoresOfTheOwner(): List<String> =
            storesOf(signIn(SAMPLE_OWNER, SAMPLE_PASSWORD).json(expectedStatus = 200).accessToken)
                .map { "${it["id"].asString()} ${it["name"].asString()}" }

        private fun change(sql: String, vararg tables: String = arrayOf("stores.profiles")) = postgres.ownerDataSource().use { dataSource ->
            val open = tables.joinToString("") { "ALTER TABLE $it NO FORCE ROW LEVEL SECURITY;" }
            val close = tables.joinToString("") { "ALTER TABLE $it FORCE ROW LEVEL SECURITY;" }
            JdbcTemplate(dataSource).execute("$open $sql; $close")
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
