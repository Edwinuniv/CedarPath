package com.cedarpath.ui.weather

import com.cedarpath.data.DayForecast

// A short tip for the hiker, based on the forecast of the trip day.
// Only one tip is shown: the most important one comes first in the when.
fun weatherAdvice(forecast: DayForecast): String {
    val min = forecast.minTemperature
    val max = forecast.maxTemperature
    val wind = forecast.maxWindKmh
    val rainChance = forecast.rainChance ?: 0 // unknown = no rain expected

    return when {
        forecast.description == "Thunderstorm" ->
            "Thunderstorms are expected: check the forecast again before you leave."
        forecast.description.contains("Snow") ->
            "Snow on the trail: wear waterproof boots and warm clothes."
        min != null && min <= 0 ->
            "It's freezing out there: wear warm layers, gloves and a hat."
        rainChance >= 50 || forecast.description.contains("Rain") || forecast.description == "Drizzle" ->
            "Rain is likely: bring a rain jacket and keep your phone dry."
        wind != null && wind >= 40 ->
            "Strong wind on the trail: bring a windproof jacket."
        max != null && max >= 30 ->
            "A hot day: bring extra water, a hat and sunscreen."
        max != null && max < 12 ->
            "A cool day: bring a jacket."
        else -> "Nice weather for a hike. Enjoy the trail!"
    }
}
