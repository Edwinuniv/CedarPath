package com.cedarpath.ui.map

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cedarpath.data.Trip
import com.cedarpath.data.textToPath

// "13.5 km - about 3 h 22 min walking". Used by the trip form and the trip detail.
fun trailSummary(distanceKm: Double, walkingMinutes: Int): String =
    "%.1f km - about %s walking".format(distanceKm, durationText(walkingMinutes))

// 202 -> "3 h 22 min", 14 -> "14 min" (no "0 h" when it is less than an hour).
fun durationText(totalMinutes: Int): String {
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours == 0) "$minutes min" else "%d h %02d min".format(hours, minutes)
}

// The saved trail of a trip: the map with its path, then the distance and walking time.
// It uses only what is saved in Room, so it works without internet (except the map background).
@Composable
fun TripTrailCard(trip: Trip, modifier: Modifier = Modifier) {
    // Turning the text back into points is done once per trip, not at every recomposition.
    val points = remember(trip.path) { textToPath(trip.path) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (points.isEmpty()) {
            Text("No trail saved for this trip.")
        } else {
            TrailMap(
                trails = emptyList(), // no suggested trails here, only this trip's trail
                chosenPoints = listOf(points.first(), points.last()),
                path = points,
                onTrailClick = { },
                onMapTap = { }, // the saved trail cannot be changed here
                modifier = Modifier.fillMaxWidth().height(200.dp)
            )
            Text(trailSummary(trip.distanceKm, trip.walkingMinutes))
        }
    }
}
