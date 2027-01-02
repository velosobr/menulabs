package io.github.velosobr.menulabs.app.core.presentation

import androidx.compose.runtime.Composable
import io.github.velosobr.menulabs.app.resources.Res
import io.github.velosobr.menulabs.app.resources.time_of_day
import io.github.velosobr.menulabs.app.resources.time_other_day
import io.github.velosobr.menulabs.app.resources.time_today
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

fun formatMoney(amount: Long, currency: String): String {
    val symbol = if (currency == "BRL") "R$" else currency
    val units = (amount / 100).toString().reversed().chunked(3).joinToString(".").reversed()
    return "$symbol $units,${(amount % 100).toString().padStart(2, '0')}"
}

/** A phone of Brazil in the way people write it there, and any other as it came. */
fun formatPhone(phone: String): String {
    val local = phone.removePrefix("+55")
    if (local == phone || local.length !in 10..11) return phone
    return "(${local.take(2)}) ${local.drop(2).dropLast(4)}-${local.takeLast(4)}"
}

/** With the day, unless it is the same of [now]. */
@Composable
fun dateAndTimeText(instant: Instant, now: Instant, timeZone: TimeZone = TimeZone.currentSystemDefault()): String {
    val date = instant.toLocalDateTime(timeZone).date
    val time = timeOfDayText(instant, timeZone)
    if (date == now.toLocalDateTime(timeZone).date) return stringResource(Res.string.time_today, time)
    return stringResource(Res.string.time_other_day, date.day.twoDigits(), date.month.number.twoDigits(), time)
}

@Composable
fun timeOfDayText(instant: Instant, timeZone: TimeZone = TimeZone.currentSystemDefault()): String {
    val time = instant.toLocalDateTime(timeZone).time
    return stringResource(Res.string.time_of_day, time.hour, time.minute.twoDigits())
}

private fun Int.twoDigits() = toString().padStart(2, '0')
