package com.cedarpath.data.remote

// DTOs: they copy the shape of the JSON the routing server sends back.
// Example of the answer:
// { "code": "Ok", "routes": [ { "distance": 13920.5, "duration": 11200.3,
//   "geometry": { "coordinates": [ [36.0486, 34.2436], [36.0479, 34.2441], ... ] } } ] }

data class RouteResponseDto(
    val code: String,
    val routes: List<RouteDto>
)

data class RouteDto(
    val distance: Double, // in meters
    val duration: Double, // walking time in seconds
    val geometry: GeometryDto
)

data class GeometryDto(
    // Every point of the path as [longitude, latitude] (longitude comes first in this format).
    val coordinates: List<List<Double>>
)
