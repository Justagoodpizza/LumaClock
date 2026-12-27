package com.justagoodpizza.lumaclock.model

import androidx.compose.ui.graphics.Color

/**
 * A complete color mood for the app: backdrop, glowing orbs, glass tint, and accents.
 * Mirrors the iOS ClockTheme.
 */
data class ClockTheme(
    val id: String,
    val name: String,
    val tagline: String,
    val background: List<Color>,
    val orbs: List<Color>,
    val accent: Color,
    val accentSecondary: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val cardFill: Color,
    val cardStroke: Color,
    val swatch: List<Color>,
    val isDark: Boolean
) {
    /**
     * The same mood in dark mode: deeper backdrop, ink-dark surfaces, and the original
     * accent colors so each theme still reads as itself.
     */
    val darkVariant: ClockTheme
        get() {
            if (isDark) return this
            return ClockTheme(
                id = id,
                name = name,
                tagline = tagline,
                background = background.map { it.darkerBy(0.48) },
                orbs = orbs,
                accent = accent,
                accentSecondary = accentSecondary,
                primaryText = Color.White,
                secondaryText = Color.White.copy(alpha = 0.62f),
                cardFill = Color(0xFF05070D).copy(alpha = 0.58f),
                cardStroke = Color.White.copy(alpha = 0.11f),
                swatch = swatch,
                isDark = true
            )
        }

    companion object {
        /** Creates a color from a 24-bit RGB hex value such as 0x6EF7C5. */
        fun colorFromHex(hex: Int, alpha: Float = 1.0f): Color {
            val red = ((hex shr 16) and 0xFF) / 255.0
            val green = ((hex shr 8) and 0xFF) / 255.0
            val blue = (hex and 0xFF) / 255.0
            return Color(red.toFloat(), green.toFloat(), blue.toFloat(), alpha)
        }

        fun themeFor(id: String, darkMode: Boolean = false): ClockTheme {
            val base = all.firstOrNull { it.id == id } ?: aurora
            return if (darkMode) base.darkVariant else base
        }

        val all: List<ClockTheme>
            get() = listOf(aurora, sunset, midnight, tidal, blossom, ember)

        val aurora = ClockTheme(
            id = "aurora",
            name = "Aurora",
            tagline = "Northern lights",
            background = listOf(colorFromHex(0x061826), colorFromHex(0x0B2B3A), colorFromHex(0x151A46)),
            orbs = listOf(colorFromHex(0x35F2B2), colorFromHex(0x6A6CFF), colorFromHex(0x20C7E0)),
            accent = colorFromHex(0x6EF7C5),
            accentSecondary = colorFromHex(0x8DA6FF),
            primaryText = Color.White,
            secondaryText = Color.White.copy(alpha = 0.68f),
            cardFill = Color.White.copy(alpha = 0.08f),
            cardStroke = Color.White.copy(alpha = 0.16f),
            swatch = listOf(colorFromHex(0x35F2B2), colorFromHex(0x6A6CFF)),
            isDark = false
        )

        val sunset = ClockTheme(
            id = "sunset",
            name = "Sunset",
            tagline = "Golden hour",
            background = listOf(colorFromHex(0x2A103B), colorFromHex(0x6D2247), colorFromHex(0xB8452F)),
            orbs = listOf(colorFromHex(0xFF8A5B), colorFromHex(0xFFC15E), colorFromHex(0xD95B8A)),
            accent = colorFromHex(0xFFC36B),
            accentSecondary = colorFromHex(0xFF8D7A),
            primaryText = Color.White,
            secondaryText = Color.White.copy(alpha = 0.72f),
            cardFill = Color.White.copy(alpha = 0.10f),
            cardStroke = Color.White.copy(alpha = 0.16f),
            swatch = listOf(colorFromHex(0xFFC36B), colorFromHex(0xFF8D7A)),
            isDark = false
        )

        val midnight = ClockTheme(
            id = "midnight",
            name = "Midnight",
            tagline = "Quiet indigo",
            background = listOf(colorFromHex(0x03040B), colorFromHex(0x0B0F24), colorFromHex(0x1A2147)),
            orbs = listOf(colorFromHex(0x4F63FF), colorFromHex(0x8C9BFF), colorFromHex(0x3C2A85)),
            accent = colorFromHex(0xC7D2FF),
            accentSecondary = colorFromHex(0x8AA0FF),
            primaryText = Color.White,
            secondaryText = Color.White.copy(alpha = 0.62f),
            cardFill = Color.White.copy(alpha = 0.065f),
            cardStroke = Color.White.copy(alpha = 0.16f),
            swatch = listOf(colorFromHex(0xC7D2FF), colorFromHex(0x4F63FF)),
            isDark = false
        )

        val tidal = ClockTheme(
            id = "tidal",
            name = "Tidal",
            tagline = "Deep sea blue",
            background = listOf(colorFromHex(0x031826), colorFromHex(0x06324A), colorFromHex(0x0A4E63)),
            orbs = listOf(colorFromHex(0x22D3EE), colorFromHex(0x3B82F6), colorFromHex(0x2DD4BF)),
            accent = colorFromHex(0x7DEBFF),
            accentSecondary = colorFromHex(0x76B5FF),
            primaryText = Color.White,
            secondaryText = Color.White.copy(alpha = 0.68f),
            cardFill = Color.White.copy(alpha = 0.08f),
            cardStroke = Color.White.copy(alpha = 0.16f),
            swatch = listOf(colorFromHex(0x7DEBFF), colorFromHex(0x76B5FF)),
            isDark = false
        )

        val blossom = ClockTheme(
            id = "blossom",
            name = "Blossom",
            tagline = "Soft dusk pink",
            background = listOf(colorFromHex(0x22102E), colorFromHex(0x4C1F4F), colorFromHex(0x8E3A68)),
            orbs = listOf(colorFromHex(0xFF8FC7), colorFromHex(0xC084FC), colorFromHex(0xFF6B9A)),
            accent = colorFromHex(0xFFD0E4),
            accentSecondary = colorFromHex(0xF5A3FF),
            primaryText = Color.White,
            secondaryText = Color.White.copy(alpha = 0.72f),
            cardFill = Color.White.copy(alpha = 0.10f),
            cardStroke = Color.White.copy(alpha = 0.16f),
            swatch = listOf(colorFromHex(0xFFD0E4), colorFromHex(0xF5A3FF)),
            isDark = false
        )

        val ember = ClockTheme(
            id = "ember",
            name = "Ember",
            tagline = "Warm firelight",
            background = listOf(colorFromHex(0x140A09), colorFromHex(0x3A1510), colorFromHex(0x6E2A12)),
            orbs = listOf(colorFromHex(0xFF6B35), colorFromHex(0xF59E0B), colorFromHex(0xE11D48)),
            accent = colorFromHex(0xFFCD75),
            accentSecondary = colorFromHex(0xFF8A5B),
            primaryText = Color.White,
            secondaryText = Color.White.copy(alpha = 0.68f),
            cardFill = Color.White.copy(alpha = 0.08f),
            cardStroke = Color.White.copy(alpha = 0.16f),
            swatch = listOf(colorFromHex(0xFFCD75), colorFromHex(0xFF8A5B)),
            isDark = false
        )
    }
}

/** Multiplies the RGB components by [factor] while preserving alpha. */
fun Color.darkerBy(factor: Double): Color = Color(
    red = (red * factor).toFloat(),
    green = (green * factor).toFloat(),
    blue = (blue * factor).toFloat(),
    alpha = alpha
)