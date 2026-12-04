package com.cedarpath.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.cedarpath.data.SuggestedTrail
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

// The middle of Lebanon, where the map opens.
private val LEBANON_CENTER = GeoPoint(33.95, 35.85)

// An OpenStreetMap map. osmdroid's MapView is a classic Android View,
// so AndroidView puts it inside our Compose screen.
// Each suggested trail has a marker at its start. Tapping a marker reports the trail.
@Composable
fun TrailMap(
    trails: List<SuggestedTrail>,
    selectedTrail: SuggestedTrail?,
    onTrailClick: (SuggestedTrail) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { context ->
            // OpenStreetMap asks every app to identify itself when downloading map tiles.
            Configuration.getInstance().userAgentValue = context.packageName
            MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true) // pinch to zoom
                controller.setZoom(9.0)
                controller.setCenter(LEBANON_CENTER)

                // One marker per suggested trail, added once when the map is created.
                for (trail in trails) {
                    val marker = Marker(this)
                    marker.position = GeoPoint(trail.startLat, trail.startLon)
                    marker.title = trail.name
                    marker.setOnMarkerClickListener { _, _ ->
                        onTrailClick(trail)
                        true // we handled the tap
                    }
                    overlays.add(marker)
                }
            }
        },
        // Runs again when selectedTrail changes: zoom in on the chosen trail.
        update = { mapView ->
            // The tag remembers which trail the map already moved to,
            // so the map does not jump back while the user is moving it.
            if (selectedTrail != null && mapView.tag != selectedTrail) {
                mapView.controller.setZoom(13.0)
                mapView.controller.setCenter(GeoPoint(selectedTrail.startLat, selectedTrail.startLon))
                mapView.tag = selectedTrail
            }
        },
        modifier = modifier
    )
}
