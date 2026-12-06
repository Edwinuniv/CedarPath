package com.cedarpath.ui.trips

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable

// A clock to choose the start time of the trip, in 24 hours.
// It gives back the chosen time as "HH:mm", for example "07:30".
// initialTime is the time already chosen, or "" to start at 08:00.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripTimePickerDialog(
    initialTime: String,
    onTimeChosen: (String) -> Unit,
    onDismiss: () -> Unit
) {
    // "07:30" -> hour 7, minute 30. Hikes usually start in the morning, so 08:00 by default.
    val parts = initialTime.split(":")
    val state = rememberTimePickerState(
        initialHour = parts.getOrNull(0)?.toIntOrNull() ?: 8,
        initialMinute = parts.getOrNull(1)?.toIntOrNull() ?: 0,
        is24Hour = true
    )

    // Material3 has no time picker dialog yet, so the TimePicker is put inside an AlertDialog.
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Start time") },
        text = { TimePicker(state = state) },
        confirmButton = {
            TextButton(onClick = {
                // %02d writes the number with 2 digits: 7 -> "07".
                onTimeChosen("%02d:%02d".format(state.hour, state.minute))
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
