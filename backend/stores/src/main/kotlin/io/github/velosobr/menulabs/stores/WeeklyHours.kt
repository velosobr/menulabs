package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.store.ClosedReason
import io.github.velosobr.menulabs.common.store.StoreAvailability
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

private const val DAYS_AHEAD = 14L

private val dayLength = Duration.ofDays(1)
private val weekLength = Duration.ofDays(7)

/** Local times of the store. An end up to the start is on the next day. */
data class OpeningHours(val day: DayOfWeek, val opens: LocalTime, val closes: LocalTime) {
    val endsNextDay: Boolean get() = closes <= opens
}

fun availabilityAt(instant: Instant, zone: ZoneId, hours: List<OpeningHours>, paused: Boolean): StoreAvailability {
    if (paused) return StoreAvailability(ClosedReason.STORE_PAUSED)
    val periods = periodsAround(instant, zone, hours)
    if (periods.any { instant >= it.start && instant < it.end }) return StoreAvailability()
    return StoreAvailability(ClosedReason.STORE_CLOSED, nextOpening = periods.map { it.start }.filter { it > instant }.minOrNull())
}

/** The positions of the intervals that overlap a previous one, also when they go from Sunday to Monday. */
fun overlappingHours(hours: List<OpeningHours>): List<Int> =
    hours.indices.filter { index -> hours.take(index).any { it overlaps hours[index] } }

private data class Period(val start: Instant, val end: Instant)

private fun periodsAround(instant: Instant, zone: ZoneId, hours: List<OpeningHours>): List<Period> {
    val today = instant.atZone(zone).toLocalDate()
    return (-1..DAYS_AHEAD).map(today::plusDays).flatMap { date ->
        hours.filter { it.day == date.dayOfWeek }.map { interval ->
            val lastDate = if (interval.endsNextDay) date.plusDays(1) else date
            Period(instantOf(date, interval.opens, zone), instantOf(lastDate, interval.closes, zone))
        }
    }.filter { it.start < it.end }
}

/** A time that the clock skips becomes the instant of the change. One that repeats is the first of the two. */
private fun instantOf(date: LocalDate, time: LocalTime, zone: ZoneId): Instant {
    val local = date.atTime(time)
    val transition = zone.rules.getTransition(local)
    return if (transition != null && transition.isGap) transition.instant else local.atZone(zone).toInstant()
}

private infix fun OpeningHours.overlaps(other: OpeningHours): Boolean =
    timeUntil(other) < length || other.timeUntil(this) < other.length

private val OpeningHours.length: Duration
    get() = Duration.between(opens, closes).let { if (endsNextDay) it + dayLength else it }

private fun OpeningHours.timeUntil(next: OpeningHours): Duration {
    val time = Duration.between(opens, next.opens) + Duration.ofDays((next.day.value - day.value).toLong())
    return if (time.isNegative) time + weekLength else time
}
