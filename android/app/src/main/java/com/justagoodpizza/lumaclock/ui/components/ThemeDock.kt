package com.justagoodpizza.lumaclock.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justagoodpizza.lumaclock.R
import com.justagoodpizza.lumaclock.model.ClockTheme
import com.justagoodpizza.lumaclock.ui.LumaRoundedFamily

/**
 * Persistent bottom dock for switching between the six color themes.
 * Ports the iOS ThemeDock.
 */
@Composable
fun ThemeDock(
    selectedID: String,
    isDarkMode: Boolean,
    onThemeSelected: (String) -> Unit,
    onDarkModeToggled: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val activeTheme = ClockTheme.themeFor(selectedID, isDarkMode)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.28f))
            // Background extends under the navigation bar; content stays above it.
            .navigationBarsPadding()
    ) {
        // Hairline across the top of the dock, like the iOS overlay.
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(activeTheme.cardStroke)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (compact) 14.dp else 20.dp,
                    end = if (compact) 14.dp else 20.dp,
                    top = if (compact) 7.dp else 12.dp,
                    bottom = if (compact) 5.dp else 8.dp
                ),
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 10.dp)
        ) {
        if (!compact) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "CHOOSE A MOOD",
                    color = activeTheme.secondaryText,
                    fontFamily = LumaRoundedFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    letterSpacing = 1.7.sp
                )

                Box(Modifier.weight(1f))

                Text(
                    text = activeTheme.tagline,
                    color = activeTheme.accent,
                    fontFamily = LumaRoundedFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    modifier = Modifier.padding(end = 8.dp)
                )

                DarkModeToggle(
                    isDarkMode = isDarkMode,
                    theme = activeTheme,
                    onToggle = onDarkModeToggled
                )
            }
        }

        // All six moods stay visible at once and share the available width evenly.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = if (compact) 1.dp else 3.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            ClockTheme.all.forEach { item ->
                ThemeButton(
                    item = item,
                    isSelected = selectedID == item.id,
                    activeTheme = activeTheme,
                    compact = compact,
                    onClick = { onThemeSelected(item.id) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        }
    }
}

@Composable
private fun DarkModeToggle(
    isDarkMode: Boolean,
    theme: ClockTheme,
    onToggle: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .background(
                color = if (isDarkMode) theme.accent else theme.cardFill,
                shape = RoundedCornerShape(percent = 50)
            )
            .then(
                if (isDarkMode) Modifier else Modifier.border(
                    width = 1.dp,
                    color = theme.cardStroke,
                    shape = RoundedCornerShape(percent = 50)
                )
            )
            .clickable(onClick = onToggle)
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Icon(
            painter = painterResource(
                if (isDarkMode) R.drawable.ic_moon_filled else R.drawable.ic_moon
            ),
            contentDescription = "Dark Mode",
            tint = if (isDarkMode) Color(0xFF06101C) else theme.primaryText,
            modifier = Modifier.size(if (isDarkMode) 11.dp else 10.dp)
        )
        Text(
            text = "Dark",
            color = if (isDarkMode) Color(0xFF06101C) else theme.primaryText,
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Black,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun ThemeButton(
    item: ClockTheme,
    isSelected: Boolean,
    activeTheme: ClockTheme,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val swatchSize = if (compact) 27.dp else 36.dp
    val ringSize = if (compact) 34.dp else 44.dp
    val slot = if (compact) 36.dp else 46.dp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 6.dp),
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(slot)
        ) {
            Box(
                Modifier
                    .size(swatchSize)
                    .background(
                        brush = Brush.linearGradient(
                            colors = item.swatch,
                            start = Offset.Zero,
                            end = Offset.Infinite
                        ),
                        shape = CircleShape
                    )
            )

            if (isSelected) {
                Box(
                    Modifier
                        .size(ringSize)
                        .border(
                            width = if (compact) 2.dp else 2.5.dp,
                            color = activeTheme.primaryText,
                            shape = CircleShape
                        )
                )
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(if (compact) 10.dp else 12.dp)
                )
            }
        }

        Text(
            text = item.name,
            color = if (isSelected) activeTheme.primaryText else activeTheme.secondaryText,
            fontFamily = LumaRoundedFamily,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontSize = if (compact) 10.sp else 11.sp,
            maxLines = 1
        )
    }
}