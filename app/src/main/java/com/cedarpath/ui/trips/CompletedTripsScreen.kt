package com.cedarpath.ui.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cedarpath.data.Trip
import com.cedarpath.ui.theme.CedarPathTheme

// True when the trip's name or its journal notes contain the searched text (big or small letters).
fun tripMatches(trip: Trip, search: String): Boolean =
    trip.routeName.contains(search, ignoreCase = true) ||
        trip.journalNotes.contains(search, ignoreCase = true)

// Shows the hikes already done, the most recent first, with a search field
// to find an old hike by its name or by what was written in its journal.
// It only displays data and reports taps.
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
        // The searched text. rememberSaveable: it stays after a rotation.
        var search by rememberSaveable { mutableStateOf("") }
        // The chosen difficulty, kept after a rotation too.
        var filter by rememberSaveable { mutableStateOf("All") }
        // With an empty search and "All" every trip matches, so the whole list is shown.
        val shownTrips = filterByDifficulty(trips, filter).filter { tripMatches(it, search.trim()) }

        if (trips.isEmpty()) {
            Text("No completed trips yet. Tap Done on a trip after your hike.")
        } else {
            // The stats use all completed trips, not only the ones the search shows.
            // trips is a Flow from Room, so the card updates as soon as a trip is marked done.
            HikingStatsCard(stats = hikingStats(trips))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search by name or journal notes") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            DifficultyFilter(selected = filter, onSelect = { filter = it })
            if (shownTrips.isEmpty()) {
                Text("No completed trip matches this search and difficulty.")
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(shownTrips, key = { it.id }) { trip ->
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
