package com.justagoodpizza.lumaclock.ui

import com.justagoodpizza.lumaclock.R
import com.justagoodpizza.lumaclock.model.WeatherIcon

/** Maps the pure-model weather icon keys to bundled vector drawables. */
fun weatherIconRes(icon: WeatherIcon): Int = when (icon) {
    WeatherIcon.SUN -> R.drawable.ic_weather_sun
    WeatherIcon.MOON_STARS -> R.drawable.ic_weather_moon_stars
    WeatherIcon.MOON -> R.drawable.ic_weather_moon
    WeatherIcon.CLOUD_SUN -> R.drawable.ic_weather_cloud_sun
    WeatherIcon.CLOUD_MOON -> R.drawable.ic_weather_cloud_moon
    WeatherIcon.CLOUD -> R.drawable.ic_weather_cloud
    WeatherIcon.FOG -> R.drawable.ic_weather_fog
    WeatherIcon.DRIZZLE -> R.drawable.ic_weather_drizzle
    WeatherIcon.SLEET -> R.drawable.ic_weather_sleet
    WeatherIcon.RAIN -> R.drawable.ic_weather_rain
    WeatherIcon.HEAVY_RAIN -> R.drawable.ic_weather_heavy_rain
    WeatherIcon.SNOW -> R.drawable.ic_weather_snow
    WeatherIcon.THUNDER -> R.drawable.ic_weather_thunder
}