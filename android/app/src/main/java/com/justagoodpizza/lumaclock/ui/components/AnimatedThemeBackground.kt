package com.justagoodpizza.lumaclock.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.justagoodpizza.lumaclock.model.ClockTheme
import com.justagoodpizza.lumaclock.ui.rememberReduceMotionEnabled
import kotlin.math.roundToInt

/**
 * Full-screen gradient with slowly drifting color orbs. Respects Reduce Motion.
 * Ports the iOS AnimatedThemeBackground.
 */
@Composable
fun AnimatedThemeBackground(
    theme: ClockTheme,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotionEnabled()
    val transition = rememberInfiniteTransition(label = "orbs")

    val progress: State<Float> = if (reduceMotion) {
        remember { mutableStateOf(0f) }
    } else {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 11_000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "orbDrift"
        )
    }

    BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        // Backdrop gradient, topLeading to bottomTrailing like the iOS LinearGradient.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = theme.background,
                        start = Offset.Zero,
                        end = Offset(widthPx, heightPx)
                    )
                )
        )

        orb(theme, color = theme.orbs[0], stops = orbStops(theme), progress = progress,
            startX = 0.28f, startY = 0.10f, endX = 0.12f, endY = 0.18f, sizeFactor = 0.95f,
            widthPx = widthPx, heightPx = heightPx)

        orb(theme, color = theme.orbs[1], stops = orbStops(theme), progress = progress,
            startX = 0.82f, startY = 0.24f, endX = 0.96f, endY = 0.34f, sizeFactor = 0.90f,
            widthPx = widthPx, heightPx = heightPx)

        orb(theme, color = theme.orbs[2], stops = orbStops(theme), progress = progress,
            startX = 0.56f, startY = 0.78f, endX = 0.30f, endY = 0.88f, sizeFactor = 1.05f,
            widthPx = widthPx, heightPx = heightPx)

        // Shade overlay, same stops as iOS.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.02f),
                            Color.Black.copy(alpha = 0.10f),
                            Color.Black.copy(alpha = 0.32f)
                        )
                    )
                )
        )
    }
}

private fun orbStops(theme: ClockTheme): List<Float> =
    if (theme.isDark) listOf(0.42f, 0.16f, 0f) else listOf(0.68f, 0.26f, 0f)

@Composable
private fun orb(
    theme: ClockTheme,
    color: Color,
    stops: List<Float>,
    progress: State<Float>,
    startX: Float,
    startY: Float,
    endX: Float,
    endY: Float,
    sizeFactor: Float,
    widthPx: Float,
    heightPx: Float
) {
    val p = progress.value
    val cx = (startX + (endX - startX) * p) * widthPx
    val cy = (startY + (endY - startY) * p) * heightPx
    val size = widthPx * sizeFactor
    val radius = size / 2

    Box(
        Modifier
            .offset {
                IntOffset(
                    (cx - radius).roundToInt(),
                    (cy - radius).roundToInt()
                )
            }
            .size(with(LocalDensity.current) { size.toDp() })
            .background(
                shape = CircleShape,
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = stops[0]),
                        color.copy(alpha = stops[1]),
                        color.copy(alpha = stops[2])
                    ),
                    center = Offset(radius, radius),
                    radius = radius
                )
            )
            .blur(24.dp)
    )
}