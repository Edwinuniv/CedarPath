package com.cedarpath.data

// Items that fit a trip of each difficulty. Harder trips need more gear.
private val itemsByDifficulty = mapOf(
    "Easy" to listOf("Sunglasses", "Small backpack"),
    "Medium" to listOf("Sunglasses", "Extra water", "Map of the trail", "Hat"),
    "Hard" to listOf("Trekking poles", "Extra water", "Map of the trail", "Headlamp", "Power bank", "Warm layer")
)

// Items that fit the weather of the trip day. forecast is null when it is not loaded.
private fun itemsForWeather(forecast: DayForecast?): List<String> {
    if (forecast == null) return emptyList()
    val items = mutableListOf<String>()
    val rainChance = forecast.rainChance ?: 0
    if (rainChance >= 40 || forecast.description.contains("Rain") ||
        forecast.description.contains("Drizzle") || forecast.description.contains("Thunderstorm")
    ) {
        items.add("Rain jacket")
    }
    if (forecast.description.contains("Snow")) {
        items.add("Waterproof boots")
    }
    val minTemperature = forecast.minTemperature
    if (minTemperature != null && minTemperature <= 5) {
        items.add("Warm layer")
        items.add("Gloves")
    }
    val maxTemperature = forecast.maxTemperature
    if (maxTemperature != null && maxTemperature >= 28) {
        items.add("Sunscreen")
        items.add("Hat")
    }
    return items
}

// The items to suggest for a trip: the ones that fit its difficulty and the weather,
// without the items already in its checklist (the case of the letters does not matter).
fun suggestedItems(difficulty: String, forecast: DayForecast?, checklist: List<ChecklistItem>): List<String> {
    val alreadyThere = checklist.map { it.label.lowercase() }
    val suggestions = itemsForWeather(forecast) + (itemsByDifficulty[difficulty] ?: emptyList())
    // distinct(): "Warm layer" can come from the weather and from the difficulty.
    return suggestions.distinct().filter { it.lowercase() !in alreadyThere }
}
