package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.store.StoreAvailability
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import tools.jackson.databind.JsonNode
import tools.jackson.module.kotlin.jacksonObjectMapper
import java.io.File
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

class WeeklyHoursTest {

    @TestFactory
    fun `store-hours`(): List<DynamicTest> = cases("store-hours") { input, expected ->
        val availability = availabilityAt(
            Instant.parse(input["at"].asString()),
            ZoneId.of(input["timeZone"].asString()),
            hoursOf(input),
            input["paused"].asBoolean(),
        )

        assertEquals(expected["open"].asBoolean(), availability.open)
        assertEquals(expected["reason"]?.asString(), availability.reason?.name)
        assertEquals(expected["nextOpening"]?.asString(), availability.nextOpening?.toString())
    }

    @TestFactory
    fun `store-hours-validation`(): List<DynamicTest> = cases("store-hours-validation") { input, expected ->
        assertEquals(expected["valid"].asBoolean(), overlappingHours(hoursOf(input)).isEmpty())
    }

    @Test
    fun `the overlap points to the interval that came later`() {
        val hours = listOf(
            OpeningHours(DayOfWeek.MONDAY, LocalTime.of(0, 0), LocalTime.of(3, 0)),
            OpeningHours(DayOfWeek.WEDNESDAY, LocalTime.of(10, 0), LocalTime.of(14, 0)),
            OpeningHours(DayOfWeek.SUNDAY, LocalTime.of(20, 0), LocalTime.of(1, 0)),
        )

        assertEquals(listOf(2), overlappingHours(hours))
    }

    @Test
    fun `a store open all week never closes, in any time zone`() {
        val hours = DayOfWeek.entries.map { OpeningHours(it, LocalTime.MIDNIGHT, LocalTime.MIDNIGHT) }
        val everyHalfHour = generateSequence(Instant.parse("2026-01-01T00:00:00Z")) { it.plusSeconds(1800) }.take(48 * 366)
        val zones = listOf("America/Sao_Paulo", "Europe/Lisbon", "America/Havana").map(ZoneId::of)

        val closed = zones.flatMap { zone -> everyHalfHour.filterNot { availabilityAt(it, zone, hours, paused = false).open }.map { "$it in $zone" } }

        assertEquals(emptyList<String>(), closed)
    }

    @Test
    fun `the same hours follow the store to another time zone`() {
        val hours = listOf(OpeningHours(DayOfWeek.FRIDAY, LocalTime.of(18, 0), LocalTime.of(2, 0)))
        val evening = Instant.parse("2026-12-18T21:30:00Z")

        val (saoPaulo, manaus) = listOf("America/Sao_Paulo", "America/Manaus").map { availabilityAt(evening, ZoneId.of(it), hours, paused = false) }

        assertEquals(StoreAvailability(), saoPaulo)
        assertEquals(Instant.parse("2026-12-18T22:00:00Z"), manaus.nextOpening)
    }

    private fun cases(file: String, check: (JsonNode, JsonNode) -> Unit): List<DynamicTest> =
        jacksonObjectMapper().readTree(File(System.getProperty("menulabs.domain-examples"), "$file.json"))["cases"].values().map { case ->
            dynamicTest(case["id"].asString()) { check(case["input"], case["expected"]) }
        }

    private fun hoursOf(input: JsonNode): List<OpeningHours> = input["hours"].values().map {
        OpeningHours(DayOfWeek.valueOf(it["day"].asString()), LocalTime.parse(it["opens"].asString()), LocalTime.parse(it["closes"].asString()))
    }
}
