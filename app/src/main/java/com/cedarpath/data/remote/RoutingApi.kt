package com.cedarpath.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// The free OpenStreetMap routing server for people on foot. It follows real paths and needs no key.
private const val BASE_URL = "https://routing.openstreetmap.de/routed-foot/"

// Retrofit turns this interface into real HTTP calls.
interface RoutingApi {

    // GET route/v1/driving/36.0486,34.2436;36.0100,34.2507?overview=full&geometries=geojson
    // "driving" is only the name the server's software uses in its URLs: this server walks.
    @GET("route/v1/driving/{coordinates}")
    suspend fun getRoute(
        // "startLon,startLat;endLon,endLat". encoded = true keeps the , and ; as they are.
        @Path("coordinates", encoded = true) coordinates: String,
        @Query("overview") overview: String = "full", // every point of the path
        @Query("geometries") geometries: String = "geojson" // points as [lon, lat] lists
    ): RouteResponseDto
}

// One Retrofit object for the whole app. Gson converts the JSON answer into our DTOs.
object RoutingNetwork {
    val api: RoutingApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(RoutingApi::class.java)
}
