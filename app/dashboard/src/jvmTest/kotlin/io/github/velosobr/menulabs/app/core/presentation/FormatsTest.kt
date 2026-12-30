package io.github.velosobr.menulabs.app.core.presentation

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

@OptIn(ExperimentalTestApi::class)
class FormatsTest {

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = [
            "0        | BRL | R$ 0,00",
            "5        | BRL | R$ 0,05",
            "6480     | BRL | R$ 64,80",
            "100000   | BRL | R$ 1.000,00",
            "6271530  | BRL | R$ 62.715,30",
            "123456789| BRL | R$ 1.234.567,89",
            "4400     | EUR | EUR 44,00",
        ],
    )
    fun `writes an amount`(amount: Long, currency: String, text: String) = assertEquals(text, formatMoney(amount, currency))

    @Test
    fun `writes the time of the device`() = runComposeUiTest {
        val instant = Instant.parse("2026-12-30T12:05:40Z")
        val texts = mutableListOf<String>()

        setContent { listOf(TimeZone.of("America/Sao_Paulo"), TimeZone.UTC).mapTo(texts) { timeOfDayText(instant, it) } }

        assertEquals(listOf("9h05", "12h05"), texts.takeLast(2))
    }
}
