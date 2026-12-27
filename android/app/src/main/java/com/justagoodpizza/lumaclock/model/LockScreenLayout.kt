package com.justagoodpizza.lumaclock.model

/**
 * User-adjustable layout for the Lock Screen view. Persisted via SharedPreferences.
 * Mirrors the iOS LockScreenLayout.
 *
 * Defaults match the classic two-panel layout: digital clock above an analog dial
 * on the left, weather on the right.
 */
data class LockScreenLayout(
    val clockSide: ClockSide,
    val digitalOrder: DigitalOrder,
    val digitalSize: Size,
    val analogSize: Size,
    val weatherSize: Size,
    val developerMode: Boolean,
    val developerDigitalScale: Float,
    val developerAnalogScale: Float,
    val developerWeatherScale: Float
) {
    enum class ClockSide(val raw: String) {
        LEFT("left"),
        RIGHT("right");

        companion object {
            fun from(raw: String): ClockSide = entries.firstOrNull { it.raw == raw } ?: LEFT
        }
    }

    enum class DigitalOrder(val raw: String) {
        ABOVE_ANALOG("aboveAnalog"),
        BELOW_ANALOG("belowAnalog");

        companion object {
            fun from(raw: String): DigitalOrder = entries.firstOrNull { it.raw == raw } ?: ABOVE_ANALOG
        }
    }

    enum class Size(val raw: String) {
        SMALL("small"),
        MEDIUM("medium"),
        LARGE("large");

        companion object {
            fun from(raw: String): Size = entries.firstOrNull { it.raw == raw } ?: MEDIUM
        }
    }

    /**
     * The developer slider range, deliberately wider than the Small/Medium/Large tiers.
     * The settings sheet sliders must stay in sync with this range.
     */
    companion object {
        const val DEVELOPER_SCALE_MIN = 0.5f
        const val DEVELOPER_SCALE_MAX = 2.0f

        val DEVELOPER_SCALE_RANGE: ClosedFloatingPointRange<Float> =
            DEVELOPER_SCALE_MIN..DEVELOPER_SCALE_MAX

        val DEFAULT = LockScreenLayout(
            clockSide = ClockSide.LEFT,
            digitalOrder = DigitalOrder.ABOVE_ANALOG,
            digitalSize = Size.MEDIUM,
            analogSize = Size.MEDIUM,
            weatherSize = Size.MEDIUM,
            developerMode = false,
            developerDigitalScale = 1.0f,
            developerAnalogScale = 1.0f,
            developerWeatherScale = 1.0f
        )

        /** Parses persisted strings; unknown values fall back to the classic layout. */
        fun fromRaw(
            clockSide: String,
            digitalOrder: String,
            digitalSize: String,
            analogSize: String,
            weatherSize: String,
            developerMode: Boolean = false,
            developerDigitalScale: Float = 1.0f,
            developerAnalogScale: Float = 1.0f,
            developerWeatherScale: Float = 1.0f
        ): LockScreenLayout = LockScreenLayout(
            clockSide = ClockSide.from(clockSide),
            digitalOrder = DigitalOrder.from(digitalOrder),
            digitalSize = Size.from(digitalSize),
            analogSize = Size.from(analogSize),
            weatherSize = Size.from(weatherSize),
            developerMode = developerMode,
            developerDigitalScale = clampScale(developerDigitalScale),
            developerAnalogScale = clampScale(developerAnalogScale),
            developerWeatherScale = clampScale(developerWeatherScale)
        )

        private fun clampScale(scale: Float): Float =
            scale.coerceIn(DEVELOPER_SCALE_MIN, DEVELOPER_SCALE_MAX)
    }

    /** Scales applied to the built-in size math. In developer mode each tier collapses to its slider value. */
    val digitalTimeScale: Float
        get() {
            if (developerMode) return developerDigitalScale
            return when (digitalSize) {
                Size.SMALL -> 0.84f
                Size.MEDIUM -> 1.0f
                Size.LARGE -> 1.22f
            }
        }

    val analogScale: Float
        get() {
            if (developerMode) return developerAnalogScale
            return when (analogSize) {
                Size.SMALL -> 0.78f
                Size.MEDIUM -> 1.0f
                Size.LARGE -> 1.18f
            }
        }

    val weatherFontScale: Float
        get() {
            if (developerMode) return developerWeatherScale
            return when (weatherSize) {
                Size.SMALL -> 0.88f
                Size.MEDIUM -> 1.0f
                Size.LARGE -> 1.15f
            }
        }

    val weatherSpacingScale: Float
        get() {
            if (developerMode) return developerWeatherScale
            return when (weatherSize) {
                Size.SMALL -> 0.78f
                Size.MEDIUM -> 1.0f
                Size.LARGE -> 1.22f
            }
        }

    /** Whether the hard pixel caps in the lock-screen size math relax in developer mode. */
    val relaxesSizeCaps: Boolean get() = developerMode

    /**
     * Whether the weather panel shows the four-column metric grid when wide.
     * Developer mode ignores the (hidden) weather tier so the grid stays visible.
     */
    val weatherShowsFourColumns: Boolean get() = developerMode || weatherSize != Size.SMALL
}