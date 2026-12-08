package com.cedarpath.ui.map

import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.viewinterop.AndroidView
import com.cedarpath.data.SuggestedTrail
import com.cedarpath.data.TrailPoint
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

// The middle of Lebanon, where the map opens.
private val LEBANON_CENTER = GeoPoint(33.95, 35.85)

// Id given to the start/end markers, so we can find and remove them when they change.
private const val CHOSEN_POINT_ID = "chosen-point"

// An OpenStreetMap map. osmdroid's MapView is a classic Android View,
// so AndroidView puts it inside our Compose screen.
// - each suggested trail has a marker at its start; tapping it reports the trail
// - tapping anywhere else on the map reports that point
// - the chosen start/end and the walking path are drawn on top
@Composable
fun TrailMap(
    trails: List<SuggestedTrail>,
    chosenPoints: List<TrailPoint>,
    path: List<TrailPoint>,
    onTrailClick: (SuggestedTrail) -> Unit,
    onMapTap: (TrailPoint) -> Unit,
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

                // The map is inside a screen that scrolls. When a finger touches the map,
                // the map asks its parent not to take the touch, so dragging moves the map
                // and not the whole screen. false = the map still handles the touch itself.
                setOnTouchListener { view, _ ->
                    view.parent.requestDisallowInterceptTouchEvent(true)
                    false
                }

                // One marker per suggested trail, added once when the map is created.
                for (trail in trails) {
                    val marker = Marker(this)
                    marker.position = GeoPoint(trail.startLat, trail.startLon)
                    marker.title = trail.name
                    marker.alpha = 0.6f // lighter than the chosen start and end
                    marker.setOnMarkerClickListener { _, _ ->
                        onTrailClick(trail)
                        true // we handled the tap
                    }
                    overlays.add(marker)
                }
            }
        },
        // Runs again when the chosen points, the path or the tap function change: redraw them.
        update = { mapView ->
            // Listens to taps on the map itself. It is made again here, not in factory,
            // so it always calls the newest onMapTap (factory runs only once, with the first one).
            // It is put first (index 0) so the markers above it receive their own taps before it.
            val tapReceiver = object : MapEventsReceiver {
                override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                    onMapTap(TrailPoint(p.latitude, p.longitude))
                    return true
                }

                override fun longPressHelper(p: GeoPoint): Boolean = false
            }
            mapView.overlays.removeAll { it is MapEventsOverlay }
            mapView.overlays.add(0, MapEventsOverlay(tapReceiver))

            // Remove the old path and the old start/end markers.
            mapView.overlays.removeAll { it is Polyline || (it is Marker && it.id == CHOSEN_POINT_ID) }

            if (path.isNotEmpty()) {
                val line = Polyline(mapView)
                line.setPoints(path.map { GeoPoint(it.lat, it.lon) })
                line.outlinePaint.color = Color.rgb(46, 94, 62) // forest green
                line.outlinePaint.strokeWidth = 10f
                // No info bubble here either: tapping the line would open an empty grey box.
                line.infoWindow = null
                mapView.overlays.add(line)
            }

            for ((index, point) in chosenPoints.withIndex()) {
                val marker = Marker(mapView)
                marker.id = CHOSEN_POINT_ID
                marker.position = GeoPoint(point.lat, point.lon)
                marker.title = if (index == 0) "Start" else "End"
                // No info bubble: tapping the marker would open an empty grey box.
                marker.infoWindow = null
                mapView.overlays.add(marker)
            }

            // Zoom to a new path once. The tag remembers the path the map already zoomed to,
            // so the map does not jump back while the user is moving it.
            if (path.isNotEmpty() && mapView.tag != path) {
                val box = BoundingBox.fromGeoPoints(path.map { GeoPoint(it.lat, it.lon) })
                // The zoom needs the size of the map. Before the first layout the size is 0,
                // so in that case we wait until the map has its size on the screen.
                if (mapView.isLayoutOccurred) {
                    mapView.zoomToBoundingBox(box, true, 60)
                } else {
                    mapView.addOnFirstLayoutListener { _, _, _, _, _ ->
                        mapView.zoomToBoundingBox(box, false, 60)
                    }
                }
                mapView.tag = path
            }

            mapView.invalidate() // draw the map again with the changes
        },
        // The MapView draws its tiles outside its own size when zoomed in;
        // clipToBounds cuts the drawing at the edges of the map box.
        modifier = modifier.clipToBounds()
    )
}
