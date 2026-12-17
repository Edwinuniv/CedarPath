package com.cedarpath.ui.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cedarpath.data.PackingCount
import com.cedarpath.data.Trip
import com.cedarpath.ui.theme.CedarPathTheme

// Shows the upcoming trips. It only displays data and reports taps.
@Composable
fun TripListScreen(
    trips: List<Trip>,
    packingCounts: Map<Int, PackingCount>,
    onAddTrip: () -> Unit,
    onOpenTrip: (Int) -> Unit,
    onCompleteTrip: (Trip) -> Unit,
    modifier: Modifier = Modifier,
    // Shown under the Add trip button, for example the card that asks for notifications.
    topCard: @Composable () -> Unit = { }
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // The chosen difficulty. rememberSaveable: it stays after a rotation.
        var filter by rememberSaveable { mutableStateOf("All") }
        val shownTrips = filterByDifficulty(trips, filter)

        Button(onClick = onAddTrip) {
            Text("Add trip")
        }
        topCard()
        if (trips.isEmpty()) {
            Text("No upcoming trips yet.")
        } else {
            DifficultyFilter(selected = filter, onSelect = { filter = it })
            if (shownTrips.isEmpty()) {
                Text("No upcoming $filter trip.")
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(shownTrips, key = { it.id }) { trip ->
                TripRow(
                    trip = trip,
                    onOpen = { onOpenTrip(trip.id) },
                    onComplete = { onCompleteTrip(trip) },
                    packing = packingCounts[trip.id]
                )
            }
        }
    }
}

// The day and start time of a trip, for example "2026-12-10 at 7:30 AM".
// Trips saved before the start time existed only show their date.
fun tripDateTime(trip: Trip): String =
    if (trip.startTime.isBlank()) trip.date else "${trip.date} at ${timeText(trip.startTime)}"

// One trip in the list, on its own card: its name, date and difficulty, an Open button,
// and a Done button when onComplete is given (completed trips do not need it).
// The whole card can be tapped to open the trip.
@Composable
// packing: the "5 / 8 packed" count, shown on upcoming trips only.
fun TripRow(
    trip: Trip,
    onOpen: () -> Unit,
    onComplete: (() -> Unit)? = null,
    packing: PackingCount? = null
) {
    Card(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
        TripRowContent(trip = trip, onOpen = onOpen, onComplete = onComplete, packing = packing)
    }
}

// What is inside the card.
@Composable
private fun TripRowContent(
    trip: Trip,
    onOpen: () -> Unit,
    onComplete: (() -> Unit)?,
    packing: PackingCount?
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // weight(1f): the text takes the free space, so long names do not push the buttons out.
        Column(modifier = Modifier.weight(1f)) {
            Text(trip.routeName, style = MaterialTheme.typography.titleMedium)
            Text(tripDateTime(trip))
            DifficultyLabel(trip.difficulty)
            if (packing != null) {
                Text("${packing.packed} / ${packing.total} packed")
            }
            // A completed trip also shows its journal stars, for example "★★★★☆".
            if (trip.isCompleted) {
                Text(
                    if (trip.rating == 0) "Not rated yet"
                    else "★".repeat(trip.rating) + "☆".repeat(5 - trip.rating),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        if (onComplete != null) {
            OutlinedButton(onClick = onComplete) {
                Text("Done")
            }
        }
        Button(onClick = onOpen) {
            Text("Open")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TripListScreenPreview() {
    CedarPathTheme {
        TripListScreen(
            trips = listOf(
                Trip(id = 1, routeName = "Qadisha Valley", date = "2026-11-15", startTime = "07:30", difficulty = "Medium"),
                Trip(id = 2, routeName = "Chouf Cedars", date = "2026-11-22", difficulty = "Easy")
            ),
            packingCounts = mapOf(1 to PackingCount(tripId = 1, packed = 5, total = 8)),
            onAddTrip = { },
            onOpenTrip = { },
            onCompleteTrip = { }
        )
    }
}
