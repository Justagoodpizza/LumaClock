package com.justagoodpizza.lumaclock.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shadow
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justagoodpizza.lumaclock.R
import com.justagoodpizza.lumaclock.model.ClockFormatter
import com.justagoodpizza.lumaclock.model.ClockTheme
import com.justagoodpizza.lumaclock.model.HourlyForecast
import com.justagoodpizza.lumaclock.model.WeatherCodeMapper
import com.justagoodpizza.lumaclock.model.WeatherSnapshot
import com.justagoodpizza.lumaclock.model.WeatherUnits
import com.justagoodpizza.lumaclock.ui.LumaRoundedFamily
import com.justagoodpizza.lumaclock.ui.WeatherViewModel
import com.justagoodpizza.lumaclock.ui.weatherIconRes

/**
 * Glass card showing the active place, current conditions, daily details, and next 24 hours.
 * Ports the iOS WeatherCardView.
 */
@Composable
fun WeatherCard(
    weather: WeatherViewModel.UiState,
    theme: ClockTheme,
    usesFahrenheit: Boolean,
    uses24Hour: Boolean,
    onSearch: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadowCard(theme)
            .padding(if (compact) 16.dp else 20.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 18.dp)
    ) {
        WeatherCardHeader(weather, theme, compact, onSearch)

        val snapshot = weather.snapshot
        when {
            snapshot != null -> {
                ForecastContent(snapshot, theme, usesFahrenheit, uses24Hour, compact)
                weather.errorMessage?.let { message -> InlineError(message, theme, onRetry) }
            }
            weather.isLoading -> LoadingView(theme, compact)
            else -> EmptyView(weather, theme, onRetry, onSearch, compact)
        }
    }
}

private fun Modifier.shadowCard(theme: ClockTheme): Modifier = this
    .shadow(
        elevation = 18.dp,
        shape = RoundedCornerShape(30.dp),
        ambientColor = Color.Black.copy(alpha = 0.22f),
        spotColor = Color.Black.copy(alpha = 0.22f)
    )
    .background(theme.cardFill, RoundedCornerShape(30.dp))
    .border(1.dp, theme.cardStroke, RoundedCornerShape(30.dp))

@Composable
private fun WeatherCardHeader(
    weather: WeatherViewModel.UiState,
    theme: ClockTheme,
    compact: Boolean,
    onSearch: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.clickable(onClick = onSearch)
        ) {
            Icon(
                painter = painterResource(
                    if (weather.isUsingCurrentLocation) R.drawable.ic_location
                    else R.drawable.ic_mappin
                ),
                contentDescription = null,
                tint = theme.accent,
                modifier = Modifier.size(13.dp)
            )

            Column {
                Text(
                    text = weather.placeName,
                    color = theme.primaryText,
                    fontFamily = LumaRoundedFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 15.sp else 16.sp,
                    maxLines = 1
                )
                if (weather.placeSubtitle.isNotEmpty()) {
                    Text(
                        text = weather.placeSubtitle,
                        color = theme.secondaryText,
                        fontFamily = LumaRoundedFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = if (compact) 11.sp else 12.sp,
                        maxLines = 1
                    )
                }
            }

            Icon(
                painter = painterResource(R.drawable.ic_chevron_down),
                contentDescription = "Change location. Current place: ${weather.placeName}",
                tint = theme.secondaryText,
                modifier = Modifier.size(11.dp)
            )
        }

        Spacer(Modifier.weight(1f))

        if (weather.isLoading && weather.snapshot != null) {
            CircularProgressIndicator(
                color = theme.accent,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp)
            )
        } else if (weather.snapshot != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    Modifier
                        .size(6.dp)
                        .background(theme.accent, CircleShape)
                )
                Text(
                    text = "LIVE",
                    color = theme.secondaryText,
                    fontFamily = LumaRoundedFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 10.sp,
                    letterSpacing = 1.3.sp
                )
            }
        }
    }
}

@Composable
private fun ForecastContent(
    snapshot: WeatherSnapshot,
    theme: ClockTheme,
    usesFahrenheit: Boolean,
    uses24Hour: Boolean,
    compact: Boolean
) {
    val condition = WeatherCodeMapper.conditionFor(snapshot.weatherCode, snapshot.isDay)

    Column(verticalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 18.dp)) {
        // Conditions row
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = WeatherUnits.temperature(snapshot.temperatureC, usesFahrenheit),
                    color = theme.primaryText,
                    fontFamily = LumaRoundedFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 44.sp else 62.sp
                )
                Text(
                    text = condition.description,
                    color = theme.primaryText.copy(alpha = 0.94f),
                    fontFamily = LumaRoundedFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 15.sp else 17.sp
                )
                Text(
                    text = "Feels like ${WeatherUnits.temperature(snapshot.apparentC, usesFahrenheit)}   " +
                        "H ${WeatherUnits.temperature(snapshot.highC, usesFahrenheit)}  ·  " +
                        "L ${WeatherUnits.temperature(snapshot.lowC, usesFahrenheit)}",
                    color = theme.secondaryText,
                    fontFamily = LumaRoundedFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = if (compact) 12.sp else 13.sp
                )
            }

            Spacer(Modifier.width(if (compact) 8.dp else 12.dp))

            // Icon with radial glow, like the iOS ZStack.
            val glowSize = if (compact) 72.dp else 116.dp
            val iconSize = if (compact) 38.dp else 58.dp
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(if (compact) 64.dp else 104.dp)
            ) {
                Box(
                    Modifier
                        .size(glowSize)
                        .background(
                            shape = CircleShape,
                            brush = Brush.radialGradient(
                                colors = listOf(theme.accent.copy(alpha = 0.34f), Color.Transparent),
                                center = Offset.Unspecified,
                                radius = with(androidx.compose.ui.platform.LocalDensity.current) {
                                    (if (compact) 40 else 60).dp.toPx()
                                }
                            )
                        )
                )
                Icon(
                    painter = painterResource(weatherIconRes(condition.icon)),
                    contentDescription = null,
                    tint = theme.accent,
                    modifier = Modifier.size(iconSize)
                )
            }
        }

        // 2x2 metric grid
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile(
                    iconRes = R.drawable.ic_drop,
                    title = "Humidity",
                    value = "${snapshot.humidity}%",
                    theme = theme,
                    compact = compact,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    iconRes = R.drawable.ic_wind,
                    title = "Wind",
                    value = WeatherUnits.wind(snapshot.windKph, usesFahrenheit),
                    theme = theme,
                    compact = compact,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile(
                    iconRes = R.drawable.ic_sunrise,
                    title = "Sunrise",
                    value = ClockFormatter.clockTime(snapshot.sunriseMillis, snapshot.timeZone, uses24Hour),
                    theme = theme,
                    compact = compact,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    iconRes = R.drawable.ic_sunset,
                    title = "Sunset",
                    value = ClockFormatter.clockTime(snapshot.sunsetMillis, snapshot.timeZone, uses24Hour),
                    theme = theme,
                    compact = compact,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Next 24 hours
        if (snapshot.hourly.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "NEXT 24 HOURS",
                        color = theme.secondaryText,
                        fontFamily = LumaRoundedFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        letterSpacing = 1.6.sp
                    )
                    Spacer(Modifier.weight(1f))
                    Icon(
                        painter = painterResource(R.drawable.ic_clock),
                        contentDescription = null,
                        tint = theme.secondaryText,
                        modifier = Modifier.size(12.dp)
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val nowID = snapshot.hourly.first().id
                    items(snapshot.hourly.take(24)) { hour ->
                        HourlyCell(
                            hour = hour,
                            isNow = hour.id == nowID,
                            theme = theme,
                            timeZone = snapshot.timeZone,
                            usesFahrenheit = usesFahrenheit,
                            uses24Hour = uses24Hour
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    iconRes: Int,
    title: String,
    value: String,
    theme: ClockTheme,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 7.dp else 9.dp),
        modifier = modifier
            .background(
                color = Color.White.copy(alpha = 0.07f),
                shape = RoundedCornerShape(if (compact) 14.dp else 16.dp)
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.09f),
                shape = RoundedCornerShape(if (compact) 14.dp else 16.dp)
            )
            .padding(horizontal = if (compact) 8.dp else 10.dp, vertical = if (compact) 8.dp else 10.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(if (compact) 24.dp else 28.dp)
                .background(theme.accent.copy(alpha = 0.15f), CircleShape)
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = theme.accent,
                modifier = Modifier.size(if (compact) 11.dp else 13.dp)
            )
        }

        Column {
            Text(
                text = title,
                color = theme.secondaryText,
                fontFamily = LumaRoundedFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = if (compact) 10.sp else 11.sp,
                maxLines = 1
            )
            Text(
                text = value,
                color = theme.primaryText,
                fontFamily = LumaRoundedFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 14.sp else 15.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HourlyCell(
    hour: HourlyForecast,
    isNow: Boolean,
    theme: ClockTheme,
    timeZone: java.time.ZoneId,
    usesFahrenheit: Boolean,
    uses24Hour: Boolean
) {
    val condition = WeatherCodeMapper.conditionFor(hour.weatherCode, hour.isDay)
    val hourText = if (isNow) "Now" else ClockFormatter.hourLabel(hour.timeMillis, timeZone, uses24Hour)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
        modifier = Modifier
            .width(58.dp)
            .background(
                color = if (isNow) theme.accent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f),
                shape = RoundedCornerShape(18.dp)
            )
            .border(
                width = 1.dp,
                color = if (isNow) theme.accent.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.07f),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(vertical = 10.dp)
    ) {
        Text(
            text = hourText,
            color = if (isNow) theme.accent else theme.secondaryText,
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            maxLines = 1
        )

        Icon(
            painter = painterResource(weatherIconRes(condition.icon)),
            contentDescription = null,
            tint = if (isNow) theme.accent else theme.primaryText,
            modifier = Modifier.size(21.dp)
        )

        Text(
            text = WeatherUnits.temperature(hour.temperatureC, usesFahrenheit),
            color = theme.primaryText,
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.height(11.dp)
        ) {
            if (hour.precipitationChance >= 20) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_drop),
                        contentDescription = null,
                        tint = theme.accentSecondary,
                        modifier = Modifier.size(7.dp)
                    )
                    Text(
                        text = "${hour.precipitationChance}%",
                        color = theme.accentSecondary,
                        fontFamily = LumaRoundedFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingView(theme: ClockTheme, compact: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 150.dp else 220.dp)
    ) {
        CircularProgressIndicator(color = theme.accent, strokeWidth = 3.dp, modifier = Modifier.size(34.dp))
        Text(
            text = "Reading the sky…",
            color = theme.secondaryText,
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        )
    }
}

@Composable
private fun EmptyView(
    weather: WeatherViewModel.UiState,
    theme: ClockTheme,
    onRetry: () -> Unit,
    onSearch: () -> Unit,
    compact: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 150.dp else 210.dp)
            .padding(horizontal = 6.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_warning),
            contentDescription = null,
            tint = theme.accent,
            modifier = Modifier.size(28.dp)
        )

        Text(
            text = weather.errorMessage ?: "Weather isn't available yet.",
            color = theme.secondaryText,
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionButton("Try Again", R.drawable.ic_refresh, filled = true, theme = theme, onClick = onRetry)
            ActionButton("Choose City", R.drawable.ic_search, filled = false, theme = theme, onClick = onSearch)
        }
    }
}

@Composable
private fun ActionButton(
    title: String,
    iconRes: Int,
    filled: Boolean,
    theme: ClockTheme,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .background(
                color = if (filled) theme.accent else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(percent = 50)
            )
            .then(
                if (filled) Modifier else Modifier.border(
                    width = 1.dp,
                    color = theme.cardStroke,
                    shape = RoundedCornerShape(percent = 50)
                )
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp)
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = if (filled) Color(0xFF06131F) else theme.primaryText,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = title,
            color = if (filled) Color(0xFF06131F) else theme.primaryText,
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun InlineError(message: String, theme: ClockTheme, onRetry: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_warning),
            contentDescription = null,
            tint = theme.accentSecondary,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = message,
            color = theme.secondaryText,
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "Retry",
            color = theme.accent,
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.clickable(onClick = onRetry)
        )
    }
}