package com.justagoodpizza.lumaclock.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.justagoodpizza.lumaclock.R
import com.justagoodpizza.lumaclock.model.Place
import com.justagoodpizza.lumaclock.service.GeocodingService
import com.justagoodpizza.lumaclock.ui.LumaRoundedFamily
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

private val SearchAccent = Color(0xFF6EF7C5)
private val SearchBackground = Color(0xFF090D1B)

/**
 * Full-screen sheet for finding a city by name or switching back to GPS weather.
 * Ports the iOS CitySearchView.
 */
@Composable
fun CitySearchDialog(
    onUseCurrentLocation: () -> Unit,
    onSelect: (Place) -> Unit,
    onDismiss: () -> Unit
) {
    val service = remember { GeocodingService() }

    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Place>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var hasSearched by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Debounced search, mirroring the iOS .task(id: query) with a 350ms sleep.
    LaunchedEffect(query) {
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            results = emptyList()
            isSearching = false
            hasSearched = false
            errorMessage = null
            return@LaunchedEffect
        }

        isSearching = true
        hasSearched = false
        errorMessage = null
        results = emptyList()

        delay(350)

        try {
            val places = service.search(trimmed)
            results = places
            hasSearched = true
            isSearching = false
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            results = emptyList()
            hasSearched = true
            isSearching = false
            errorMessage = "Couldn't reach the place search. Check your connection and try again."
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(SearchBackground)
                .statusBarsPadding()
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "Choose Location",
                    color = Color.White,
                    fontFamily = LumaRoundedFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Done",
                    color = SearchAccent,
                    fontFamily = LumaRoundedFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                )
            }

            // Search field
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(15.dp)
                )
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "City or town",
                            color = Color.White.copy(alpha = 0.4f),
                            fontFamily = LumaRoundedFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        cursorBrush = SolidColor(SearchAccent),
                        textStyle = TextStyle(
                            color = Color.White,
                            fontFamily = LumaRoundedFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp
                        )
                    )
                }
            }

            // Use current location row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .clickable {
                        onUseCurrentLocation()
                        onDismiss()
                    }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .background(SearchAccent.copy(alpha = 0.16f), CircleShape)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_location),
                        contentDescription = null,
                        tint = SearchAccent,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Use my current location",
                        color = Color.White,
                        fontFamily = LumaRoundedFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Uses GPS on this device",
                        color = Color.White.copy(alpha = 0.55f),
                        fontFamily = LumaRoundedFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    )
                }
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.size(12.dp)
                )
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.08f))
            )

            // Results / status
            when {
                isSearching -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        )
                    {
                        CircularProgressIndicator(color = SearchAccent, strokeWidth = 3.dp, modifier = Modifier.size(34.dp))
                        Text(
                            text = "Searching…",
                            color = Color.White.copy(alpha = 0.65f),
                            fontFamily = LumaRoundedFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                }
                errorMessage != null -> {
                    StatusView(
                        R.drawable.ic_warning,
                        "Search unavailable",
                        errorMessage!!,
                        modifier = Modifier.weight(1f)
                    )
                }
                results.isEmpty() -> {
                    if (hasSearched) {
                        StatusView(
                            R.drawable.ic_search,
                            "No matches",
                            "Try a different spelling or a nearby larger town.",
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        StatusView(
                            R.drawable.ic_globe,
                            "Find any city",
                            "Type at least two letters to search for a place.",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 14.dp)
                    ) {
                        items(results) { place ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(14.dp))
                                    .clickable {
                                        onSelect(place)
                                        onDismiss()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(Color.White.copy(alpha = 0.08f), CircleShape)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_mappin),
                                        contentDescription = null,
                                        tint = SearchAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = place.name,
                                        color = Color.White,
                                        fontFamily = LumaRoundedFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 16.sp,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (place.subtitle.isEmpty()) "View forecast" else place.subtitle,
                                        color = Color.White.copy(alpha = 0.55f),
                                        fontFamily = LumaRoundedFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                }
                                Icon(
                                    painter = painterResource(R.drawable.ic_arrow_up_right),
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.35f),
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusView(
    iconRes: Int,
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 36.dp)
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = SearchAccent.copy(alpha = 0.9f),
            modifier = Modifier.size(30.dp)
        )
        Text(
            text = title,
            color = Color.White,
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Text(
            text = message,
            color = Color.White.copy(alpha = 0.58f),
            fontFamily = LumaRoundedFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}