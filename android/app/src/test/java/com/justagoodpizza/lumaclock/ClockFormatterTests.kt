package com.justagoodpizza.lumaclock

import com.justagoodpizza.lumaclock.model.ClockFormatter
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

class ClockFormatterTests {
    private val gmt: ZoneId = ZoneId.of("UTC")

    private fun fixedMillis(): Long = ZonedDateTime
        .of(2026, 12, 25, 14, 5, 9, 0, gmt)
        .toInstant()
        .toEpochMilli()

    @Test
    fun test24HourFormatting() {
        val date = fixedMillis()
        assertEquals("14:05", ClockFormatter.timeString(date, use24Hour = true, zone = gmt))
        assertEquals("09", ClockFormatter.secondsString(date, gmt))
        assertEquals("14:05", ClockFormatter.clockTime(date, gmt, use24Hour = true))
        assertEquals("14:05", ClockFormatter.hourLabel(date, gmt, use24Hour = true))
    }

    @Test
    fun test12HourFormatting() {
        val date = fixedMillis()
        assertEquals("2:05", ClockFormatter.timeString(date, use24Hour = false, zone = gmt))
        assertEquals("PM", ClockFormatter.periodString(date, gmt))
        assertEquals("2:05 PM", ClockFormatter.clockTime(date, gmt, use24Hour = false))
        assertEquals("2pm", ClockFormatter.hourLabel(date, gmt, use24Hour = false))
    }

    @Test
    fun testDateString() {
        val result = ClockFormatter.dateString(
            epochMillis = fixedMillis(),
            zone = gmt,
            locale = Locale.forLanguageTag("en-US")
        )
        assertEquals("Friday, December 25", result)
    }
}