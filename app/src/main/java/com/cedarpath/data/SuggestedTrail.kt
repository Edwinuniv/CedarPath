package com.cedarpath.data

// A well-known Lebanese trail that the app suggests.
// The start and end are real points on the map (latitude, longitude).
data class SuggestedTrail(
    val name: String,
    val difficulty: String, // "Easy", "Medium" or "Hard"
    val startLat: Double,
    val startLon: Double,
    val endLat: Double,
    val endLon: Double
)

// The trails are written in the code: they do not change, so they do not need a database.
val suggestedTrails = listOf(
    SuggestedTrail("Ehden to Horsh Ehden Reserve", "Easy", 34.2907, 35.9657, 34.3063, 35.9920),
    SuggestedTrail("Bsharri to Qannoubine Monastery", "Medium", 34.2507, 36.0100, 34.2574, 35.9497),
    SuggestedTrail("Barouk to Maasser el Chouf", "Medium", 33.7041, 35.6812, 33.6683, 35.6706),
    SuggestedTrail("Yahchouch to Jabal Moussa Reserve", "Medium", 34.0685, 35.7388, 34.0651, 35.7769),
    SuggestedTrail("Cedars of God to Bsharri", "Hard", 34.2432, 36.0486, 34.2507, 36.0100),
    SuggestedTrail("Tannourine Cedars to Baatara Gorge", "Hard", 34.2083, 35.9281, 34.1737, 35.8706)
)
