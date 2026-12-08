package com.cedarpath.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView

// The middle of Lebanon, where the map opens.
private val LEBANON_CENTER = GeoPoint(33.95, 35.85)

// An OpenStreetMap map. osmdroid's MapView is a classic Android View,
// so AndroidView puts it inside our Compose screen.
@Composable
fun TrailMap(modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context ->
            // OpenStreetMap asks every app to identify itself when downloading map tiles.
            Configuration.getInstance().userAgentValue = context.packageName
            MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true) // pinch to zoom
                controller.setZoom(9.0)
                controller.setCenter(LEBANON_CENTER)
            }
        },
        modifier = modifier
    )
}
