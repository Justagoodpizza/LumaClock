package com.justagoodpizza.lumaclock.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.ZoneId
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min

data class Coordinate(val latitude: Double, val longitude: Double)

data class HourlyForecast(
    val timeMillis: Long,
    val temperatureC: Double,
    val weatherCode: Int,
    val precipitationChance: Int,
    val isDay: Boolean
) {
    val id: Long get() = timeMillis
}

data class WeatherSnapshot(
    val temperatureC: Double,
    val apparentC: Double,
    val humidity: Int,
    val windKph: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val highC: Double,
    val lowC: Double,
    val sunriseMillis: Long,
    val sunsetMillis: Long,
    val hourly: List<HourlyForecast>,
    val timeZone: ZoneId,
    val fetchedAtMillis: Long
)

/** Bundled vector icon keys for weather conditions; mapped to drawables in the UI layer. */
enum class WeatherIcon {
    SUN, MOON_STARS, MOON, CLOUD_SUN, CLOUD_MOON, CLOUD, FOG,
    DRIZZLE, SLEET, RAIN, HEAVY_RAIN, SNOW, THUNDER
}

data class WeatherCondition(val description: String, val icon: WeatherIcon)

/** WMO weather interpretation codes used by Open-Meteo. */
object WeatherCodeMapper {
    fun conditionFor(code: Int, isDay: Boolean): WeatherCondition = when (code) {
        0 -> WeatherCondition("Clear sky", if (isDay) WeatherIcon.SUN else WeatherIcon.MOON_STARS)
        1 -> WeatherCondition("Mainly clear", if (isDay) WeatherIcon.SUN else WeatherIcon.MOON)
        2 -> WeatherCondition("Partly cloudy", if (isDay) WeatherIcon.CLOUD_SUN else WeatherIcon.CLOUD_MOON)
        3 -> WeatherCondition("Overcast", WeatherIcon.CLOUD)
        45 -> WeatherCondition("Fog", WeatherIcon.FOG)
        48 -> WeatherCondition("Freezing fog", WeatherIcon.FOG)
        51 -> WeatherCondition("Light drizzle", WeatherIcon.DRIZZLE)
        53 -> WeatherCondition("Drizzle", WeatherIcon.DRIZZLE)
        55 -> WeatherCondition("Heavy drizzle", WeatherIcon.DRIZZLE)
        56, 57 -> WeatherCondition("Freezing drizzle", WeatherIcon.SLEET)
        61 -> WeatherCondition("Light rain", WeatherIcon.RAIN)
        63 -> WeatherCondition("Rain", WeatherIcon.RAIN)
        65 -> WeatherCondition("Heavy rain", WeatherIcon.HEAVY_RAIN)
        66, 67 -> WeatherCondition("Freezing rain", WeatherIcon.SLEET)
        71 -> WeatherCondition("Light snow", WeatherIcon.SNOW)
        73 -> WeatherCondition("Snow", WeatherIcon.SNOW)
        75 -> WeatherCondition("Heavy snow", WeatherIcon.SNOW)
        77 -> WeatherCondition("Snow grains", WeatherIcon.SNOW)
        80 -> WeatherCondition("Light showers", WeatherIcon.RAIN)
        81 -> WeatherCondition("Rain showers", WeatherIcon.HEAVY_RAIN)
        82 -> WeatherCondition("Violent showers", WeatherIcon.HEAVY_RAIN)
        85 -> WeatherCondition("Light snow showers", WeatherIcon.SNOW)
        86 -> WeatherCondition("Heavy snow showers", WeatherIcon.SNOW)
        95 -> WeatherCondition("Thunderstorm", WeatherIcon.THUNDER)
        96, 99 -> WeatherCondition("Thunderstorm with hail", WeatherIcon.THUNDER)
        else -> WeatherCondition("Unsettled weather", WeatherIcon.CLOUD)
    }
}

object WeatherUnits {
    private const val KMH_TO_MPH = 0.621371

    fun temperature(celsius: Double, usesFahrenheit: Boolean): String {
        val value = if (usesFahrenheit) celsius * 9.0 / 5.0 + 32.0 else celsius
        return "${roundHalfAwayFromZero(value)}°"
    }

    fun wind(kph: Double, usesFahrenheit: Boolean): String {
        val value = if (usesFahrenheit) kph * KMH_TO_MPH else kph
        val unit = if (usesFahrenheit) "mph" else "km/h"
        return "${roundHalfAwayFromZero(value)} $unit"
    }

    /** Same rounding as Swift's `rounded()`: halves away from zero. */
    private fun roundHalfAwayFromZero(value: Double): Int =
        (if (value >= 0) floor(value + 0.5) else ceil(value - 0.5)).toInt()
}

/** Failure modes shared by the weather and geocoding services, mirroring WeatherServiceError. */
sealed class WeatherServiceException(message: String) : Exception(message) {
    data object InvalidURL : WeatherServiceException("The weather request couldn't be created.")
    data object BadResponse : WeatherServiceException("The weather service returned an unexpected response.")
    data object EmptyForecast : WeatherServiceException("The forecast came back empty.")
    data object DecodingFailed : WeatherServiceException("The forecast couldn't be read.")
}

/**
 * Raw Open-Meteo forecast response. Internal so the decoding and mapping can be unit tested.
 */
@Serializable
data class OpenMeteoResponse(
    val timezone: String? = null,
    val current: Current,
    val hourly: Hourly,
    val daily: Daily
) {
    @Serializable
    data class Current(
        val time: Long,
        @SerialName("temperature_2m") val temperature2m: Double,
        @SerialName("relative_humidity_2m") val relativeHumidity2m: Double,
        @SerialName("apparent_temperature") val apparentTemperature: Double,
        @SerialName("is_day") val isDay: Int,
        val precipitation: Double = 0.0,
        @SerialName("weather_code") val weatherCode: Int,
        @SerialName("wind_speed_10m") val windSpeed10m: Double
    )

    @Serializable
    data class Hourly(
        val time: List<Long>,
        @SerialName("temperature_2m") val temperature2m: List<Double>,
        @SerialName("weather_code") val weatherCode: List<Int>,
        @SerialName("precipitation_probability") val precipitationProbability: List<Int?>,
        @SerialName("is_day") val isDay: List<Int>
    )

    @Serializable
    data class Daily(
        val time: List<Long>,
        @SerialName("weather_code") val weatherCode: List<Int>,
        @SerialName("temperature_2m_max") val temperature2mMax: List<Double>,
        @SerialName("temperature_2m_min") val temperature2mMin: List<Double>,
        val sunrise: List<Long>,
        val sunset: List<Long>
    )

    fun makeSnapshot(nowMillis: Long = System.currentTimeMillis()): WeatherSnapshot {
        val high = daily.temperature2mMax.firstOrNull() ?: throw WeatherServiceException.EmptyForecast
        val low = daily.temperature2mMin.firstOrNull() ?: throw WeatherServiceException.EmptyForecast
        val sunriseEpoch = daily.sunrise.firstOrNull() ?: throw WeatherServiceException.EmptyForecast
        val sunsetEpoch = daily.sunset.firstOrNull() ?: throw WeatherServiceException.EmptyForecast

        val count = minOf(
            hourly.time.size,
            hourly.temperature2m.size,
            hourly.weatherCode.size,
            hourly.isDay.size
        )
        if (count <= 0) throw WeatherServiceException.EmptyForecast

        // Start the hourly strip at the top of the current hour in the forecast location.
        val hourStart = (current.time / 3600) * 3600
        var startIndex = count - 1
        for (index in 0 until count) {
            if (hourly.time[index] >= hourStart) {
                startIndex = index
                break
            }
        }

        val hours = ArrayList<HourlyForecast>()
        val endIndex = minOf(count, startIndex + 24)
        if (startIndex < endIndex) {
            for (index in startIndex until endIndex) {
                val chance = if (index < hourly.precipitationProbability.size) {
                    hourly.precipitationProbability[index] ?: 0
                } else {
                    0
                }
                hours.add(
                    HourlyForecast(
                        timeMillis = hourly.time[index] * 1000,
                        temperatureC = hourly.temperature2m[index],
                        weatherCode = hourly.weatherCode[index],
                        precipitationChance = chance,
                        isDay = hourly.isDay[index] != 0
                    )
                )
            }
        }

        val zone = timezone
            ?.let { runCatching { ZoneId.of(it) }.getOrNull() }
            ?: ZoneId.systemDefault()

        return WeatherSnapshot(
            temperatureC = current.temperature2m,
            apparentC = current.apparentTemperature,
            humidity = roundHalfAwayFromZeroPublic(current.relativeHumidity2m),
            windKph = current.windSpeed10m,
            weatherCode = current.weatherCode,
            isDay = current.isDay != 0,
            highC = high,
            lowC = low,
            sunriseMillis = sunriseEpoch * 1000,
            sunsetMillis = sunsetEpoch * 1000,
            hourly = hours,
            timeZone = zone,
            fetchedAtMillis = nowMillis
        )
    }

    companion object {
        fun roundHalfAwayFromZeroPublic(value: Double): Int =
            (if (value >= 0) floor(value + 0.5) else ceil(value - 0.5)).toInt()
    }
}