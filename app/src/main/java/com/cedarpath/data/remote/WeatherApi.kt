package com.cedarpath.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// Open-Meteo: a free weather forecast service, HTTPS, no key needed.
private const val BASE_URL = "https://api.open-meteo.com/"

// The daily values we ask for, separated by commas.
private const val DAILY_VALUES =
    "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,wind_speed_10m_max"

interface WeatherApi {

    // GET v1/forecast?latitude=34.24&longitude=36.05&daily=...&timezone=auto&start_date=2026-12-07&end_date=2026-12-07
    // start_date = end_date: the forecast of one day only, the day of the trip.
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("start_date") startDate: String,
        @Query("end_date") endDate: String,
        @Query("daily") daily: String = DAILY_VALUES,
        @Query("timezone") timezone: String = "auto" // days start at midnight in Lebanon, not in London
    ): ForecastResponseDto
}

// One Retrofit object for the weather server, built like RoutingNetwork.
object WeatherNetwork {
    val api: WeatherApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(WeatherApi::class.java)
}
