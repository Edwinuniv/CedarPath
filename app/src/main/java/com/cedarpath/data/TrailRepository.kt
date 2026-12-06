package com.cedarpath.data

import com.cedarpath.data.remote.RoutingApi

// One point of a trail on the map.
data class TrailPoint(val lat: Double, val lon: Double)

// The walking path between two points, ready for the screens.
data class TrailPath(
    val points: List<TrailPoint>,
    val distanceKm: Double,
    val walkingMinutes: Int
)

// Room saves simple values like text and numbers, not lists of points.
// So the path is saved as one text: "34.2432,36.0486;34.2441,36.0479;..."
fun pathToText(points: List<TrailPoint>): String =
    points.joinToString(";") { "${it.lat},${it.lon}" }

// The opposite: turns the saved text back into points. An empty text gives no points.
fun textToPath(text: String): List<TrailPoint> =
    if (text.isBlank()) emptyList()
    else text.split(";").map { pair ->
        val (lat, lon) = pair.split(",")
        TrailPoint(lat.toDouble(), lon.toDouble())
    }

// The trail saved with a trip, as a TrailPath again. Null when the trip has no saved trail.
fun Trip.savedTrail(): TrailPath? {
    val points = textToPath(path)
    return if (points.isEmpty()) null else TrailPath(points, distanceKm, walkingMinutes)
}

// Asks the routing server for the real walking path and turns the DTOs into a TrailPath.
// The server names (routes, geometry, coordinates) stay here and do not reach the screens.
class TrailRepository(private val api: RoutingApi) {

    // Throws an exception when there is no internet or the server fails.
    // The ViewModel catches it and shows an error with Retry.
    suspend fun getTrailPath(startLat: Double, startLon: Double, endLat: Double, endLon: Double): TrailPath {
        val response = api.getRoute("$startLon,$startLat;$endLon,$endLat")
        val route = response.routes.firstOrNull()
            ?: throw IllegalStateException("No path found between these two points")
        val distanceKm = route.distance / 1000
        return TrailPath(
            // The server sends [longitude, latitude], so index 1 is the latitude.
            points = route.geometry.coordinates.map { TrailPoint(lat = it[1], lon = it[0]) },
            distanceKm = distanceKm,
            // The server's time is for walking in a city, too fast for a mountain trail.
            // So we use the hiking pace instead: distance / speed = hours, x 60 = minutes.
            walkingMinutes = (distanceKm / HIKING_SPEED_KMH * 60).toInt()
        )
    }
}

// The usual walking speed of a hiker on a mountain trail, in km per hour.
private const val HIKING_SPEED_KMH = 4.0
