package io.github.velosobr.menulabs.stores

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

private val saoPaulo = ZoneId.of("America/Sao_Paulo")

class StoreHoursTest : StoreSettingsTest() {

    @Test
    fun `a new store has no hours and is closed`() {
        assertEquals(parse("[]"), store["hours"])
        assertEquals(1, store["hoursVersion"].asInt())
        assertEquals(false, store["paused"].asBoolean())
        assertEquals(parse("""{"open":false,"reason":"STORE_CLOSED","nextOpening":null}"""), store["availability"])
    }

    @Test
    fun `the owner opens the store all week`() {
        val changed = saveHours(allWeek).json(expectedStatus = 200)

        assertEquals(parse(allWeek), changed["hours"])
        assertEquals(2, changed["hoursVersion"].asInt())
        assertEquals(parse("""{"open":true,"reason":null,"nextOpening":null}"""), changed["availability"])
        assertEquals(store["profileVersion"], changed["profileVersion"])
        assertEquals(changed, current())
    }

    @Test
    fun `a closed store says when it opens, in the time zone of the store`() {
        val inTwoDays = LocalDate.now(saoPaulo).plusDays(2)

        val changed = saveHours("[${interval(inTwoDays.dayOfWeek.name, "18:30", "02:00")}]").json(expectedStatus = 200)

        val opening = inTwoDays.atTime(LocalTime.of(18, 30)).atZone(saoPaulo).toInstant()
        assertEquals("STORE_CLOSED", changed["availability"]["reason"].asString())
        assertEquals(opening, Instant.parse(changed["availability"]["nextOpening"].asString()))
    }

    @Test
    fun `the hours that pass midnight keep the store open on the next day`() {
        val yesterday = LocalDate.now(saoPaulo).minusDays(1).dayOfWeek.name

        val changed = saveHours("[${interval(yesterday, "23:59", "23:58")}]").json(expectedStatus = 200)

        assertTrue(changed["availability"]["open"].asBoolean() || LocalTime.now(saoPaulo) >= LocalTime.of(23, 58))
    }

    @Test
    fun `the owner removes the hours`() {
        saveHours(allWeek).expectStatus().isOk

        val changed = saveHours("[]", version = 2).json(expectedStatus = 200)

        assertEquals(parse("[]"), changed["hours"])
        assertEquals(store["availability"], changed["availability"])
    }

    @Test
    fun `hours that overlap are refused, also from Sunday to Monday`() {
        val hours = listOf(interval("MONDAY", "00:00", "03:00"), interval("MONDAY", "03:00", "10:00"), interval("SUNDAY", "20:00", "00:01"))

        assertRefused(saveHours("$hours"), "hours[2]")
    }

    @ParameterizedTest
    @CsvSource("24:00, 10:00, opens", "9:00, 10:00, opens", "18:00, 23:60, closes", "18:00, 23:00:00, closes", "'', 10:00, opens")
    fun `a time out of the format is refused`(opens: String, closes: String, field: String) {
        assertRefused(saveHours("[${interval("MONDAY", opens, closes)}]"), "hours[0].$field")
    }

    @Test
    fun `more than 50 intervals are refused`() {
        val hours = List(51) { interval("MONDAY", "00:%02d".format(it), "00:%02d".format(it + 1)) }

        assertRefused(saveHours("$hours"), "hours")
        saveHours("${hours.take(50)}").expectStatus().isOk
    }

    @ParameterizedTest
    @ValueSource(strings = ["{}", """{"hours":[]}""", """{"version":1}""", """{"version":1,"hours":null}""", """{"version":1,"hours":[null]}""", """{"version":1,"hours":[{"day":"FUNDAY"}]}"""])
    fun `an incomplete request is refused`(body: String) {
        change("hours", body).expectStatus().isBadRequest

        assertEquals(store, current())
    }

    @Test
    fun `an edit over an old version is refused and changes nothing`() {
        val saved = saveHours(allWeek).json(expectedStatus = 200)

        assertEquals("EDIT_CONFLICT", saveHours("[]").code(expectedStatus = 409))
        assertEquals("EDIT_CONFLICT", saveHours("[]", version = 3).code(expectedStatus = 409))

        assertEquals(saved, current())
    }

    @Test
    fun `only one of the simultaneous edits is accepted`() {
        val answers = atTheSameTime(8) { saveHours("[${interval("MONDAY", "10:0$it", "11:00")}]").status() }

        assertEquals(listOf(200) + List(7) { 409 }, answers.sorted())
        assertEquals("10:0${answers.indexOf(200)}", current()["hours"][0]["opens"].asString())
        assertEquals(2, current()["hoursVersion"].asInt())
    }
}
