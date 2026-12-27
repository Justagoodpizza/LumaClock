package com.justagoodpizza.lumaclock.ui

import android.content.Context
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import com.justagoodpizza.lumaclock.model.ClockTheme
import com.justagoodpizza.lumaclock.model.LockScreenLayout

/** Small wrapper over SharedPreferences mirroring the iOS @AppStorage keys. */
class Prefs(context: Context) {
    private val prefs = context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun getString(key: String, default: String): String = prefs.getString(key, default) ?: default
    fun getBoolean(key: String, default: Boolean): Boolean = prefs.getBoolean(key, default)
    fun getFloat(key: String, default: Float): Float = prefs.getFloat(key, default)

    fun set(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun set(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    fun set(key: String, value: Float) {
        prefs.edit().putFloat(key, value).apply()
    }

    companion object {
        const val NAME = "luma_clock_prefs"
    }
}

/** A persisted value exposed as Compose state; writes go straight to SharedPreferences. */
class PersistedString(private val prefs: Prefs, private val key: String, default: String) {
    val state: MutableState<String> = mutableStateOf(prefs.getString(key, default))

    fun set(value: String) {
        state.value = value
        prefs.set(key, value)
    }
}

class PersistedBool(private val prefs: Prefs, private val key: String, default: Boolean) {
    val state: MutableState<Boolean> = mutableStateOf(prefs.getBoolean(key, default))

    fun set(value: Boolean) {
        state.value = value
        prefs.set(key, value)
    }
}

class PersistedFloat(private val prefs: Prefs, private val key: String, default: Float) {
    val state: MutableState<Float> = mutableStateOf(prefs.getFloat(key, default))

    fun set(value: Float) {
        state.value = value
        prefs.set(key, value)
    }
}

/**
 * Every persisted user preference in one place, using the same keys as the iOS app so
 * behavior matches: themes, display toggles, and the full lock-screen layout including
 * developer options.
 */
class LumaSettings(prefs: Prefs) {
    val themeID = PersistedString(prefs, "luma.themeID", ClockTheme.aurora.id)
    val uses24Hour = PersistedBool(prefs, "luma.uses24Hour", false)
    val usesFahrenheit = PersistedBool(prefs, "luma.usesFahrenheit", true)
    val usesDarkMode = PersistedBool(prefs, "luma.usesDarkMode", false)

    val lockScreenClockSide = PersistedString(prefs, "luma.lockScreen.clockSide", "left")
    val lockScreenDigitalOrder = PersistedString(prefs, "luma.lockScreen.digitalOrder", "aboveAnalog")
    val lockScreenDigitalSize = PersistedString(prefs, "luma.lockScreen.digitalSize", "medium")
    val lockScreenAnalogSize = PersistedString(prefs, "luma.lockScreen.analogSize", "medium")
    val lockScreenWeatherSize = PersistedString(prefs, "luma.lockScreen.weatherSize", "medium")

    val developerMode = PersistedBool(prefs, "luma.lockScreen.developerMode", false)
    val developerDigitalScale = PersistedFloat(prefs, "luma.lockScreen.developerDigitalScale", 1.0f)
    val developerAnalogScale = PersistedFloat(prefs, "luma.lockScreen.developerAnalogScale", 1.0f)
    val developerWeatherScale = PersistedFloat(prefs, "luma.lockScreen.developerWeatherScale", 1.0f)

    val theme: ClockTheme
        get() = ClockTheme.themeFor(themeID.state.value, usesDarkMode.state.value)

    val layout: LockScreenLayout
        get() = LockScreenLayout.fromRaw(
            clockSide = lockScreenClockSide.state.value,
            digitalOrder = lockScreenDigitalOrder.state.value,
            digitalSize = lockScreenDigitalSize.state.value,
            analogSize = lockScreenAnalogSize.state.value,
            weatherSize = lockScreenWeatherSize.state.value,
            developerMode = developerMode.state.value,
            developerDigitalScale = developerDigitalScale.state.value,
            developerAnalogScale = developerAnalogScale.state.value,
            developerWeatherScale = developerWeatherScale.state.value
        )

    /** Restores the classic layout, clearing developer options too. */
    fun resetLayout() {
        lockScreenClockSide.set("left")
        lockScreenDigitalOrder.set("aboveAnalog")
        lockScreenDigitalSize.set("medium")
        lockScreenAnalogSize.set("medium")
        lockScreenWeatherSize.set("medium")
        developerMode.set(false)
        developerDigitalScale.set(1.0f)
        developerAnalogScale.set(1.0f)
        developerWeatherScale.set(1.0f)
    }
}