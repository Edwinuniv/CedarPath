package com.cedarpath.ui.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.cedarpath.data.SuggestedTrail
import com.cedarpath.data.suggestedTrails
import com.cedarpath.ui.map.TrailMap
import com.cedarpath.ui.theme.CedarPathTheme

// The form to create a trip. It keeps the typed text and reports Save.
@Composable
fun TripFormScreen(
    onSave: (routeName: String, date: String, difficulty: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var routeName by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf("") }
    var difficulty by rememberSaveable { mutableStateOf("Easy") }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    // Position of the chosen suggested trail in the list, -1 when none is chosen.
    var selectedIndex by rememberSaveable { mutableStateOf(-1) }
    val selectedTrail = suggestedTrails.getOrNull(selectedIndex)

    // Choosing a suggested trail fills the route name and the difficulty.
    val chooseTrail = { trail: SuggestedTrail ->
        selectedIndex = suggestedTrails.indexOf(trail)
        routeName = trail.name
        difficulty = trail.difficulty
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("New trip", style = MaterialTheme.typography.headlineSmall)
        TrailMap(
            trails = suggestedTrails,
            selectedTrail = selectedTrail,
            onTrailClick = chooseTrail,
            modifier = Modifier.fillMaxWidth().height(250.dp)
        )
        Text("Suggested trails", style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(suggestedTrails) { trail ->
                // The chosen trail is a filled button, the others are outlined.
                if (trail == selectedTrail) {
                    Button(onClick = { chooseTrail(trail) }) { Text(trail.name) }
                } else {
                    OutlinedButton(onClick = { chooseTrail(trail) }) { Text(trail.name) }
                }
            }
        }
        OutlinedTextField(
            value = routeName,
            onValueChange = { routeName = it },
            label = { Text("Route name") },
            modifier = Modifier.fillMaxWidth()
        )
        // The date is chosen from a calendar instead of being typed.
        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (date.isBlank()) "Choose date" else "Date: $date")
        }
        if (showDatePicker) {
            TripDatePickerDialog(
                onDateChosen = { chosen ->
                    date = chosen
                    showDatePicker = false
                },
                onDismiss = { showDatePicker = false }
            )
        }
        Text("Difficulty: $difficulty")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { difficulty = "Easy" }) { Text("Easy") }
            Button(onClick = { difficulty = "Medium" }) { Text("Medium") }
            Button(onClick = { difficulty = "Hard" }) { Text("Hard") }
        }
        Button(
            onClick = { onSave(routeName, date, difficulty) },
            enabled = routeName.isNotBlank() && date.isNotBlank()
        ) {
            Text("Save trip")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TripFormScreenPreview() {
    CedarPathTheme {
        TripFormScreen(onSave = { _, _, _ -> })
    }
}
