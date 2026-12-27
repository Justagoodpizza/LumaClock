package com.justagoodpizza.lumaclock.ui

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Reduce-motion preference for animations.
 *
 * Compose 1.7 (the BOM this project pins) has no LocalAccessibility, so read the
 * system animation scale directly: a scale of 0 means the user turned animations
 * off (Developer options "Animation scale", which the Accessibility "Remove
 * animations" toggle also drives on modern Android).
 */
@Composable
fun rememberReduceMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
}