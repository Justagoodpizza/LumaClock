package com.justagoodpizza.lumaclock.model

import android.content.Context
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** A city or town returned by the Open-Meteo geocoding API. */
@Serializable
data class Place(
    val id: Int,
    val name: String,
    val admin1: String? = null,
    val country: String? = null,
    @SerialName("country_code") val countryCode: String? = null,
    val latitude: Double,
    val longitude: Double
) {
    val subtitle: String
        get() {
            val parts = mutableListOf<String>()
            val region = admin1
            if (!region.isNullOrEmpty() && !region.equals(name, ignoreCase = true)) {
                parts.add(region)
            }
            val nation = country
            if (!nation.isNullOrEmpty()) {
                parts.add(nation)
            }
            return parts.joinToString(", ")
        }
}

object PlaceStorage {
    const val KEY = "luma.savedPlace.v1"
    private const val PREFS_NAME = "luma_clock_prefs"
    private val json = Json { ignoreUnknownKeys = true }

    fun load(context: Context): Place? {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY, null)
            ?: return null
        return runCatching { json.decodeFromString<Place>(raw) }.getOrNull()
    }

    fun save(context: Context, place: Place) {
        val encoded = runCatching { json.encodeToString(Place.serializer(), place) }.getOrNull()
            ?: return
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, encoded)
            .apply()
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY)
            .apply()
    }
}

@Serializable
data class GeocodingResponse(val results: List<GeocodingResult>? = null)

@Serializable
data class GeocodingResult(
    val id: Int,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null,
    val admin1: String? = null,
    @SerialName("country_code") val countryCode: String? = null
) {
    fun makePlace(): Place = Place(
        id = id,
        name = name,
        admin1 = admin1,
        country = country,
        countryCode = countryCode,
        latitude = latitude,
        longitude = longitude
    )
}