package com.justagoodpizza.lumaclock.service

import com.justagoodpizza.lumaclock.model.OpenMeteoResponse
import com.justagoodpizza.lumaclock.model.WeatherServiceException
import com.justagoodpizza.lumaclock.model.WeatherSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Fetches current conditions and the next 24 hours from Open-Meteo. No API key required.
 */
class WeatherService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchWeather(latitude: Double, longitude: Double): WeatherSnapshot =
        withContext(Dispatchers.IO) {
            val url = "https://api.open-meteo.com/v1/forecast".toHttpUrlOrNull()
                ?.newBuilder()
                ?.addQueryParameter("latitude", String.format(Locale.US, "%.4f", latitude))
                ?.addQueryParameter("longitude", String.format(Locale.US, "%.4f", longitude))
                ?.addQueryParameter(
                    "current",
                    "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,wind_speed_10m"
                )
                ?.addQueryParameter("hourly", "temperature_2m,weather_code,precipitation_probability,is_day")
                ?.addQueryParameter("daily", "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset")
                ?.addQueryParameter("timezone", "auto")
                ?.addQueryParameter("forecast_days", "2")
                ?.addQueryParameter("timeformat", "unixtime")
                ?.addQueryParameter("temperature_unit", "celsius")
                ?.addQueryParameter("wind_speed_unit", "kmh")
                ?.build()
                ?: throw WeatherServiceException.InvalidURL

            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw WeatherServiceException.BadResponse
                val body = response.body?.string() ?: throw WeatherServiceException.DecodingFailed

                val decoded = try {
                    json.decodeFromString<OpenMeteoResponse>(body)
                } catch (error: SerializationException) {
                    throw WeatherServiceException.DecodingFailed
                }
                decoded.makeSnapshot()
            }
        }
}