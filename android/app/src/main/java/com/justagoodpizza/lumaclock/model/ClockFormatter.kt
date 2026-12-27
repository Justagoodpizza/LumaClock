package com.justagoodpizza.lumaclock.model

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Locale-independent clock formatting so 12/24-hour mode behaves consistently everywhere.
 * Mirrors the iOS ClockFormatter.
 */
object ClockFormatter {
    private val time24Formatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
    private val time12Formatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("h:mm", Locale.US)
    private val hour12Formatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("ha", Locale.US)
    private val secondsFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("ss", Locale.US)
    private val periodFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("a", Locale.US)
    private val dateFormatter: DateTimeFormatter by lazy {
        DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())
    }

    private fun instant(epochMillis: Long) = Instant.ofEpochMilli(epochMillis)

    fun timeString(
        epochMillis: Long,
        use24Hour: Boolean,
        zone: ZoneId = ZoneId.systemDefault()
    ): String {
        val formatter = if (use24Hour) time24Formatter else time12Formatter
        return formatter.withZone(zone).format(instant(epochMillis))
    }

    fun secondsString(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        secondsFormatter.withZone(zone).format(instant(epochMillis))

    fun periodString(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        periodFormatter.withZone(zone).format(instant(epochMillis))

    /** e.g. "Friday, December 25" */
    fun dateString(
        epochMillis: Long,
        zone: ZoneId = ZoneId.systemDefault(),
        locale: Locale? = null
    ): String {
        val formatter = locale
            ?.let { DateTimeFormatter.ofPattern("EEEE, MMMM d", it) }
            ?: dateFormatter
        return formatter.withZone(zone).format(instant(epochMillis))
    }

    /** Compact label for an hourly forecast cell: "3pm" in 12-hour mode, "15:00" in 24-hour mode. */
    fun hourLabel(
        epochMillis: Long,
        zone: ZoneId,
        use24Hour: Boolean
    ): String {
        val formatter = if (use24Hour) time24Formatter else hour12Formatter
        return formatter.withZone(zone).format(instant(epochMillis)).lowercase(Locale.US)
    }

    /** Complete time with AM/PM when needed, e.g. "6:42 AM" or "06:42". */
    fun clockTime(
        epochMillis: Long,
        zone: ZoneId = ZoneId.systemDefault(),
        use24Hour: Boolean
    ): String {
        val time = timeString(epochMillis, use24Hour, zone)
        if (use24Hour) return time
        return "$time ${periodString(epochMillis, zone)}"
    }
}