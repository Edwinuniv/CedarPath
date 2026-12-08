package com.cedarpath.ui.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cedarpath.data.Trip
import com.cedarpath.ui.theme.CedarPathTheme

// The choices of the filter. "All" shows every trip.
val difficultyFilters = listOf("All", "Easy", "Medium", "Hard")

// Keeps only the trips of the chosen difficulty ("All" keeps them all).
fun filterByDifficulty(trips: List<Trip>, filter: String): List<Trip> =
    if (filter == "All") trips else trips.filter { it.difficulty == filter }

// A row of buttons above a list: All, Easy, Medium, Hard.
// The chosen one is a filled button, the others are outlined.
// weight(1f) and a small padding: the four buttons share the width, even on a small phone.
@Composable
fun DifficultyFilter(selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val smallPadding = PaddingValues(horizontal = 4.dp)
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (filter in difficultyFilters) {
            if (filter == selected) {
                Button(
                    onClick = { onSelect(filter) },
                    contentPadding = smallPadding,
                    modifier = Modifier.weight(1f)
                ) { Text(filter) }
            } else {
                OutlinedButton(
                    onClick = { onSelect(filter) },
                    contentPadding = smallPadding,
                    modifier = Modifier.weight(1f)
                ) { Text(filter) }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DifficultyFilterPreview() {
    CedarPathTheme {
        DifficultyFilter(selected = "Easy", onSelect = { })
    }
}
