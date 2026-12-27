package com.justagoodpizza.lumaclock.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justagoodpizza.lumaclock.R
import com.justagoodpizza.lumaclock.model.ClockTheme
import com.justagoodpizza.lumaclock.ui.LumaRoundedFamily
import com.justagoodpizza.lumaclock.ui.LumaSettings
import com.justagoodpizza.lumaclock.ui.Prefs
import com.justagoodpizza.lumaclock.ui.WeatherViewModel
import com.justagoodpizza.lumaclock.ui.components.AnimatedThemeBackground
import com.justagoodpizza.lumaclock.ui.components.CitySearchDialog
import com.justagoodpizza.lumaclock.ui.components.ClockSection
import com.justagoodpizza.lumaclock.ui.components.LaunchAnimation
import com.justagoodpizza.lumaclock.ui.components.LockScreen
import com.justagoodpizza.lumaclock.ui.components.LockScreenSettingsSheet
import com.justagoodpizza.lumaclock.ui.components.ThemeDock
import com.justagoodpizza.lumaclock.ui.components.WeatherCard

/**
 * Root screen: animated theme background, portrait or landscape dashboard, the
 * lock-screen overlay, the launch animation, and all sheets. Ports the iOS ContentView.
 */
@Composable
fun MainScreen(weather: WeatherViewModel) {
    val context = LocalContext.current
    val settings = remember { LumaSettings(Prefs(context)) }
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val state by weather.state.collectAsStateWithLifecycle()
    val theme = settings.theme

    var isLockScreen by rememberSaveable { mutableStateOf(false) }
    var showCitySearch by remember { mutableStateOf(false) }
    var showLockScreenSettings by remember { mutableStateOf(false) }
    var showLaunchAnimation by remember { mutableStateOf(true) }

    // Location permission flow: the store asks, the UI launches the system dialog.
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        weather.onPermissionResult(results.values.any { it })
    }
    LaunchedEffect(state.awaitingLocationPermission) {
        if (state.awaitingLocationPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(Unit) { weather.start() }
    LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_START) { weather.refreshIfStale() }

    Box(Modifier.fillMaxSize()) {
        AnimatedThemeBackground(theme = theme)

        if (isLockScreen) {
            LockScreen(
                weather = state,
                theme = theme,
                uses24Hour = settings.uses24Hour.state.value,
                usesFahrenheit = settings.usesFahrenheit.state.value,
                layout = settings.layout,
                onUnlock = { isLockScreen = false },
                onChooseCity = { showCitySearch = true },
                onRetry = { weather.reload() }
            )
        } else if (isLandscape) {
            LandscapeLayout(
                settings = settings,
                state = state,
                weather = weather,
                onLockScreen = { isLockScreen = true },
                onOpenSettings = { showLockScreenSettings = true },
                onOpenCitySearch = { showCitySearch = true },
                onRefreshWeather = { weather.reload() }
            )
        } else {
            PortraitLayout(
                settings = settings,
                state = state,
                weather = weather,
                onLockScreen = { isLockScreen = true },
                onOpenSettings = { showLockScreenSettings = true },
                onOpenCitySearch = { showCitySearch = true },
                onRefreshWeather = { weather.reload() }
            )
        }

        if (showLaunchAnimation) {
            LaunchAnimation(theme = theme, onFinished = { showLaunchAnimation = false })
        }
    }

    if (showLockScreenSettings) {
        LockScreenSettingsSheet(
            theme = theme,
            settings = settings,
            onDismiss = { showLockScreenSettings = false }
        )
    }

    if (showCitySearch) {
        CitySearchDialog(
            onUseCurrentLocation = { weather.useCurrentLocation() },
            onSelect = { place -> weather.select(place) },
            onDismiss = { showCitySearch = false }
        )
    }
}

// MARK: - Layouts

@Composable
private fun PortraitLayout(
    settings: LumaSettings,
    state: WeatherViewModel.UiState,
    weather: WeatherViewModel,
    onLockScreen: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCitySearch: () -> Unit,
    onRefreshWeather: () -> Unit
) {
    val theme = settings.theme

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
        ) {
            // Cap the content width so the layout stays readable on tablets.
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 780.dp)
                        .padding(start = 20.dp, end = 20.dp, top = 6.dp)
                ) {
                    TopBar(
                        theme = theme,
                        settings = settings,
                        onLockScreen = onLockScreen,
                        onOpenSettings = onOpenSettings,
                        onRefreshWeather = onRefreshWeather
                    )

                    ClockSection(
                        theme = theme,
                        uses24Hour = settings.uses24Hour.state.value,
                        modifier = Modifier.padding(top = 10.dp)
                    )

                    WeatherCard(
                        weather = state,
                        theme = theme,
                        usesFahrenheit = settings.usesFahrenheit.state.value,
                        uses24Hour = settings.uses24Hour.state.value,
                        onSearch = onOpenCitySearch,
                        onRetry = onRefreshWeather,
                        modifier = Modifier.padding(top = 18.dp)
                    )

                    Attribution(theme = theme, modifier = Modifier.padding(top = 10.dp))

                    Spacer(Modifier.height(22.dp))
                }
            }
        }

        ThemeDock(
            selectedID = settings.themeID.state.value,
            isDarkMode = settings.usesDarkMode.state.value,
            onThemeSelected = { settings.themeID.set(it) },
            onDarkModeToggled = { settings.usesDarkMode.set(!settings.usesDarkMode.state.value) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun LandscapeLayout(
    settings: LumaSettings,
    state: WeatherViewModel.UiState,
    weather: WeatherViewModel,
    onLockScreen: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCitySearch: () -> Unit,
    onRefreshWeather: () -> Unit
) {
    val theme = settings.theme

    Column(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .statusBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1180.dp)
                    .padding(start = 18.dp, end = 18.dp, top = 6.dp)
            ) {
                Column(Modifier.weight(1f)) {
                    TopBar(
                        theme = theme,
                        settings = settings,
                        onLockScreen = onLockScreen,
                        onOpenSettings = onOpenSettings,
                        onRefreshWeather = onRefreshWeather
                    )

                    ClockSection(
                        theme = theme,
                        uses24Hour = settings.uses24Hour.state.value,
                        compact = true,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Attribution(theme = theme, modifier = Modifier.padding(top = 6.dp))

                    Spacer(Modifier.weight(1f))
                }

                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    WeatherCard(
                        weather = state,
                        theme = theme,
                        usesFahrenheit = settings.usesFahrenheit.state.value,
                        uses24Hour = settings.uses24Hour.state.value,
                        onSearch = onOpenCitySearch,
                        onRetry = onRefreshWeather,
                        compact = true,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }
        }

        ThemeDock(
            selectedID = settings.themeID.state.value,
            isDarkMode = settings.usesDarkMode.state.value,
            onThemeSelected = { settings.themeID.set(it) },
            onDarkModeToggled = { settings.usesDarkMode.set(!settings.usesDarkMode.state.value) },
            compact = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// MARK: - Header

@Composable
private fun TopBar(
    theme: ClockTheme,
    settings: LumaSettings,
    onLockScreen: () -> Unit,
    onOpenSettings: () -> Unit,
    onRefreshWeather: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_sun_horizon),
                contentDescription = null,
                tint = theme.accent,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "LUMA CLOCK",
                color = theme.primaryText.copy(alpha = 0.92f),
                fontFamily = LumaRoundedFamily,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                letterSpacing = 2.2.sp,
                maxLines = 1
            )
        }

        Spacer(Modifier.weight(1f, true))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .background(theme.cardFill, RoundedCornerShape(percent = 50))
                .clickable(onClick = onLockScreen)
                .padding(horizontal = 11.dp)
                .height(40.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_lock),
                contentDescription = null,
                tint = theme.accent,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = "Lock Screen",
                color = theme.primaryText,
                fontFamily = LumaRoundedFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                maxLines = 1
            )
        }

        Box {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .background(theme.cardFill, CircleShape)
                    .clickable { menuOpen = true }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_slider),
                    contentDescription = "Display settings",
                    tint = theme.primaryText,
                    modifier = Modifier.size(15.dp)
                )
            }

            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                MenuToggleItem(
                    label = "24-Hour Time",
                    checked = settings.uses24Hour.state.value,
                    onCheckedChange = { settings.uses24Hour.set(it) }
                )
                MenuToggleItem(
                    label = "Use Fahrenheit",
                    checked = settings.usesFahrenheit.state.value,
                    onCheckedChange = { settings.usesFahrenheit.set(it) }
                )
                MenuToggleItem(
                    label = "Dark Mode",
                    checked = settings.usesDarkMode.state.value,
                    onCheckedChange = { settings.usesDarkMode.set(it) }
                )

                Divider()

                DropdownMenuItem(
                    onClick = {
                        menuOpen = false
                        onOpenSettings()
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_lock_open),
                            contentDescription = null,
                            tint = Color.White
                        )
                    },
                    text = { Text("Lock Screen Layout…") }
                )
                DropdownMenuItem(
                    onClick = {
                        menuOpen = false
                        onRefreshWeather()
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_refresh),
                            contentDescription = null,
                            tint = Color.White
                        )
                    },
                    text = { Text("Refresh Weather") }
                )
            }
        }
    }
}

@Composable
private fun MenuToggleItem(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    DropdownMenuItem(
        onClick = { onCheckedChange(!checked) },
        leadingIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = if (checked) Color.White else Color.Transparent
            )
        },
        text = { Text(label) }
    )
}

@Composable
private fun Attribution(theme: ClockTheme, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_weather_cloud_sun),
            contentDescription = null,
            tint = theme.secondaryText.copy(alpha = 0.82f),
            modifier = Modifier.size(11.dp)
        )
        Text(
            text = "Weather data by",
            color = theme.secondaryText.copy(alpha = 0.82f),
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp
        )
        Text(
            text = "Open-Meteo.com",
            color = theme.accent,
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            modifier = Modifier.clickable {
                runCatching {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse("https://open-meteo.com/"))
                    )
                }
            }
        )
    }
}