package com.cedarpath.ui.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import com.cedarpath.data.SuggestedTrail
import com.cedarpath.data.TrailPath
import com.cedarpath.data.TrailPoint
import com.cedarpath.data.suggestedTrails
import com.cedarpath.ui.map.TrailMap
import com.cedarpath.ui.map.trailSummary
import com.cedarpath.ui.theme.CedarPathTheme
import java.time.LocalDate
import java.time.LocalTime

// The form to create a trip, also used to edit one. It keeps the typed text and reports Save.
// Its title ("New trip" or "Edit trip") is in the top bar (see AppTopBar.kt).
// The trail on the map comes from TripFormViewModel: the form shows it and reports taps.
// To edit a trip, the initial... values fill the form with the trip's current values.
@Composable
fun TripFormScreen(
    trailState: TrailPathUiState,
    chosenPoints: List<TrailPoint>,
    onMapTap: (TrailPoint) -> Unit,
    onChooseTrail: (SuggestedTrail) -> Unit,
    onClearTrail: () -> Unit,
    onRetry: () -> Unit,
    onSave: (routeName: String, date: String, startTime: String, difficulty: String, trail: TrailPath) -> Unit,
    modifier: Modifier = Modifier,
    initialRouteName: String = "",
    initialDate: String = "",
    initialStartTime: String = "",
    initialDifficulty: String = "Easy"
) {
    // The initial values are used only the first time the form is shown.
    var routeName by rememberSaveable { mutableStateOf(initialRouteName) }
    var date by rememberSaveable { mutableStateOf(initialDate) }
    var startTime by rememberSaveable { mutableStateOf(initialStartTime) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var difficulty by rememberSaveable { mutableStateOf(initialDifficulty) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    // Position of the chosen suggested trail in the list, -1 when none is chosen.
    // When editing a trip, its route name tells if it was a suggested trail.
    var selectedIndex by rememberSaveable {
        mutableStateOf(suggestedTrails.indexOfFirst { it.name == initialRouteName })
    }
    val selectedTrail = suggestedTrails.getOrNull(selectedIndex)

    // Choosing a suggested trail fills the route name and the difficulty, and loads its path.
    val chooseTrail = { trail: SuggestedTrail ->
        selectedIndex = suggestedTrails.indexOf(trail)
        routeName = trail.name
        difficulty = trail.difficulty
        onChooseTrail(trail)
    }

    // verticalScroll: the form is taller than the screen, so it scrolls to reach Save.
    // rememberScrollState keeps how far the form is scrolled.
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TrailMap(
            trails = suggestedTrails,
            chosenPoints = chosenPoints,
            // The path is drawn only when it is loaded.
            path = if (trailState is TrailPathUiState.Content) trailState.path.points else emptyList(),
            onTrailClick = chooseTrail,
            // A suggested trail has a fixed path: taps on the map are ignored while one is chosen.
            onMapTap = { point ->
                if (selectedTrail == null) onMapTap(point)
            },
            modifier = Modifier.fillMaxWidth().height(250.dp)
        )
        TrailPathStatus(state = trailState, chosenCount = chosenPoints.size, onRetry = onRetry)
        // With a suggested trail, the user can only go back to drawing their own trail.
        if (selectedTrail != null) {
            Text(
                "The path and difficulty of a suggested trail are fixed.",
                style = MaterialTheme.typography.bodySmall
            )
            OutlinedButton(onClick = {
                selectedIndex = -1
                routeName = ""
                onClearTrail()
            }) {
                Text("Draw my own trail")
            }
        }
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
        // The start time is chosen from a clock.
        OutlinedButton(
            onClick = { showTimePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (startTime.isBlank()) "Choose start time" else "Start time: ${timeText(startTime)}")
        }
        if (showTimePicker) {
            TripTimePickerDialog(
                initialTime = startTime,
                onTimeChosen = { chosen ->
                    startTime = chosen
                    showTimePicker = false
                },
                onDismiss = { showTimePicker = false }
            )
        }
        // A trip today cannot start at a time that has already passed.
        val timeHasPassed = date == LocalDate.now().toString() &&
            startTime.isNotBlank() && LocalTime.parse(startTime).isBefore(LocalTime.now())
        if (timeHasPassed) {
            Text(
                "This time has already passed today. Choose a later time.",
                color = MaterialTheme.colorScheme.error
            )
        }
        // The difficulty of a suggested trail is set by the trail; the user chooses it only for their own trail.
        val canChooseDifficulty = selectedTrail == null
        Text(if (canChooseDifficulty) "Difficulty: $difficulty" else "Difficulty: $difficulty (set by the trail)")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { difficulty = "Easy" }, enabled = canChooseDifficulty) { Text("Easy") }
            Button(onClick = { difficulty = "Medium" }, enabled = canChooseDifficulty) { Text("Medium") }
            Button(onClick = { difficulty = "Hard" }, enabled = canChooseDifficulty) { Text("Hard") }
        }
        // A trip can be saved only when its trail is loaded on the map.
        val trail = (trailState as? TrailPathUiState.Content)?.path
        Button(
            onClick = { if (trail != null) onSave(routeName, date, startTime, difficulty, trail) },
            enabled = routeName.isNotBlank() && date.isNotBlank() && startTime.isNotBlank() &&
                !timeHasPassed && trail != null
        ) {
            Text("Save trip")
        }
    }
}

// One line under the map that tells the user where they are: choosing, loading, the result or an error.
@Composable
fun TrailPathStatus(state: TrailPathUiState, chosenCount: Int, onRetry: () -> Unit) {
    // when on a sealed interface must handle every state.
    when (state) {
        is TrailPathUiState.ChoosingPoints -> Text(
            if (chosenCount == 0) "Tap the map to set the start of your trail, or choose a suggested trail."
            else "Now tap where the trail ends."
        )
        is TrailPathUiState.Loading -> Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            Text("Finding the walking path...")
        }
        is TrailPathUiState.Content -> Text(trailSummary(state.path.distanceKm, state.path.walkingMinutes))
        is TrailPathUiState.Error -> Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                state.message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f)
            )
            if (state.canRetry) {
                Button(onClick = onRetry) { Text("Retry") }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TrailPathStatusPreview() {
    CedarPathTheme {
        TrailPathStatus(
            state = TrailPathUiState.Error("No internet connection. Check it and try again."),
            chosenCount = 2,
            onRetry = {}
        )
    }
}
