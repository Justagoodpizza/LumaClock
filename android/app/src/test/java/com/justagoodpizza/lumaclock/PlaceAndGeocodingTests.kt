package com.justagoodpizza.lumaclock

import com.justagoodpizza.lumaclock.model.GeocodingResponse
import com.justagoodpizza.lumaclock.model.Place
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaceAndGeocodingTests {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun testPlaceJsonRoundTrip() {
        // Mirrors the iOS storage round trip; the SharedPreferences layer itself is
        // a thin wrapper over this encoding.
        val place = Place(
            id = 2643743,
            name = "London",
            admin1 = "England",
            country = "United Kingdom",
            countryCode = "GB",
            latitude = 51.50853,
            longitude = -0.12574
        )

        val encoded = json.encodeToString(Place.serializer(), place)
        val decoded = json.decodeFromString<Place>(encoded)

        assertEquals(place, decoded)
        assertEquals("England, United Kingdom", place.subtitle)
    }

    @Test
    fun testSubtitleSkipsDuplicateRegionName() {
        val place = Place(
            id = 5128581,
            name = "New York",
            admin1 = "New York",
            country = "United States",
            countryCode = "US",
            latitude = 40.71427,
            longitude = -74.00597
        )

        assertEquals("United States", place.subtitle)
    }

    @Test
    fun testGeocodingResponseDecoding() {
        val responseJSON = """
        {
          "results": [
            {
              "id": 2643743,
              "name": "London",
              "latitude": 51.50853,
              "longitude": -0.12574,
              "country": "United Kingdom",
              "admin1": "England",
              "country_code": "GB"
            }
          ],
          "generationtime_ms": 0.4
        }
        """.trimIndent()

        val decoded = json.decodeFromString<GeocodingResponse>(responseJSON)
        val places = decoded.results?.map { it.makePlace() } ?: emptyList()

        assertEquals(1, places.size)
        assertEquals(2643743, places.first().id)
        assertEquals("London", places.first().name)
        assertEquals("England, United Kingdom", places.first().subtitle)
        assertEquals(51.50853, places.first().latitude, 0.00001)
    }

    @Test
    fun testGeocodingResponseHandlesMissingResults() {
        val decoded = json.decodeFromString<GeocodingResponse>("{}")
        assertNull(decoded.results)
    }
}