package com.justagoodpizza.lumaclock

import androidx.compose.ui.geometry.Offset
import com.justagoodpizza.lumaclock.model.ClockDialGeometry
import com.justagoodpizza.lumaclock.model.ClockHandAngles
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class ClockHandAnglesTests {
    private val gmt: ZoneId = ZoneId.of("UTC")

    private fun millis(hour: Int, minute: Int, second: Int, nanos: Int = 0): Long =
        ZonedDateTime.of(2026, 12, 25, hour, minute, second, nanos, gmt)
            .toInstant()
            .toEpochMilli()

    @Test
    fun testThreeOClock() {
        val angles = ClockHandAngles.of(millis(3, 0, 0), gmt)
        assertEquals(90.0, angles.hour, 0.0001)
        assertEquals(0.0, angles.minute, 0.0001)
        assertEquals(0.0, angles.second, 0.0001)
    }

    @Test
    fun testHandsSweepWithSmallerUnits() {
        // 6:30:15 means the hour hand has moved half a minute past 6:30
        // (6.50417 * 30 = 195.125 degrees) and the minute hand is halfway past 30.
        val angles = ClockHandAngles.of(millis(6, 30, 15), gmt)
        assertEquals(195.125, angles.hour, 0.0001)
        assertEquals(181.5, angles.minute, 0.0001)
        assertEquals(90.0, angles.second, 0.0001)
    }

    @Test
    fun testMidnightAndLateEveningWrapAroundTwelve() {
        val midnight = ClockHandAngles.of(millis(0, 0, 0), gmt)
        assertEquals(0.0, midnight.hour, 0.0001)
        assertEquals(0.0, midnight.minute, 0.0001)
        assertEquals(0.0, midnight.second, 0.0001)

        val evening = ClockHandAngles.of(millis(23, 59, 59), gmt)
        assertEquals(359.9917, evening.hour, 0.001)
        assertEquals(359.9, evening.minute, 0.001)
        assertEquals(354.0, evening.second, 0.001)
    }

    @Test
    fun testUsesRequestedTimeZone() {
        // 14:05:09 UTC is 09:05:09 in New York (EST, UTC-5) in December.
        val instant = millis(14, 5, 9)
        val newYork = ZoneId.of("America/New_York")
        val angles = ClockHandAngles.of(instant, newYork)
        val minutes = 5 + 9.0 / 60.0

        assertEquals((9 + minutes / 60) * 30, angles.hour, 0.0001)
        assertEquals(minutes * 6, angles.minute, 0.0001)
        assertEquals(54.0, angles.second, 0.0001)
    }

    @Test
    fun testSubsecondSweep() {
        val angles = ClockHandAngles.of(millis(10, 0, 0, 500_000_000), gmt)
        assertEquals(3.0, angles.second, 0.0001)
        assertEquals(0.05, angles.minute, 0.0001)
        assertEquals(300.00417, angles.hour, 0.001)
    }

    @Test
    fun testDialGeometryMapsDegreesClockwiseFromTwelve() {
        val center = Offset(10f, 20f)

        val top = ClockDialGeometry.point(center, 100f, 0.0)
        assertEquals(10f, top.x, 0.0001f)
        assertEquals(-80f, top.y, 0.0001f)

        val right = ClockDialGeometry.point(center, 100f, 90.0)
        assertEquals(110f, right.x, 0.0001f)
        assertEquals(20f, right.y, 0.0001f)

        val bottom = ClockDialGeometry.point(center, 100f, 180.0)
        assertEquals(10f, bottom.x, 0.0001f)
        assertEquals(120f, bottom.y, 0.0001f)

        val left = ClockDialGeometry.point(center, 100f, 270.0)
        assertEquals(-90f, left.x, 0.0001f)
        assertEquals(20f, left.y, 0.0001f)
    }

    @Test
    fun testHandAnglesPointWhereTheClockSays() {
        // 3:00:00 — the hour hand points due right (3 o'clock).
        val three = ClockHandAngles.of(millis(3, 0, 0), gmt)
        val hourTip = ClockDialGeometry.point(Offset.Zero, 100f, three.hour)
        assertEquals(100f, hourTip.x, 0.0001f)
        assertEquals(0f, hourTip.y, 0.0001f)

        // 6:30:15 — the hour hand points below-left (between 6 and 7), the minute
        // hand points just past 6, and the second hand points due right.
        val halfPast = ClockHandAngles.of(millis(6, 30, 15), gmt)
        val halfHour = ClockDialGeometry.point(Offset.Zero, 100f, halfPast.hour)
        assertEquals(-26.09f, halfHour.x, 0.05f)
        assertEquals(96.54f, halfHour.y, 0.05f)
        val minute = ClockDialGeometry.point(Offset.Zero, 100f, halfPast.minute)
        assertEquals(-2.62f, minute.x, 0.05f)
        assertEquals(99.97f, minute.y, 0.05f)
        val second = ClockDialGeometry.point(Offset.Zero, 100f, halfPast.second)
        assertEquals(100f, second.x, 0.0001f)
        assertEquals(0f, second.y, 0.0001f)
    }
}