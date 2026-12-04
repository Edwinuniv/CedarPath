package com.cedarpath.data.remote

import com.google.gson.annotations.SerializedName

// DTOs: they copy the shape of the JSON Open-Meteo sends back for one day.
// Example of the answer:
// { "elevation": 1930.0, "daily": { "time": ["2026-12-07"], "weather_code": [86],
//   "temperature_2m_max": [0.6], "temperature_2m_min": [-4.8],
//   "precipitation_probability_max": [88], "wind_speed_10m_max": [31.8] } }

data class ForecastResponseDto(
    val elevation: Double, // height of the place in meters
    val daily: DailyDto
)

// Each value is a list with one entry per day. We ask for one day, so each list has one entry.
// The values can be missing (null) for some days, so they are nullable.
// @SerializedName links a JSON name with underscores to a Kotlin name.
data class DailyDto(
    val time: List<String>,
    @SerializedName("weather_code") val weatherCode: List<Int?>,
    @SerializedName("temperature_2m_max") val maxTemperature: List<Double?>,
    @SerializedName("temperature_2m_min") val minTemperature: List<Double?>,
    @SerializedName("precipitation_probability_max") val rainChance: List<Int?>,
    @SerializedName("wind_speed_10m_max") val maxWind: List<Double?>
)
