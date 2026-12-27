package com.justagoodpizza.lumaclock.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justagoodpizza.lumaclock.R
import com.justagoodpizza.lumaclock.model.ClockDialGeometry
import com.justagoodpizza.lumaclock.model.ClockHandAngles
import com.justagoodpizza.lumaclock.model.ClockTheme
import com.justagoodpizza.lumaclock.ui.LumaRoundedFamily
import com.justagoodpizza.lumaclock.ui.rememberReduceMotionEnabled
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Same curves as the iOS draft (Emil Kowalski tokens):
// strong ease-out cubic-bezier(0.23, 1, 0.32, 1),
// strong ease-in-out cubic-bezier(0.77, 0, 0.175, 1).
private val StrongEaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
private val StrongEaseInOut = CubicBezierEasing(0.77f, 0f, 0.175f, 1f)

private const val Wordmark = "LUMA CLOCK"

/**
 * Launch-time brand animation, shown once per app open before the main UI.
 *
 * The mark assembles itself on the theme background: the sun icon springs in, the
 * "LUMA CLOCK" wordmark staggers up letter by letter, and a mini analog dial winds
 * from 12:00 to the current time — then the whole overlay dissolves into the app.
 * Tap anywhere to skip. Under Reduce Motion it becomes a short fade with no movement.
 * Ports the iOS LaunchAnimationView.
 */
@Composable
fun LaunchAnimation(
    theme: ClockTheme,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotionEnabled()

    var iconShown by remember { mutableStateOf(false) }
    var shownLetterCount by remember { mutableStateOf(0) }
    var dialShown by remember { mutableStateOf(false) }
    var sweepTarget by remember { mutableStateOf(0f) }
    var skipNoteVisible by remember { mutableStateOf(false) }
    var exiting by remember { mutableStateOf(false) }
    var skipped by remember { mutableStateOf(false) }

    // Where each hand points, captured once when the view is created.
    val handAngles = remember { ClockHandAngles.of(System.currentTimeMillis()) }

    // Choreography timeline (seconds from appear):
    //   icon 0.05 (spring 0.5) · letters from 0.05, 28ms stagger, 0.32 each
    //   dial 0.30 (0.3) · hand wind-up 0.42 (0.6) · hold · exit (~1.43 total)
    LaunchedEffect(Unit) {
        if (reduceMotion) {
            // Fade only: no stagger, no wind-up, no scale. The dial appears at the
            // correct time already.
            sweepTarget = 1f
            delay(50)
            iconShown = true
            shownLetterCount = Wordmark.length
            dialShown = true
            skipNoteVisible = true
            delay(450)
            exiting = true
        } else {
            delay(50)
            iconShown = true

            // Letters run concurrently with the dial and the wind-up.
            launch {
                for (index in Wordmark.indices) {
                    if (index > 0) delay(28)
                    shownLetterCount = index + 1
                }
            }

            delay(250)
            dialShown = true

            delay(120)
            // The hands wind from 12 o'clock to the captured time. Angle = target *
            // sweep, so the motion is monotonic no matter what time the app was opened.
            sweepTarget = 1f
            skipNoteVisible = true

            delay(730)
            exiting = true
        }
    }

    // Exit: fade out (and scale up slightly), then hand control back to the app.
    val overlayAlpha = remember { Animatable(1f) }
    val overlayScale = remember { Animatable(1f) }
    LaunchedEffect(exiting) {
        if (exiting) {
            val exitSpec: AnimationSpec<Float> = if (skipped) {
                tween(durationMillis = 150, easing = StrongEaseOut)
            } else {
                tween(durationMillis = 280, easing = StrongEaseInOut)
            }
            launch { overlayAlpha.animateTo(0f, exitSpec) }
            if (!reduceMotion && !skipped) {
                launch {
                    overlayScale.animateTo(1.06f, tween(durationMillis = 280, easing = StrongEaseInOut))
                }
            }
            delay(if (skipped) 160 else 300)
            onFinished()
        }
    }

    val skipNoteAlpha by animateFloatAsState(
        targetValue = if (skipNoteVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "skipNoteAlpha"
    )

    // Read animated values in composition so the graphicsLayer captures plain floats.
    val overlayAlphaValue = overlayAlpha.value
    val overlayScaleValue = overlayScale.value

    Box(
        modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures {
                    if (!exiting) {
                        skipped = true
                        exiting = true
                    }
                }
            }
    ) {
        AnimatedThemeBackground(theme)

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = overlayAlphaValue
                    scaleX = overlayScaleValue
                    scaleY = overlayScaleValue
                }
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                LaunchIcon(theme = theme, iconShown = iconShown, reduceMotion = reduceMotion)

                Row {
                    Wordmark.forEachIndexed { index, character ->
                        LaunchLetter(
                            character = character.toString(),
                            shown = shownLetterCount > index,
                            reduceMotion = reduceMotion
                        )
                    }
                }

                LaunchDial(
                    theme = theme,
                    shown = dialShown,
                    sweep = sweepTarget,
                    handAngles = handAngles,
                    reduceMotion = reduceMotion
                )
            }
        }

        Text(
            text = "TAP TO SKIP",
            color = Color.White.copy(alpha = 0.4f * skipNoteAlpha),
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.4.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 34.dp)
        )
    }
}

@Composable
private fun LaunchIcon(
    theme: ClockTheme,
    iconShown: Boolean,
    reduceMotion: Boolean
) {
    val alpha by animateFloatAsState(
        targetValue = if (iconShown) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "iconAlpha"
    )
    val scale = remember { Animatable(if (reduceMotion) 1f else 0.82f) }
    LaunchedEffect(iconShown) {
        if (iconShown && !reduceMotion) {
            // Apple-style spring; the iOS draft uses spring(duration: 0.5, bounce: 0.2).
            scale.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = 300f))
        }
    }
    val iconScale = scale.value

    Box(contentAlignment = Alignment.Center) {
        // Glow halo behind the mark.
        Box(
            Modifier
                .size(96.dp)
                .background(
                    shape = CircleShape,
                    brush = Brush.radialGradient(
                        colors = listOf(theme.accent.copy(alpha = 0.30f * alpha), Color.Transparent)
                    )
                )
        )
        Icon(
            painter = painterResource(R.drawable.ic_sun_horizon),
            contentDescription = null,
            tint = theme.accent.copy(alpha = alpha),
            modifier = Modifier
                .size(42.dp)
                .graphicsLayer {
                    if (!reduceMotion) {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
                }
        )
    }
}

@Composable
private fun LaunchLetter(character: String, shown: Boolean, reduceMotion: Boolean) {
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = if (reduceMotion) {
            tween(durationMillis = 350)
        } else {
            tween(durationMillis = 320, easing = StrongEaseOut)
        },
        label = "letterAlpha"
    )

    Text(
        text = character,
        color = Color.White.copy(alpha = alpha),
        fontFamily = LumaRoundedFamily,
        fontWeight = FontWeight.Black,
        fontSize = 22.sp,
        letterSpacing = 2.2.sp,
        modifier = if (reduceMotion) {
            Modifier
        } else {
            Modifier.offset(y = 10.dp * (1f - alpha))
        }
    )
}

/**
 * A simplified analog dial in the app's dial language: ring, major ticks, and hands
 * that wind from 12 o'clock to the captured time as `sweep` goes 0 → 1.
 */
@Composable
private fun LaunchDial(
    theme: ClockTheme,
    shown: Boolean,
    sweep: Float,
    handAngles: ClockHandAngles,
    reduceMotion: Boolean
) {
    val visibility by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = if (reduceMotion) {
            tween(durationMillis = 350)
        } else {
            tween(durationMillis = 300, easing = StrongEaseOut)
        },
        label = "dialVisibility"
    )
    val dialScale by animateFloatAsState(
        targetValue = if (shown) 1f else 0.9f,
        animationSpec = if (reduceMotion) {
            tween(durationMillis = 1)
        } else {
            tween(durationMillis = 300, easing = StrongEaseOut)
        },
        label = "dialScale"
    )
    val sweepValue by animateFloatAsState(
        targetValue = sweep,
        animationSpec = if (reduceMotion) {
            tween(durationMillis = 1)
        } else {
            tween(durationMillis = 600, easing = StrongEaseOut)
        },
        label = "dialSweep"
    )

    val visibilityValue = visibility
    val dialScaleValue = dialScale

    Canvas(
        Modifier
            .size(132.dp)
            .graphicsLayer {
                alpha = visibilityValue
                if (!reduceMotion) {
                    scaleX = dialScaleValue
                    scaleY = dialScaleValue
                }
            }
    ) {
        val side = minOf(size.width, size.height)
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = side / 2f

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

        for (tick in 0 until 12) {
            val degrees = tick * 30.0
            drawLine(
                color = theme.primaryText.copy(alpha = 0.75f),
                start = ClockDialGeometry.point(center, radius * 0.84f, degrees),
                end = ClockDialGeometry.point(center, radius * 0.94f, degrees),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Hands wind from 12 o'clock: angle = target * sweep.
        drawLaunchHand(center, radius, handAngles.hour * sweepValue, 0.46f, 0f, 0.050f, theme.primaryText)
        drawLaunchHand(center, radius, handAngles.minute * sweepValue, 0.66f, 0f, 0.032f, theme.primaryText)
        drawLaunchHand(center, radius, handAngles.second * sweepValue, 0.75f, 0.16f, 0.017f, theme.accent)

        drawCircle(color = theme.accent, radius = side * 0.028f, center = center)
        drawCircle(color = theme.primaryText, radius = side * 0.011f, center = center)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLaunchHand(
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
        cap = StrokeCap.Round
    )
}