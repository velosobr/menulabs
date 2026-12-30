package io.github.velosobr.menulabs.app.core.presentation

import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

fun formatMoney(amount: Long, currency: String): String {
    val symbol = if (currency == "BRL") "R$" else currency
    val units = (amount / 100).toString().reversed().chunked(3).joinToString(".").reversed()
    return "$symbol $units,${(amount % 100).toString().padStart(2, '0')}"
}

fun formatTimeOfDay(instant: Instant, timeZone: TimeZone = TimeZone.currentSystemDefault()): String {
    val time = instant.toLocalDateTime(timeZone).time
    return "${time.hour}h${time.minute.toString().padStart(2, '0')}"
}
