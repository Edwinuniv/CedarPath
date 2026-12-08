package com.cedarpath.data

import com.cedarpath.data.remote.WeatherApi

// The weather of one day at one place, ready for the screens.
data class DayForecast(
    val description: String, // "Snow showers"
    val minTemperature: Double?, // in °C, null when unknown
    val maxTemperature: Double?,
    val rainChance: Int?, // in %
    val maxWindKmh: Double?,
    val elevationMeters: Int
)

// Open-Meteo gives forecasts for today and the next 15 days only.
const val FORECAST_DAYS_AHEAD = 15L

// Asks Open-Meteo for the weather of one day and turns the DTO into a DayForecast.
class WeatherRepository(private val api: WeatherApi) {

    // date is "YYYY-MM-DD". Throws an exception when there is no internet or the server fails;
    // the ViewModel catches it and shows an error with Retry.
    suspend fun getForecast(lat: Double, lon: Double, date: String): DayForecast {
        val response = api.getForecast(lat, lon, startDate = date, endDate = date)
        val daily = response.daily
        if (daily.time.isEmpty()) {
            throw IllegalStateException("No forecast for this day")
        }
        // We asked for one day, so we read the first entry of each list.
        return DayForecast(
            description = describeWeather(daily.weatherCode.firstOrNull()),
            minTemperature = daily.minTemperature.firstOrNull(),
            maxTemperature = daily.maxTemperature.firstOrNull(),
            rainChance = daily.rainChance.firstOrNull(),
            maxWindKmh = daily.maxWind.firstOrNull(),
            elevationMeters = response.elevation.toInt()
        )
    }
}

// Open-Meteo sends the weather as a number (the WMO weather code). This turns it into words.
fun describeWeather(code: Int?): String = when (code) {
    0 -> "Clear sky"
    1, 2 -> "Partly cloudy"
    3 -> "Cloudy"
    45, 48 -> "Fog"
    51, 53, 55, 56, 57 -> "Drizzle"
    61, 63, 65, 66, 67 -> "Rain"
    71, 73, 75, 77 -> "Snow"
    80, 81, 82 -> "Rain showers"
    85, 86 -> "Snow showers"
    95, 96, 99 -> "Thunderstorm"
    else -> "Unknown weather"
}
