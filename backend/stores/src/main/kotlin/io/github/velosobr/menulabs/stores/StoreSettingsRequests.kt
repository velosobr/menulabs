package io.github.velosobr.menulabs.stores

import jakarta.validation.Valid
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.DayOfWeek
import java.time.LocalTime

private const val TIME_PATTERN = "^([01][0-9]|2[0-3]):[0-5][0-9]$"

data class UpdatePauseRequest(val paused: Boolean)

data class UpdateHoursRequest(
    @field:Min(1) val version: Int,
    @field:Valid @field:Size(max = 50) val hours: List<OpeningHoursRequest>,
)

data class OpeningHoursRequest(
    val day: DayOfWeek,
    @field:Pattern(regexp = TIME_PATTERN) val opens: String,
    @field:Pattern(regexp = TIME_PATTERN) val closes: String,
) {
    fun toOpeningHours() = OpeningHours(day, LocalTime.parse(opens), LocalTime.parse(closes))
}
