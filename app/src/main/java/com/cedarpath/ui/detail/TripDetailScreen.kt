package com.cedarpath.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.cedarpath.data.ChecklistItem
import com.cedarpath.data.Trip
import com.cedarpath.data.suggestedItems
import com.cedarpath.ui.map.TripTrailCard
import com.cedarpath.ui.theme.CedarPathTheme
import com.cedarpath.ui.trips.DeleteTripButton
import com.cedarpath.ui.trips.DifficultyLabel
import com.cedarpath.ui.trips.TripJournalCard
import com.cedarpath.ui.trips.tripDateTime
import com.cedarpath.ui.weather.TripWeatherCard
import com.cedarpath.ui.weather.WeatherUiState

// Shows one trip and its checklist. It only displays data and reports taps.
@Composable
fun TripDetailScreen(
    trip: Trip?,
    items: List<ChecklistItem>,
    weatherState: WeatherUiState,
    onToggleItem: (ChecklistItem) -> Unit,
    onAddItem: (String) -> Unit,
    onRenameItem: (ChecklistItem, String) -> Unit,
    onDeleteItem: (ChecklistItem) -> Unit,
    onRetryWeather: () -> Unit,
    onEditTrip: () -> Unit,
    onDeleteTrip: () -> Unit,
    onShareTrip: () -> Unit,
    onSaveJournal: (notes: String, rating: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // The text typed in the "new item" field. It survives rotation.
    var newLabel by rememberSaveable { mutableStateOf("") }

    // imePadding: when the keyboard opens, the screen shrinks above it,
    // so the add field at the bottom is not hidden behind the keyboard.
    Column(
        modifier = modifier.fillMaxSize().imePadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (trip == null) {
            Text("Trip not found.")
            return@Column
        }
        // Everything above the add field scrolls, so the checklist can grow
        // while the field stays at the bottom, easy to reach with the thumb.
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(trip.routeName, style = MaterialTheme.typography.headlineSmall)
                    Text(tripDateTime(trip))
                    DifficultyLabel(trip.difficulty)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // A completed trip is a record of a hike already done, so it cannot be edited.
                        if (!trip.isCompleted) {
                            OutlinedButton(onClick = onEditTrip) { Text("Edit") }
                        }
                        OutlinedButton(onClick = onShareTrip) { Text("Share") }
                        DeleteTripButton(tripName = trip.routeName, onConfirm = onDeleteTrip)
                    }
                    // The weather comes first, so it is seen without scrolling.
                    // A completed trip has no forecast anymore, so the card is not shown there.
                    if (!trip.isCompleted) {
                        TripWeatherCard(state = weatherState, onRetry = onRetryWeather)
                    }
                    // The journal is written after the hike, so it is shown on completed trips only.
                    if (trip.isCompleted) {
                        TripJournalCard(trip = trip, onSave = onSaveJournal)
                    }
                    TripTrailCard(trip = trip)
                    Text("Checklist", style = MaterialTheme.typography.titleMedium)
                    if (items.isNotEmpty()) {
                        PackingProgress(packed = items.count { it.isChecked }, total = items.size)
                    }
                    // Suggestions help to pack for an upcoming trip, so not on completed trips.
                    // The weather suggestions come once the forecast is loaded.
                    val forecast = (weatherState as? WeatherUiState.Content)?.forecast
                    val suggestions = suggestedItems(trip.difficulty, forecast, items)
                    if (!trip.isCompleted && suggestions.isNotEmpty()) {
                        SuggestedItemsRow(suggestions = suggestions, onAdd = onAddItem)
                    }
                }
            }
            if (items.isEmpty()) {
                item { Text("No items yet.") }
            }
            items(items, key = { it.id }) { item ->
                ChecklistRow(
                    item = item,
                    onToggle = { onToggleItem(item) },
                    onRename = { label -> onRenameItem(item, label) },
                    onDelete = { onDeleteItem(item) }
                )
            }
        }

        // The add field and button, always at the bottom of the screen.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newLabel,
                onValueChange = { newLabel = it },
                label = { Text("New item") },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    onAddItem(newLabel.trim())
                    newLabel = ""
                },
                enabled = newLabel.isNotBlank()
            ) {
                Text("Add")
            }
        }
    }
}

// One checklist line: a checkbox, its label, and buttons to edit or delete it.
@Composable
fun ChecklistRow(
    item: ChecklistItem,
    onToggle: () -> Unit,
    onRename: (String) -> Unit,
    onDelete: () -> Unit
) {
    var showEditDialog by rememberSaveable { mutableStateOf(false) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = item.isChecked, onCheckedChange = { onToggle() })
        // weight(1f): the label takes the free space, so the buttons stay on the right.
        Text(item.label, modifier = Modifier.weight(1f))
        IconButton(onClick = { showEditDialog = true }) {
            Icon(Icons.Filled.Edit, contentDescription = "Edit ${item.label}")
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, contentDescription = "Delete ${item.label}")
        }
    }

    if (showEditDialog) {
        EditItemDialog(
            currentLabel = item.label,
            onSave = { label ->
                onRename(label)
                showEditDialog = false
            },
            onDismiss = { showEditDialog = false }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TripDetailScreenPreview() {
    CedarPathTheme {
        TripDetailScreen(
            trip = Trip(id = 1, routeName = "Qadisha Valley", date = "2026-11-15", difficulty = "Medium"),
            items = listOf(
                ChecklistItem(id = 1, tripId = 1, label = "Water bottle", isChecked = true),
                ChecklistItem(id = 2, tripId = 1, label = "Headlamp")
            ),
            weatherState = WeatherUiState.TooFarAhead("2026-11-01"),
            onToggleItem = { },
            onAddItem = { },
            onRenameItem = { _, _ -> },
            onDeleteItem = { },
            onRetryWeather = { },
            onEditTrip = { },
            onDeleteTrip = { },
            onShareTrip = { },
            onSaveJournal = { _, _ -> }
        )
    }
}
