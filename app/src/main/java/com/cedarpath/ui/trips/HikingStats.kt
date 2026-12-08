package com.cedarpath.ui.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cedarpath.data.Trip
import com.cedarpath.ui.map.durationText
import com.cedarpath.ui.theme.CedarPathTheme

// A summary of all the hikes done.
data class HikingStats(
    val hikes: Int,
    val totalKm: Double,
    val totalMinutes: Int,
    val averageStars: Double? // null when no hike is rated yet
)

// Computes the stats from the completed trips. Hikes without stars (rating 0) are not in the average.
fun hikingStats(completedTrips: List<Trip>): HikingStats {
    val ratings = completedTrips.map { it.rating }.filter { it > 0 }
    return HikingStats(
        hikes = completedTrips.size,
        totalKm = completedTrips.sumOf { it.distanceKm },
        totalMinutes = completedTrips.sumOf { it.walkingMinutes },
        averageStars = if (ratings.isEmpty()) null else ratings.average()
    )
}

// The card at the top of the Completed screen.
@Composable
fun HikingStatsCard(stats: HikingStats, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("My hiking stats", style = MaterialTheme.typography.titleMedium)
            Text(if (stats.hikes == 1) "1 hike" else "${stats.hikes} hikes")
            Text("%.1f km walked".format(stats.totalKm))
            Text("${durationText(stats.totalMinutes)} of walking")
            val stars = stats.averageStars
            Text(if (stars == null) "No stars yet" else "%.1f ★ on average".format(stars))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HikingStatsCardPreview() {
    CedarPathTheme {
        HikingStatsCard(HikingStats(hikes = 4, totalKm = 38.5, totalMinutes = 590, averageStars = 4.3))
    }
}
