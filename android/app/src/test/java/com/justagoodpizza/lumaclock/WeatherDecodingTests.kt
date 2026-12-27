package com.justagoodpizza.lumaclock

import com.justagoodpizza.lumaclock.model.OpenMeteoResponse
import com.justagoodpizza.lumaclock.model.WeatherServiceException
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.time.ZoneId

class WeatherDecodingTests {
    private val json = Json { ignoreUnknownKeys = true }

    private val sampleJSON = """
    {
      "latitude": 40.71,
      "longitude": -74.0,
      "timezone": "America/New_York",
      "current": {
        "time": 1798211700,
        "interval": 900,
        "temperature_2m": 4.2,
        "relative_humidity_2m": 71,
        "apparent_temperature": 1.1,
        "is_day": 1,
        "precipitation": 0.0,
        "weather_code": 2,
        "wind_speed_10m": 14.5
      },
      "hourly": {
        "time": [1798207200, 1798210800, 1798214400, 1798218000, 1798221600],
        "temperature_2m": [3.0, 4.2, 5.4, 6.0, 5.1],
        "weather_code": [1, 2, 3, 61, 61],
        "precipitation_probability": [5, 10, null, 55, 70],
        "is_day": [1, 1, 1, 0, 0]
      },
      "daily": {
        "time": [1798176000, 1798262400],
        "weather_code": [2, 61],
        "temperature_2m_max": [7.0, 8.5],
        "temperature_2m_min": [-1.0, 2.0],
        "sunrise": [1798199880, 1798286340],
        "sunset": [1798235760, 1798286220]
      }
    }
    """.trimIndent()

    @Test
    fun testSnapshotMapping() {
        val response = json.decodeFromString<OpenMeteoResponse>(sampleJSON)
        val now = 1798212000_000L
        val snapshot = response.makeSnapshot(now)

        assertEquals(4.2, snapshot.temperatureC, 0.001)
        assertEquals(1.1, snapshot.apparentC, 0.001)
        assertEquals(71, snapshot.humidity)
        assertEquals(14.5, snapshot.windKph, 0.001)
        assertEquals(7.0, snapshot.highC, 0.001)
        assertEquals(-1.0, snapshot.lowC, 0.001)
        assertTrue(snapshot.isDay)
        assertEquals(2, snapshot.weatherCode)
        assertEquals(ZoneId.of("America/New_York"), snapshot.timeZone)
        assertEquals(now, snapshot.fetchedAtMillis)
        assertEquals(1798199880_000L, snapshot.sunriseMillis)
        assertEquals(1798235760_000L, snapshot.sunsetMillis)
    }

    @Test
    fun testHourlySliceStartsAtCurrentHourAndHandlesNullPrecipitation() {
        val response = json.decodeFromString<OpenMeteoResponse>(sampleJSON)
        val snapshot = response.makeSnapshot(1798212000_000L)

        // The current hour is 1798210800, so the earlier 1798207200 entry is dropped.
        assertEquals(4, snapshot.hourly.size)
        assertEquals(1798210800_000L, snapshot.hourly[0].timeMillis)
        assertEquals(4.2, snapshot.hourly[0].temperatureC, 0.001)
        assertEquals(listOf(10, 0, 55, 70), snapshot.hourly.map { it.precipitationChance })
        assertEquals(listOf(true, true, false, false), snapshot.hourly.map { it.isDay })
        assertEquals(61, snapshot.hourly[2].weatherCode)
    }

    @Test
    fun testEmptyForecastThrows() {
        val emptyJSON = """
        {
          "timezone": "UTC",
          "current": {
            "time": 1798211700, "temperature_2m": 4.2, "relative_humidity_2m": 71,
            "apparent_temperature": 1.1, "is_day": 1, "precipitation": 0.0,
            "weather_code": 2, "wind_speed_10m": 14.5
          },
          "hourly": { "time": [], "temperature_2m": [], "weather_code": [], "precipitation_probability": [], "is_day": [] },
          "daily": { "time": [], "weather_code": [], "temperature_2m_max": [], "temperature_2m_min": [], "sunrise": [], "sunset": [] }
        }
        """.trimIndent()

        val response = json.decodeFromString<OpenMeteoResponse>(emptyJSON)
        assertNotNull(response)
        try {
            response.makeSnapshot()
            fail("Expected an empty-forecast failure")
        } catch (expected: WeatherServiceException.EmptyForecast) {
            // Expected.
        }
    }
}