package com.cedarpath.ui.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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

// The trail journal of a completed trip: notes about the hike and 1 to 5 stars.
// It starts with what was already saved and reports Save with the new values.
@Composable
fun TripJournalCard(
    trip: Trip,
    onSave: (notes: String, rating: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // rememberSaveable(trip.id): the typed notes survive rotation, and start again for another trip.
    var notes by rememberSaveable(trip.id) { mutableStateOf(trip.journalNotes) }
    var rating by rememberSaveable(trip.id) { mutableStateOf(trip.rating) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Trail journal", style = MaterialTheme.typography.titleMedium)
        // Five stars: tapping the 3rd star gives 3 stars. The chosen stars are coloured.
        Row {
            for (star in 1..5) {
                IconButton(onClick = { rating = star }) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = "$star stars",
                        tint = if (star <= rating) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }
        }
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("How was the hike?") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        // Save is enabled only when something changed since the last save.
        Button(
            onClick = { onSave(notes.trim(), rating) },
            enabled = notes.trim() != trip.journalNotes || rating != trip.rating
        ) {
            Text("Save journal")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TripJournalCardPreview() {
    CedarPathTheme {
        TripJournalCard(
            trip = Trip(
                id = 1,
                routeName = "Qadisha Valley",
                date = "2026-11-15",
                difficulty = "Medium",
                isCompleted = true,
                journalNotes = "Muddy after the rain, but the monastery view was worth it.",
                rating = 4
            ),
            onSave = { _, _ -> }
        )
    }
}
