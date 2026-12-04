package com.cedarpath.ui.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cedarpath.data.Trip
import com.cedarpath.ui.theme.CedarPathTheme

// Shows the hikes already done, the most recent first. It only displays data and reports taps.
@Composable
fun CompletedTripsScreen(
    trips: List<Trip>,
    onOpenTrip: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Completed trips", style = MaterialTheme.typography.headlineSmall)
        if (trips.isEmpty()) {
            Text("No completed trips yet. Tap Done on a trip after your hike.")
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(trips, key = { it.id }) { trip ->
                // Same row as the upcoming list, without the Done button.
                TripRow(trip = trip, onOpen = { onOpenTrip(trip.id) })
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CompletedTripsScreenPreview() {
    CedarPathTheme {
        CompletedTripsScreen(
            trips = listOf(
                Trip(id = 3, routeName = "Cedars of God to Bsharri", date = "2026-10-12", difficulty = "Hard", isCompleted = true, rating = 4),
                Trip(id = 4, routeName = "Ehden to Horsh Ehden Reserve", date = "2026-10-05", difficulty = "Easy", isCompleted = true)
            ),
            onOpenTrip = { }
        )
    }
}
