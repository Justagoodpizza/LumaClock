package com.justagoodpizza.lumaclock.model

import androidx.compose.ui.geometry.Offset
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.cos
import kotlin.math.sin

/**
 * Rotation angles for an analog clock, in degrees clockwise from 12 o'clock.
 * Mirrors the iOS ClockHandAngles.
 */
data class ClockHandAngles(val hour: Double, val minute: Double, val second: Double) {
    companion object {
        fun of(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): ClockHandAngles {
            val zdt: ZonedDateTime = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), zone)
            val second = zdt.second + zdt.nano / 1_000_000_000.0
            val minute = zdt.minute + second / 60
            val hour = (zdt.hour % 12) + minute / 60
            return ClockHandAngles(
                hour = hour * 30,
                minute = minute * 6,
                second = second * 6
            )
        }
    }
}

/**
 * Shared dial geometry. Every tick, numeral, and hand uses this one conversion from
 * degrees clockwise from 12 o'clock to a point on screen, so hands can never be
 * drawn with mismatched units.
 */
object ClockDialGeometry {
    fun point(center: Offset, radius: Float, degrees: Double): Offset {
        val radians = Math.toRadians(degrees)
        return Offset(
            x = (center.x + radius * sin(radians)).toFloat(),
            y = (center.y - radius * cos(radians)).toFloat()
        )
    }
}