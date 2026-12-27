package com.justagoodpizza.lumaclock.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justagoodpizza.lumaclock.model.ClockFormatter
import com.justagoodpizza.lumaclock.model.ClockTheme
import com.justagoodpizza.lumaclock.ui.LumaRoundedFamily
import kotlinx.coroutines.delay

/**
 * Ticking wall-clock millis, refreshed once per second aligned to the second boundary.
 * The Compose stand-in for SwiftUI's TimelineView(.periodic(by: 1.0)).
 */
@Composable
fun rememberTickingNow(): Long {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            val millis = System.currentTimeMillis()
            delay(1000 - millis % 1000)
            now = System.currentTimeMillis()
        }
    }
    return now
}

/**
 * The hero clock. Mirrors the iOS ClockSection.
 */
@Composable
fun ClockSection(
    theme: ClockTheme,
    uses24Hour: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val now = rememberTickingNow()
    val density = LocalDensity.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = if (compact) 2.dp else 12.dp, bottom = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = ClockFormatter.dateString(now),
            color = theme.secondaryText,
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (compact) 14.sp else 16.sp,
            maxLines = 1,
            textAlign = TextAlign.Center
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = if (compact) 2.dp else 4.dp)
        ) {
            Text(
                text = ClockFormatter.timeString(now, uses24Hour),
                maxLines = 1,
                style = TextStyle(
                    color = theme.primaryText,
                    fontFamily = LumaRoundedFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 68.sp else 88.sp,
                    letterSpacing = (-1).sp,
                    shadow = Shadow(
                        color = theme.accent.copy(alpha = 0.30f),
                        blurRadius = with(density) { (if (compact) 18 else 22).dp.toPx() },
                        offset = with(density) { Offset(0f, 8.dp.toPx()) }
                    )
                )
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.Start
            ) {
                if (!uses24Hour) {
                    Text(
                        text = ClockFormatter.periodString(now),
                        color = theme.primaryText,
                        fontFamily = LumaRoundedFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = if (compact) 12.sp else 14.sp,
                        modifier = Modifier
                            .background(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(percent = 50)
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = ClockFormatter.secondsString(now),
                    color = theme.accent,
                    fontFamily = LumaRoundedFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 19.sp else 22.sp
                )
            }
        }
    }
}