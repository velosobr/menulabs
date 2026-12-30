package io.github.velosobr.menulabs.app.core.presentation

import androidx.compose.runtime.Composable
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.time_of_day
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

fun formatMoney(amount: Long, currency: String): String {
    val symbol = if (currency == "BRL") "R$" else currency
    val units = (amount / 100).toString().reversed().chunked(3).joinToString(".").reversed()
    return "$symbol $units,${(amount % 100).toString().padStart(2, '0')}"
}

@Composable
fun timeOfDayText(instant: Instant, timeZone: TimeZone = TimeZone.currentSystemDefault()): String {
    val time = instant.toLocalDateTime(timeZone).time
    return stringResource(Res.string.time_of_day, time.hour, time.minute.toString().padStart(2, '0'))
}
