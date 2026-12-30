package io.github.velosobr.menulabs.bff.contract

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import tools.jackson.databind.json.JsonMapper
import java.io.File

class ClientContractTest {

    @Test
    fun `accepts what the contract describes`() {
        ClientContract.assertFollows("OrderEvent", event())
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            """{"at":"2026-12-30T12:00:00Z","actor":null,"orderStatus":"RECEIVED"}""",
            """{"at":"2026-12-30T12:00:00Z","actor":null,"orderStatus":"RECEIVED","paymentStatus":null,"extra":1}""",
            """{"at":"2026-12-30T12:00:00Z","actor":7,"orderStatus":"RECEIVED","paymentStatus":null}""",
            """{"at":"yesterday","actor":null,"orderStatus":"RECEIVED","paymentStatus":null}""",
            """{"at":"2026-12-30T12:00:00Z","actor":null,"orderStatus":"LOST","paymentStatus":null}""",
        ],
    )
    fun `refuses a missing field, an unknown field, a wrong type, a wrong format and an unknown value`(event: String) {
        assertTrue(ClientContract.problemsOf("OrderEvent", event).isNotEmpty())
    }

    @Test
    fun `the example of the live channel carries a change of the contract`() {
        val example = JsonMapper().readTree(File(System.getProperty("menulabs.api-contract.stream-example")))["value"].asString()

        val change = example.lines().single { it.startsWith("data:") }.removePrefix("data:")

        ClientContract.assertFollows("OrderChange", change)
    }

    private fun event() = """{"at":"2026-12-30T12:00:00Z","actor":null,"orderStatus":"RECEIVED","paymentStatus":null}"""
}
