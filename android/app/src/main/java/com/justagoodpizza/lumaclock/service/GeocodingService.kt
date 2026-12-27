package com.justagoodpizza.lumaclock.service

import com.justagoodpizza.lumaclock.model.GeocodingResponse
import com.justagoodpizza.lumaclock.model.Place
import com.justagoodpizza.lumaclock.model.WeatherServiceException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/** Searches for cities and towns using the Open-Meteo geocoding API. */
class GeocodingService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun search(query: String): List<Place> = withContext(Dispatchers.IO) {
        val url = "https://geocoding-api.open-meteo.com/v1/search".toHttpUrlOrNull()
            ?.newBuilder()
            ?.addQueryParameter("name", query)
            ?.addQueryParameter("count", "8")
            ?.addQueryParameter("language", "en")
            ?.addQueryParameter("format", "json")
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
                json.decodeFromString<GeocodingResponse>(body)
            } catch (error: SerializationException) {
                throw WeatherServiceException.DecodingFailed
            }
            decoded.results?.map { it.makePlace() } ?: emptyList()
        }
    }
}