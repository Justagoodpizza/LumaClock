package com.justagoodpizza.lumaclock.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justagoodpizza.lumaclock.model.ClockTheme
import com.justagoodpizza.lumaclock.model.LockScreenLayout
import com.justagoodpizza.lumaclock.ui.LumaRoundedFamily
import com.justagoodpizza.lumaclock.ui.LumaSettings

/**
 * Settings sheet for the lock-screen layout: size and position of the digital clock,
 * the analog clock, and the weather panel. Saved automatically on every change.
 *
 * With Developer options on, the three size pickers are replaced by one slider per
 * element, each able to scale past the Small/Medium/Large limits. Ports the iOS
 * LockScreenSettingsSheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LockScreenSettingsSheet(
    theme: ClockTheme,
    settings: LumaSettings,
    onDismiss: () -> Unit
) {
    val developerOn = settings.developerMode.state.value

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E1622),
        contentColor = Color.White,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Lock Screen Layout",
                    color = Color.White,
                    fontFamily = LumaRoundedFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Done",
                    color = theme.accent,
                    fontFamily = LumaRoundedFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                )
            }

            SectionHeader("Clock placement", theme)
            SectionFooter("Moves the digital and analog clocks to the left or right side of the layout.", theme)
            SegmentedRow(
                options = listOf("Left" to "left", "Right" to "right"),
                selected = settings.lockScreenClockSide.state.value,
                onSelect = { settings.lockScreenClockSide.set(it) },
                theme = theme
            )
            SegmentedRow(
                options = listOf("Above analog" to "aboveAnalog", "Below analog" to "belowAnalog"),
                selected = settings.lockScreenDigitalOrder.state.value,
                onSelect = { settings.lockScreenDigitalOrder.set(it) },
                theme = theme,
                modifier = Modifier.padding(top = 8.dp)
            )

            if (developerOn) {
                SectionHeader("Developer sizes", theme)
                SectionFooter(
                    "One slider per element. Each scales past the Small, Medium, and Large limits.",
                    theme
                )
                DeveloperSlider(
                    title = "Digital clock",
                    value = settings.developerDigitalScale.state.value,
                    onValueChange = { settings.developerDigitalScale.set(it) },
                    theme = theme
                )
                DeveloperSlider(
                    title = "Analog clock",
                    value = settings.developerAnalogScale.state.value,
                    onValueChange = { settings.developerAnalogScale.set(it) },
                    theme = theme,
                    modifier = Modifier.padding(top = 12.dp)
                )
                DeveloperSlider(
                    title = "Weather panel",
                    value = settings.developerWeatherScale.state.value,
                    onValueChange = { settings.developerWeatherScale.set(it) },
                    theme = theme,
                    modifier = Modifier.padding(top = 12.dp)
                )
            } else {
                SectionHeader("Digital clock", theme)
                SegmentedRow(
                    options = listOf("Small" to "small", "Medium" to "medium", "Large" to "large"),
                    selected = settings.lockScreenDigitalSize.state.value,
                    onSelect = { settings.lockScreenDigitalSize.set(it) },
                    theme = theme
                )

                SectionHeader("Analog clock", theme)
                SegmentedRow(
                    options = listOf("Small" to "small", "Medium" to "medium", "Large" to "large"),
                    selected = settings.lockScreenAnalogSize.state.value,
                    onSelect = { settings.lockScreenAnalogSize.set(it) },
                    theme = theme
                )

                SectionHeader("Weather panel", theme)
                SectionFooter("Compact hides the four-column detail grid and tightens spacing.", theme)
                SegmentedRow(
                    options = listOf("Compact" to "small", "Comfortable" to "medium", "Large" to "large"),
                    selected = settings.lockScreenWeatherSize.state.value,
                    onSelect = { settings.lockScreenWeatherSize.set(it) },
                    theme = theme
                )
            }

            // Reset
            Text(
                text = "Reset to Defaults",
                color = theme.accentSecondary,
                fontFamily = LumaRoundedFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp)
                    .clickable { settings.resetLayout() }
            )

            // Developer options toggle, at the bottom like the iOS sheet.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Developer options",
                        color = Color.White,
                        fontFamily = LumaRoundedFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Replaces the Small, Medium, and Large size pickers with one slider per element, able to scale past those limits.",
                        color = Color.White.copy(alpha = 0.55f),
                        fontFamily = LumaRoundedFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = developerOn,
                    onCheckedChange = { settings.developerMode.set(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF06131F),
                        checkedTrackColor = theme.accent,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color.White.copy(alpha = 0.25f),
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, theme: ClockTheme) {
    Text(
        text = title.uppercase(),
        color = theme.secondaryText,
        fontFamily = LumaRoundedFamily,
        fontWeight = FontWeight.Black,
        fontSize = 11.sp,
        letterSpacing = 1.6.sp,
        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
    )
}

@Composable
private fun SectionFooter(text: String, theme: ClockTheme) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.5f),
        fontFamily = LumaRoundedFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

/** A dependency-free segmented control: one rounded pill per option. */
@Composable
private fun <T> SegmentedRow(
    options: List<Pair<String, T>>,
    selected: T,
    onSelect: (T) -> Unit,
    theme: ClockTheme,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEach { (label, value) ->
            val isSelected = value == selected
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .background(
                        color = if (isSelected) theme.accent else Color.Transparent,
                        shape = RoundedCornerShape(9.dp)
                    )
                    .clickable { onSelect(value) }
                    .padding(vertical = 9.dp)
            ) {
                Text(
                    text = label,
                    color = if (isSelected) Color(0xFF06131F) else Color.White.copy(alpha = 0.75f),
                    fontFamily = LumaRoundedFamily,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun DeveloperSlider(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    theme: ClockTheme,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                color = Color.White,
                fontFamily = LumaRoundedFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = String.format(java.util.Locale.US, "%.2f×", value),
                color = theme.secondaryText,
                fontFamily = LumaRoundedFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
        // Range must match LockScreenLayout.developerScaleRange.
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = LockScreenLayout.DEVELOPER_SCALE_RANGE,
            steps = 149,
            colors = androidx.compose.material3.SliderDefaults.colors(
                activeThumbColor = theme.accent,
                activeTrackColor = theme.accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.18f),
                inactiveThumbColor = Color.White.copy(alpha = 0.18f)
            )
        )
    }
}