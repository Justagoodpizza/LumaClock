package com.justagoodpizza.lumaclock

import com.justagoodpizza.lumaclock.model.LockScreenLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LockScreenLayoutTests {
    @Test
    fun testDefaultLayoutMatchesClassicTwoPanelLayout() {
        val layout = LockScreenLayout.fromRaw(
            clockSide = "left",
            digitalOrder = "aboveAnalog",
            digitalSize = "medium",
            analogSize = "medium",
            weatherSize = "medium"
        )

        assertEquals(LockScreenLayout.ClockSide.LEFT, layout.clockSide)
        assertEquals(LockScreenLayout.DigitalOrder.ABOVE_ANALOG, layout.digitalOrder)
        assertEquals(LockScreenLayout.Size.MEDIUM, layout.digitalSize)
        assertEquals(LockScreenLayout.Size.MEDIUM, layout.analogSize)
        assertEquals(LockScreenLayout.Size.MEDIUM, layout.weatherSize)
        assertEquals(1.0f, layout.digitalTimeScale, 0.0001f)
        assertEquals(1.0f, layout.analogScale, 0.0001f)
        assertEquals(1.0f, layout.weatherFontScale, 0.0001f)
        assertEquals(1.0f, layout.weatherSpacingScale, 0.0001f)
        assertTrue(layout.weatherShowsFourColumns)
    }

    @Test
    fun testUnknownValuesFallBackToDefaults() {
        val layout = LockScreenLayout.fromRaw(
            clockSide = "bogus",
            digitalOrder = "bogus",
            digitalSize = "bogus",
            analogSize = "bogus",
            weatherSize = "bogus"
        )

        assertEquals(LockScreenLayout.ClockSide.LEFT, layout.clockSide)
        assertEquals(LockScreenLayout.DigitalOrder.ABOVE_ANALOG, layout.digitalOrder)
        assertEquals(LockScreenLayout.Size.MEDIUM, layout.digitalSize)
        assertEquals(LockScreenLayout.Size.MEDIUM, layout.analogSize)
        assertEquals(LockScreenLayout.Size.MEDIUM, layout.weatherSize)
    }

    @Test
    fun testScaleFactorsIncreaseWithSize() {
        val tiers = listOf(
            LockScreenLayout.Size.SMALL,
            LockScreenLayout.Size.MEDIUM,
            LockScreenLayout.Size.LARGE
        )
        for (index in 1 until tiers.size) {
            val layout = LockScreenLayout.fromRaw(
                clockSide = "left",
                digitalOrder = "aboveAnalog",
                digitalSize = tiers[index].raw,
                analogSize = tiers[index].raw,
                weatherSize = tiers[index].raw
            )
            val smaller = LockScreenLayout.fromRaw(
                clockSide = "left",
                digitalOrder = "aboveAnalog",
                digitalSize = tiers[index - 1].raw,
                analogSize = tiers[index - 1].raw,
                weatherSize = tiers[index - 1].raw
            )

            assertTrue(layout.digitalTimeScale > smaller.digitalTimeScale)
            assertTrue(layout.analogScale > smaller.analogScale)
            assertTrue(layout.weatherFontScale > smaller.weatherFontScale)
            assertTrue(layout.weatherSpacingScale > smaller.weatherSpacingScale)
        }
    }

    @Test
    fun testRawValuesRoundTrip() {
        for (side in LockScreenLayout.ClockSide.entries) {
            assertEquals(side, LockScreenLayout.ClockSide.from(side.raw))
        }
        for (order in LockScreenLayout.DigitalOrder.entries) {
            assertEquals(order, LockScreenLayout.DigitalOrder.from(order.raw))
        }
        for (size in LockScreenLayout.Size.entries) {
            assertEquals(size, LockScreenLayout.Size.from(size.raw))
        }
        // Unknown raws fall back instead of failing, matching the iOS ?? defaults.
        assertEquals(LockScreenLayout.ClockSide.LEFT, LockScreenLayout.ClockSide.from("bogus"))
        assertEquals(
            LockScreenLayout.DigitalOrder.ABOVE_ANALOG,
            LockScreenLayout.DigitalOrder.from("bogus")
        )
        assertEquals(LockScreenLayout.Size.MEDIUM, LockScreenLayout.Size.from("bogus"))
    }

    @Test
    fun testWeatherCompactHidesFourColumns() {
        val compact = LockScreenLayout.fromRaw(
            clockSide = "left",
            digitalOrder = "aboveAnalog",
            digitalSize = "medium",
            analogSize = "medium",
            weatherSize = "small"
        )
        val comfortable = LockScreenLayout.fromRaw(
            clockSide = "left",
            digitalOrder = "aboveAnalog",
            digitalSize = "medium",
            analogSize = "medium",
            weatherSize = "medium"
        )

        assertFalse(compact.weatherShowsFourColumns)
        assertTrue(comfortable.weatherShowsFourColumns)
    }

    @Test
    fun testLayoutIsEquatable() {
        val left = LockScreenLayout.DEFAULT
        val right = left.copy(clockSide = LockScreenLayout.ClockSide.RIGHT)
        assertNotEquals(left, right)
        assertEquals(left, left.copy())
    }

    @Test
    fun testDeveloperModeReplacesTierScalesWithSliderValues() {
        val layout = LockScreenLayout.fromRaw(
            clockSide = "left",
            digitalOrder = "aboveAnalog",
            digitalSize = "large",
            analogSize = "small",
            weatherSize = "small",
            developerMode = true,
            developerDigitalScale = 1.5f,
            developerAnalogScale = 0.9f,
            developerWeatherScale = 2.0f
        )

        assertEquals(1.5f, layout.digitalTimeScale, 0.0001f)
        assertEquals(0.9f, layout.analogScale, 0.0001f)
        assertEquals(2.0f, layout.weatherFontScale, 0.0001f)
        assertEquals(2.0f, layout.weatherSpacingScale, 0.0001f)
        assertTrue(layout.relaxesSizeCaps)
        // Developer mode keeps the four-column grid even when the hidden tier is Compact.
        assertTrue(layout.weatherShowsFourColumns)
    }

    @Test
    fun testDeveloperScalesAreClampedToRange() {
        val layout = LockScreenLayout.fromRaw(
            clockSide = "left",
            digitalOrder = "aboveAnalog",
            digitalSize = "medium",
            analogSize = "medium",
            weatherSize = "medium",
            developerMode = true,
            developerDigitalScale = 9f,
            developerAnalogScale = 0.01f,
            developerWeatherScale = 1.2f
        )

        assertEquals(
            LockScreenLayout.DEVELOPER_SCALE_RANGE.upper,
            layout.developerDigitalScale,
            0.0001f
        )
        assertEquals(
            LockScreenLayout.DEVELOPER_SCALE_RANGE.lower,
            layout.developerAnalogScale,
            0.0001f
        )
        assertEquals(1.2f, layout.developerWeatherScale, 0.0001f)
    }

    @Test
    fun testDeveloperModeOffKeepsTierScales() {
        val layout = LockScreenLayout.fromRaw(
            clockSide = "left",
            digitalOrder = "aboveAnalog",
            digitalSize = "large",
            analogSize = "small",
            weatherSize = "small",
            developerMode = false,
            developerDigitalScale = 1.5f,
            developerAnalogScale = 1.5f,
            developerWeatherScale = 1.5f
        )

        assertEquals(1.22f, layout.digitalTimeScale, 0.0001f)
        assertEquals(0.78f, layout.analogScale, 0.0001f)
        assertEquals(0.88f, layout.weatherFontScale, 0.0001f)
        assertFalse(layout.relaxesSizeCaps)
        assertFalse(layout.weatherShowsFourColumns)
    }
}