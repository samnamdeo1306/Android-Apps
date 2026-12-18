package dev.notesmaker.core.ui

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Dates and times as screens show them. Plain `java.time`, so ViewModels format on the JVM and
 * tests pass a fixed zone and locale.
 */
class DisplayFormats(zone: ZoneId, locale: Locale) {
    private val dateTimes = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .withLocale(locale)
        .withZone(zone)

    /** "18 Dec 2026, 09:30" in the device's zone and locale. */
    fun dateTime(epochMs: Long): String = dateTimes.format(Instant.ofEpochMilli(epochMs))

    companion object {
        fun system(): DisplayFormats = DisplayFormats(ZoneId.systemDefault(), Locale.getDefault())

        /** A length or a position on the session timeline: "1:02:05" or "4:07". */
        fun duration(ms: Long): String {
            val totalSeconds = ms.coerceAtLeast(0) / 1000
            val hours = totalSeconds / 3600
            val minutes = totalSeconds % 3600 / 60
            val seconds = totalSeconds % 60
            return if (hours > 0) {
                String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds)
            } else {
                String.format(Locale.ROOT, "%d:%02d", minutes, seconds)
            }
        }
    }
}
