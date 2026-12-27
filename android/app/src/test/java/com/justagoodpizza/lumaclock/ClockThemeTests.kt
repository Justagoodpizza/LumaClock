package com.justagoodpizza.lumaclock

import androidx.compose.ui.graphics.Color
import com.justagoodpizza.lumaclock.model.ClockTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockThemeTests {
    @Test
    fun testThemeCatalogIsCompleteAndUnique() {
        assertEquals(6, ClockTheme.all.size)
        assertEquals(6, ClockTheme.all.map { it.id }.toSet().size)
        assertEquals(
            listOf("Aurora", "Sunset", "Midnight", "Tidal", "Blossom", "Ember"),
            ClockTheme.all.map { it.name }
        )
    }

    @Test
    fun testThemeLookupAndFallback() {
        assertEquals("Sunset", ClockTheme.themeFor("sunset").name)
        assertEquals(ClockTheme.aurora.id, ClockTheme.themeFor("not-a-real-theme").id)
        val fallbackDark = ClockTheme.themeFor("not-a-real-theme", darkMode = true)
        assertEquals(ClockTheme.aurora.id, fallbackDark.id)
        assertTrue(fallbackDark.isDark)
    }

    @Test
    fun testDarkModeKeepsEachThemeAndDeepensTheBackdrop() {
        assertEquals(6, ClockTheme.all.size)
        for (base in ClockTheme.all) {
            assertFalse(base.isDark)
            val dark = ClockTheme.themeFor(base.id, darkMode = true)

            assertTrue(dark.isDark)
            assertEquals(base.id, dark.id)
            assertEquals(base.name, dark.name)
            assertEquals(base.tagline, dark.tagline)
            assertEquals(base.background.size, dark.background.size)
            assertEquals(base.orbs.size, dark.orbs.size)
            assertEquals(base.swatch.size, dark.swatch.size)

            for ((baseColor, darkColor) in base.background.zip(dark.background)) {
                assertTrue(luminanceOf(darkColor) < luminanceOf(baseColor))
            }

            // Accents stay identical so each mood keeps its identity in dark mode.
            assertEqualsComponents(base.accent, dark.accent)
            assertEqualsComponents(base.accentSecondary, dark.accentSecondary)

            // Darkening a dark theme again is a no-op.
            assertEquals(dark.id, dark.darkVariant.id)
            assertTrue(dark.darkVariant.isDark)
        }
    }

    private fun assertEqualsComponents(expected: Color, actual: Color) {
        assertEquals(expected.red, actual.red, 0.000001f)
        assertEquals(expected.green, actual.green, 0.000001f)
        assertEquals(expected.blue, actual.blue, 0.000001f)
        assertEquals(expected.alpha, actual.alpha, 0.000001f)
    }

    private fun luminanceOf(color: Color): Float =
        0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue
}