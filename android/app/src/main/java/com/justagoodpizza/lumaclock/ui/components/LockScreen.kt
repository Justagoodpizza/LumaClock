package com.justagoodpizza.lumaclock.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.justagoodpizza.lumaclock.R
import com.justagoodpizza.lumaclock.model.ClockFormatter
import com.justagoodpizza.lumaclock.model.ClockTheme
import com.justagoodpizza.lumaclock.model.LockScreenLayout
import com.justagoodpizza.lumaclock.model.WeatherCodeMapper
import com.justagoodpizza.lumaclock.model.WeatherSnapshot
import com.justagoodpizza.lumaclock.model.WeatherUnits
import com.justagoodpizza.lumaclock.ui.LumaRoundedFamily
import com.justagoodpizza.lumaclock.ui.WeatherViewModel
import com.justagoodpizza.lumaclock.ui.weatherIconRes

/**
 * Full-screen, lock-screen-style clock: digital time and an analog dial on one side,
 * weather on the other. The panel order, sizes, and stacking order come from [layout]
 * so the user can tune them from the settings menu. Ports the iOS LockScreenView.
 *
 * All size math runs in Dp; font sizes convert to sp and gradient/shadow radii to px
 * at the edges through Density.
 */
@Composable
fun LockScreen(
    weather: WeatherViewModel.UiState,
    theme: ClockTheme,
    uses24Hour: Boolean,
    usesFahrenheit: Boolean,
    layout: LockScreenLayout,
    onUnlock: () -> Unit,
    onChooseCity: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val availableWidth = maxWidth
        val availableHeight = maxHeight
        val landscape = availableWidth > availableHeight

        val horizontalPadding = if (landscape) 14.dp else 12.dp
        val columnSpacing = if (landscape) 12.dp else 10.dp
        val headerHeight = if (landscape) 32.dp else 36.dp
        val verticalSpacing = if (landscape) 6.dp else 10.dp

        // Cap the content width so the lock screen stays readable on tablets.
        val contentWidth = min(
            max(220.dp, availableWidth - horizontalPadding * 2),
            if (landscape) 1240.dp else 760.dp
        )
        val contentHeight = max(160.dp, availableHeight - headerHeight - verticalSpacing - 8.dp)
        val clockWidth = (contentWidth - columnSpacing) * (if (landscape) 0.46f else 0.47f)
        val weatherWidth = contentWidth - columnSpacing - clockWidth
        val clockSideLeft = layout.clockSide == LockScreenLayout.ClockSide.LEFT

        Box(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(verticalSpacing),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LockHeader(
                    theme = theme,
                    headerHeight = headerHeight,
                    contentWidth = contentWidth,
                    landscape = landscape,
                    onUnlock = onUnlock
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(columnSpacing),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.size(width = contentWidth, height = contentHeight)
                ) {
                    if (clockSideLeft) {
                        LockClockPanel(
                            theme = theme,
                            uses24Hour = uses24Hour,
                            layout = layout,
                            landscape = landscape,
                            width = clockWidth,
                            height = contentHeight
                        )
                        LockWeatherPanel(
                            weather = weather,
                            theme = theme,
                            uses24Hour = uses24Hour,
                            usesFahrenheit = usesFahrenheit,
                            layout = layout,
                            landscape = landscape,
                            width = weatherWidth,
                            height = contentHeight,
                            onChooseCity = onChooseCity,
                            onRetry = onRetry
                        )
                    } else {
                        LockWeatherPanel(
                            weather = weather,
                            theme = theme,
                            uses24Hour = uses24Hour,
                            usesFahrenheit = usesFahrenheit,
                            layout = layout,
                            landscape = landscape,
                            width = weatherWidth,
                            height = contentHeight,
                            onChooseCity = onChooseCity,
                            onRetry = onRetry
                        )
                        LockClockPanel(
                            theme = theme,
                            uses24Hour = uses24Hour,
                            layout = layout,
                            landscape = landscape,
                            width = clockWidth,
                            height = contentHeight
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LockHeader(
    theme: ClockTheme,
    headerHeight: androidx.compose.ui.unit.Dp,
    contentWidth: androidx.compose.ui.unit.Dp,
    landscape: Boolean,
    onUnlock: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .size(width = contentWidth, height = headerHeight)
            .padding(horizontal = 4.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_lock),
            contentDescription = null,
            tint = theme.accent,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = "LOCK SCREEN",
            color = theme.primaryText.copy(alpha = 0.92f),
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            letterSpacing = 2.sp,
            maxLines = 1
        )
        Spacer(Modifier.weight(1f, true))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .background(theme.cardFill, RoundedCornerShape(percent = 50))
                .border(1.dp, theme.cardStroke, RoundedCornerShape(percent = 50))
                .clickable(onClick = onUnlock)
                .padding(horizontal = 13.dp, vertical = if (landscape) 6.dp else 8.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_lock_open),
                contentDescription = "Exit Lock Screen",
                tint = theme.primaryText,
                modifier = Modifier.size(10.dp)
            )
            Text(
                text = "Unlock",
                color = theme.primaryText,
                fontFamily = LumaRoundedFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

// MARK: - Clock panel

@Composable
private fun LockClockPanel(
    theme: ClockTheme,
    uses24Hour: Boolean,
    layout: LockScreenLayout,
    landscape: Boolean,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp
) {
    val density = LocalDensity.current
    val now = rememberTickingNow()

    val horizontalPadding = if (landscape) 16.dp else 8.dp
    val verticalPadding = if (landscape) 10.dp else 16.dp
    val innerWidth = max(64.dp, width - horizontalPadding * 2)
    val innerHeight = max(120.dp, height - verticalPadding * 2)

    // Developer mode relaxes the hard pixel caps so the developer sliders can
    // push the clocks past the Small/Medium/Large limits.
    val timeCap = if (layout.relaxesSizeCaps) 240.dp else 70.dp
    val timeSize = min(
        max(innerWidth * (if (landscape) 0.22f else 0.36f) * layout.digitalTimeScale, 36.dp),
        timeCap
    )
    val spacing = if (landscape) 8.dp else 20.dp
    val estimatedDigitalHeight = 46.dp + timeSize * 1.2f
    val analogBudget = innerHeight - estimatedDigitalHeight - spacing
    val cap = if (layout.relaxesSizeCaps) 600.dp else (if (landscape) 190.dp else 210.dp)
    val analogSide = max(64.dp, min(innerWidth * layout.analogScale, min(analogBudget, cap)))

    Column(
        verticalArrangement = Arrangement.spacedBy(spacing),
        modifier = Modifier
            .size(width = width, height = height)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding)
    ) {
        // A single ticking instant drives both clocks so the analog hands and digital
        // readout always show the exact same moment.
        if (layout.digitalOrder == LockScreenLayout.DigitalOrder.ABOVE_ANALOG) {
            LockDigitalClock(theme, now, innerWidth, timeSize, landscape, uses24Hour, density)
            AnalogClock(
                theme = theme,
                epochMillis = now,
                modifier = Modifier.size(analogSide)
            )
        } else {
            AnalogClock(
                theme = theme,
                epochMillis = now,
                modifier = Modifier.size(analogSide)
            )
            LockDigitalClock(theme, now, innerWidth, timeSize, landscape, uses24Hour, density)
        }
    }
}

@Composable
private fun LockDigitalClock(
    theme: ClockTheme,
    now: Long,
    width: androidx.compose.ui.unit.Dp,
    timeSize: androidx.compose.ui.unit.Dp,
    landscape: Boolean,
    uses24Hour: Boolean,
    density: Density
) {
    val dateText = ClockFormatter.dateString(now).uppercase()
    val timeText = ClockFormatter.timeString(now, uses24Hour)
    val secondsText = ClockFormatter.secondsString(now)
    val period = ClockFormatter.periodString(now)

    Column(
        verticalArrangement = Arrangement.spacedBy(if (landscape) 2.dp else 5.dp),
        modifier = Modifier.size(width = width, height = androidx.compose.ui.unit.Dp.Unspecified)
    ) {
        Text(
            text = dateText,
            color = theme.secondaryText,
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Black,
            fontSize = if (landscape) 11.sp else 10.sp,
            letterSpacing = if (landscape) 1.2.sp else 1.4.sp,
            maxLines = 1
        )
        Text(
            text = timeText,
            color = theme.primaryText,
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Bold,
            fontSize = with(density) { timeSize.toSp() },
            maxLines = 1,
            style = TextStyle(
                shadow = Shadow(
                    color = theme.accent.copy(alpha = 0.35f),
                    blurRadius = with(density) { 18.dp.toPx() },
                    offset = with(density) { Offset(0f, 8.dp.toPx()) }
                )
            )
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!uses24Hour) {
                Text(
                    text = period,
                    color = theme.primaryText,
                    fontFamily = LumaRoundedFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(percent = 50))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
            Text(
                text = secondsText,
                color = theme.accent,
                fontFamily = LumaRoundedFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (landscape) 19.sp else 20.sp
            )
            Text(
                text = "SEC",
                color = theme.secondaryText,
                fontFamily = LumaRoundedFamily,
                fontWeight = FontWeight.Black,
                fontSize = 9.sp,
                letterSpacing = 1.1.sp
            )
        }
    }
}

// MARK: - Weather panel

@Composable
private fun LockWeatherPanel(
    weather: WeatherViewModel.UiState,
    theme: ClockTheme,
    uses24Hour: Boolean,
    usesFahrenheit: Boolean,
    layout: LockScreenLayout,
    landscape: Boolean,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    onChooseCity: () -> Unit,
    onRetry: () -> Unit
) {
    val density = LocalDensity.current
    val horizontalPadding = if (landscape) 20.dp else 11.dp
    val verticalPadding = if (landscape) 12.dp else 16.dp
    val innerWidth = max(80.dp, width - horizontalPadding * 2)
    val isWide = innerWidth >= 260.dp && layout.weatherShowsFourColumns
    val spacing = (if (isWide) 10.dp else 14.dp) * layout.weatherSpacingScale
    val fontScale = layout.weatherFontScale

    Column(
        verticalArrangement = Arrangement.spacedBy(spacing),
        horizontalAlignment = Alignment.Start,
        modifier = Modifier
            .size(width = width, height = height)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding)
    ) {
        // Place button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onChooseCity)
        ) {
            Icon(
                painter = painterResource(
                    if (weather.isUsingCurrentLocation) R.drawable.ic_location else R.drawable.ic_mappin
                ),
                contentDescription = null,
                tint = theme.accent,
                modifier = Modifier.size(11.dp)
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = weather.placeName,
                    color = theme.primaryText,
                    fontFamily = LumaRoundedFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isWide) 16.sp else 14.sp,
                    maxLines = 1
                )
                if (weather.placeSubtitle.isNotEmpty()) {
                    Text(
                        text = weather.placeSubtitle,
                        color = theme.secondaryText,
                        fontFamily = LumaRoundedFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        maxLines = 1,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_down),
                contentDescription = "Change location. Current place: ${weather.placeName}",
                tint = theme.secondaryText,
                modifier = Modifier.size(8.dp)
            )
        }

        val snapshot = weather.snapshot
        when {
            snapshot != null -> {
                LockConditions(snapshot, theme, usesFahrenheit, layout, isWide, innerWidth, density)
                LockFeelsAndRange(snapshot, theme, usesFahrenheit, isWide, fontScale, density)
                LockMetricsGrid(snapshot, theme, uses24Hour, usesFahrenheit, isWide, fontScale, density)
                weather.errorMessage?.let { message ->
                    Text(
                        text = message,
                        color = theme.accentSecondary,
                        fontFamily = LumaRoundedFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = with(density) { (10.5.dp * fontScale).toSp() },
                        maxLines = 2
                    )
                }
            }
            weather.isLoading -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    CircularProgressIndicator(
                        color = theme.accent,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = "Reading the sky…",
                        color = theme.secondaryText,
                        fontFamily = LumaRoundedFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
            else -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = 20.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_warning),
                        contentDescription = null,
                        tint = theme.accent,
                        modifier = Modifier.size(24.dp)
                )
                    Text(
                        text = weather.errorMessage ?: "Weather isn't available yet.",
                        color = theme.secondaryText,
                        fontFamily = LumaRoundedFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Try Again",
                            color = Color(0xFF06131F),
                            fontFamily = LumaRoundedFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            modifier = Modifier
                                .background(theme.accent, RoundedCornerShape(percent = 50))
                                .clickable(onClick = onRetry)
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                        Text(
                            text = "Choose City",
                            color = theme.primaryText,
                            fontFamily = LumaRoundedFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(percent = 50))
                                .border(1.dp, theme.cardStroke, RoundedCornerShape(percent = 50))
                                .clickable(onClick = onChooseCity)
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LockConditions(
    snapshot: WeatherSnapshot,
    theme: ClockTheme,
    usesFahrenheit: Boolean,
    layout: LockScreenLayout,
    isWide: Boolean,
    innerWidth: androidx.compose.ui.unit.Dp,
    density: Density
) {
    val fontScale = layout.weatherFontScale
    val condition = WeatherCodeMapper.conditionFor(snapshot.weatherCode, snapshot.isDay)

    // Developer mode raises the temperature caps so the weather slider keeps working
    // past the tier limits.
    val wideTemperatureCap = if (layout.relaxesSizeCaps) 220.dp else 92.dp
    val narrowTemperatureCap = if (layout.relaxesSizeCaps) 180.dp else 72.dp
    val temperatureSize = if (isWide) {
        min(max(innerWidth * 0.19f * fontScale, 56.dp), wideTemperatureCap)
    } else {
        min(max(innerWidth * 0.34f * fontScale, 44.dp), narrowTemperatureCap)
    }
    val iconBox = (if (isWide) min(max(innerWidth * 0.21f, 52.dp), 76.dp) else 56.dp) * fontScale
    val conditionSize = (if (isWide) 19.dp else 15.dp) * fontScale

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = WeatherUnits.temperature(snapshot.temperatureC, usesFahrenheit),
                color = theme.primaryText,
                fontFamily = LumaRoundedFamily,
                fontWeight = FontWeight.Bold,
                fontSize = with(density) { temperatureSize.toSp() },
                maxLines = 1
            )
            Text(
                text = condition.description,
                color = theme.primaryText.copy(alpha = 0.94f),
                fontFamily = LumaRoundedFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = with(density) { conditionSize.toSp() },
                maxLines = 2
            )
        }

        Box(contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(iconBox)
                    .background(
                        shape = RoundedCornerShape(percent = 50),
                        brush = Brush.radialGradient(
                            colors = listOf(theme.accent.copy(alpha = 0.30f), Color.Transparent),
                            center = Offset.Unspecified,
                            radius = with(density) { (iconBox * 0.62f).toPx() }
                        )
                    )
            )
            Icon(
                painter = painterResource(weatherIconRes(condition.icon)),
                contentDescription = null,
                tint = theme.accent,
                modifier = Modifier.size(iconBox * 0.55f)
            )
        }
    }
}

@Composable
private fun LockFeelsAndRange(
    snapshot: WeatherSnapshot,
    theme: ClockTheme,
    usesFahrenheit: Boolean,
    isWide: Boolean,
    fontScale: Float,
    density: Density
) {
    val feels = "Feels like ${WeatherUnits.temperature(snapshot.apparentC, usesFahrenheit)}"
    val range = "H ${WeatherUnits.temperature(snapshot.highC, usesFahrenheit)}  ·  " +
        "L ${WeatherUnits.temperature(snapshot.lowC, usesFahrenheit)}"
    val fontSize = with(density) { ((if (isWide) 13.5.dp else 12.5.dp) * fontScale).toSp() }

    if (isWide) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                feels, color = theme.secondaryText, fontFamily = LumaRoundedFamily,
                fontWeight = FontWeight.SemiBold, fontSize = fontSize, maxLines = 1
            )
            Spacer(Modifier.weight(1f, true))
            Text(
                range, color = theme.secondaryText, fontFamily = LumaRoundedFamily,
                fontWeight = FontWeight.SemiBold, fontSize = fontSize, maxLines = 1
            )
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                feels, color = theme.secondaryText, fontFamily = LumaRoundedFamily,
                fontWeight = FontWeight.SemiBold, fontSize = fontSize, maxLines = 1
            )
            Text(
                range, color = theme.secondaryText, fontFamily = LumaRoundedFamily,
                fontWeight = FontWeight.SemiBold, fontSize = fontSize, maxLines = 1
            )
        }
    }
}

@Composable
private fun LockMetricsGrid(
    snapshot: WeatherSnapshot,
    theme: ClockTheme,
    uses24Hour: Boolean,
    usesFahrenheit: Boolean,
    isWide: Boolean,
    fontScale: Float,
    density: Density
) {
    val tiles = listOf(
        LockMetric(R.drawable.ic_drop, "${snapshot.humidity}%", "HUMIDITY", fontScale, theme, density),
        LockMetric(
            R.drawable.ic_wind,
            WeatherUnits.wind(snapshot.windKph, usesFahrenheit),
            "WIND", fontScale, theme, density
        ),
        LockMetric(
            R.drawable.ic_sunrise,
            ClockFormatter.clockTime(snapshot.sunriseMillis, snapshot.timeZone, uses24Hour),
            "SUNRISE", fontScale, theme, density
        ),
        LockMetric(
            R.drawable.ic_sunset,
            ClockFormatter.clockTime(snapshot.sunsetMillis, snapshot.timeZone, uses24Hour),
            "SUNSET", fontScale, theme, density
        )
    )

    if (isWide) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            tiles.forEach { tile ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { tile() }
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { tiles[0]() }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { tiles[1]() }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { tiles[2]() }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { tiles[3]() }
            }
        }
    }
}

@Composable
private fun LockMetric(
    iconRes: Int,
    value: String,
    label: String,
    fontScale: Float,
    theme: ClockTheme,
    density: Density
): @Composable () -> Unit = {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = theme.accent,
            modifier = Modifier.size(11.dp * fontScale)
        )
        Text(
            text = value,
            color = theme.primaryText,
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Bold,
            fontSize = with(density) { (14.dp * fontScale).toSp() },
            maxLines = 1
        )
        Text(
            text = label,
            color = theme.secondaryText,
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Black,
            fontSize = with(density) { (8.5.dp * fontScale).toSp() },
            letterSpacing = 0.8.sp,
            maxLines = 1
        )
    }
}