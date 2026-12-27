package com.justagoodpizza.lumaclock.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.justagoodpizza.lumaclock.model.ClockDialGeometry
import com.justagoodpizza.lumaclock.model.ClockHandAngles
import com.justagoodpizza.lumaclock.model.ClockTheme
import com.justagoodpizza.lumaclock.ui.LumaRoundedFamily
import androidx.compose.ui.text.font.FontWeight

/**
 * A real analog clock: ticking second hand, sweeping hour and minute hands.
 * Ports the iOS AnalogClockView; the caller supplies the epoch millis so the dial
 * always shows the exact instant the digital clock is displaying.
 */
@Composable
fun AnalogClock(
    theme: ClockTheme,
    epochMillis: Long,
    modifier: Modifier = Modifier,
    showNumerals: Boolean = true
) {
    val angles = remember(epochMillis) { ClockHandAngles.of(epochMillis) }
    val textMeasurer = rememberTextMeasurer()

    Canvas(
        modifier.aspectRatio(1f)
    ) {
        val side = minOf(size.width, size.height)
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = side / 2f

        // Face
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (theme.isDark) 0.06f else 0.10f),
                    Color.Black.copy(alpha = if (theme.isDark) 0.30f else 0.22f)
                ),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )

        // Rings
        drawCircle(
            color = theme.cardStroke,
            radius = radius - 1.dp.toPx(),
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawCircle(
            color = theme.accent.copy(alpha = 0.20f),
            radius = radius * 0.945f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )

        // Ticks
        for (tick in 0 until 60) {
            val isMajor = tick % 5 == 0
            val degrees = tick * 6.0
            val outer = radius * 0.94f
            val inner = radius * (if (isMajor) 0.85f else 0.895f)
            drawLine(
                color = if (isMajor) theme.primaryText.copy(alpha = 0.75f)
                else theme.secondaryText.copy(alpha = 0.32f),
                start = ClockDialGeometry.point(center, inner, degrees),
                end = ClockDialGeometry.point(center, outer, degrees),
                // Inside DrawScope, `density` is already the Float scale factor.
                strokeWidth = (if (isMajor) 2.2f else 1.1f) * density,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }

        // Numerals
        if (showNumerals) {
            for (hour in 1..12) {
                val point = ClockDialGeometry.point(center, radius * 0.71f, hour * 30.0)
                val fontSize = with(density) { (side * 0.080f).toSp() }
                val layout = textMeasurer.measure(
                    text = hour.toString(),
                    style = TextStyle(
                        color = if (hour == 12) theme.accent else theme.primaryText.copy(alpha = 0.92f),
                        fontSize = fontSize,
                        fontFamily = LumaRoundedFamily,
                        fontWeight = FontWeight.Black
                    )
                )
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(
                        x = point.x - layout.size.width / 2f,
                        y = point.y - layout.size.height / 2f
                    )
                )
            }
        }

        // Hands — ClockHandAngles are already degrees clockwise from 12.
        drawHand(center, radius, angles.hour, length = 0.48f, tail = 0f, width = 0.052f, color = theme.primaryText)
        drawHand(center, radius, angles.minute, length = 0.68f, tail = 0f, width = 0.034f, color = theme.primaryText)
        drawHand(center, radius, angles.second, length = 0.77f, tail = 0.16f, width = 0.018f, color = theme.accent)

        // Center dots
        drawCircle(
            color = theme.accent,
            radius = side * 0.028f,
            center = center
        )
        drawCircle(
            color = theme.primaryText,
            radius = side * 0.011f,
            center = center
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHand(
    center: Offset,
    radius: Float,
    degrees: Double,
    length: Float,
    tail: Float,
    width: Float,
    color: Color
) {
    drawLine(
        color = color,
        start = ClockDialGeometry.point(center, -radius * tail, degrees),
        end = ClockDialGeometry.point(center, radius * length, degrees),
        strokeWidth = radius * width,
        cap = androidx.compose.ui.graphics.StrokeCap.Round
    )
}