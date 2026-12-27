package com.justagoodpizza.lumaclock

import com.justagoodpizza.lumaclock.model.WeatherCodeMapper
import com.justagoodpizza.lumaclock.model.WeatherIcon
import com.justagoodpizza.lumaclock.model.WeatherUnits
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherPresentationTests {
    @Test
    fun testWeatherCodeMapping() {
        assertEquals(WeatherIcon.SUN, WeatherCodeMapper.conditionFor(0, isDay = true).icon)
        assertEquals(WeatherIcon.MOON_STARS, WeatherCodeMapper.conditionFor(0, isDay = false).icon)
        assertEquals("Partly cloudy", WeatherCodeMapper.conditionFor(2, isDay = true).description)
        assertEquals(WeatherIcon.CLOUD_SUN, WeatherCodeMapper.conditionFor(2, isDay = true).icon)
        assertEquals(WeatherIcon.CLOUD_MOON, WeatherCodeMapper.conditionFor(2, isDay = false).icon)
        assertEquals("Heavy rain", WeatherCodeMapper.conditionFor(65, isDay = true).description)
        assertEquals(WeatherIcon.THUNDER, WeatherCodeMapper.conditionFor(95, isDay = true).icon)
        assertEquals("Unsettled weather", WeatherCodeMapper.conditionFor(-1, isDay = true).description)
    }

    @Test
    fun testUnitConversion() {
        assertEquals("32°", WeatherUnits.temperature(0.0, usesFahrenheit = true))
        assertEquals("212°", WeatherUnits.temperature(100.0, usesFahrenheit = true))
        assertEquals("20°", WeatherUnits.temperature(20.0, usesFahrenheit = false))
        assertEquals("-40°", WeatherUnits.temperature(-40.0, usesFahrenheit = true))

        assertEquals("62 mph", WeatherUnits.wind(100.0, usesFahrenheit = true))
        assertEquals("100 km/h", WeatherUnits.wind(100.0, usesFahrenheit = false))
        assertEquals("10 km/h", WeatherUnits.wind(10.0, usesFahrenheit = false))
    }
}