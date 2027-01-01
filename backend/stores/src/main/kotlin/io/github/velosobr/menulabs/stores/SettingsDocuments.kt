package io.github.velosobr.menulabs.stores

import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.readValue
import java.time.DayOfWeek
import java.time.LocalTime

/** The JSON saved with each store. A new field needs a default value, because old stores do not have it. */
@Component
class SettingsDocuments(private val jsonMapper: JsonMapper) {

    fun writeHours(hours: List<OpeningHours>): String =
        jsonMapper.writeValueAsString(hours.map { StoredHours(it.day, it.opens.toString(), it.closes.toString()) })

    fun readHours(content: String): List<OpeningHours> =
        jsonMapper.readValue<List<StoredHours>>(content).map { OpeningHours(it.day, LocalTime.parse(it.opens), LocalTime.parse(it.closes)) }
}

private data class StoredHours(val day: DayOfWeek, val opens: String, val closes: String)
