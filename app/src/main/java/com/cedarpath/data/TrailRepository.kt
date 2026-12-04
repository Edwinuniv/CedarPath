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

// Asks the routing server for the real walking path and turns the DTOs into a TrailPath.
// The server names (routes, geometry, coordinates) stay here and do not reach the screens.
class TrailRepository(private val api: RoutingApi) {

    // Throws an exception when there is no internet or the server fails.
    // The ViewModel catches it and shows an error with Retry.
    suspend fun getTrailPath(startLat: Double, startLon: Double, endLat: Double, endLon: Double): TrailPath {
        val response = api.getRoute("$startLon,$startLat;$endLon,$endLat")
        val route = response.routes.firstOrNull()
            ?: throw IllegalStateException("No path found between these two points")
        return TrailPath(
            // The server sends [longitude, latitude], so index 1 is the latitude.
            points = route.geometry.coordinates.map { TrailPoint(lat = it[1], lon = it[0]) },
            distanceKm = route.distance / 1000,
            walkingMinutes = (route.duration / 60).toInt()
        )
    }
}
