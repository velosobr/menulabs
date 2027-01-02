package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.shared.Money
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZonedDateTime

sealed interface StoreAvailability {

    data object Open : StoreAvailability

    data class Closed(val nextOpening: Instant?) : StoreAvailability

    data object Paused : StoreAvailability
}

data class OpeningHours(val day: DayOfWeek, val opens: LocalTime, val closes: LocalTime)

data class Fulfillment(val delivery: Delivery?, val minimumOrder: Money, val pickupEnabled: Boolean = true)

enum class PaymentMethod { PIX, CASH, CARD }

sealed interface Delivery {

    data class Fixed(val fee: Money) : Delivery

    data class ByNeighborhood(val areas: List<DeliveryArea>) : Delivery
}

data class DeliveryArea(val id: String, val name: String, val fee: Money)

/** `null` when the store is not in one of its hours, or stays open for 24 hours or more. */
internal fun List<OpeningHours>.closingAfter(now: ZonedDateTime): ZonedDateTime? {
    val intervals = (-1L..2L).flatMap { days -> intervalsStartingOn(now.plusDays(days)) }.sortedBy { it.start }
    val current = intervals.find { now >= it.start && now < it.endExclusive } ?: return null
    val closing = intervals.fold(current.endExclusive) { end, next ->
        if (next.start <= end && next.endExclusive > end) next.endExclusive else end
    }
    return closing.takeIf { it < now.plusDays(1) }
}

private fun List<OpeningHours>.intervalsStartingOn(moment: ZonedDateTime): List<OpenEndRange<ZonedDateTime>> {
    val date = moment.toLocalDate()
    return filter { it.day == date.dayOfWeek }.map { (_, opens, closes) ->
        val lastDate = if (closes <= opens) date.plusDays(1) else date
        date.atTime(opens).atZone(moment.zone)..<lastDate.atTime(closes).atZone(moment.zone)
    }
}
