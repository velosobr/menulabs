package io.github.velosobr.menulabs.bff.contract

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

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

    private fun event() = """{"at":"2026-12-30T12:00:00Z","actor":null,"orderStatus":"RECEIVED","paymentStatus":null}"""
}
