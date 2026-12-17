package com.cedarpath.ui.trips

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// The saved time "19:30" shown as "7:30 PM".
// Locale.ENGLISH: AM and PM are written in English even on a phone set to another language.
fun timeText(time: String): String =
    LocalTime.parse(time).format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH))

// A clock to choose the start time of the trip, with AM and PM.
// It gives back the chosen time as "HH:mm" in 24 hours, for example "19:30" for 7:30 PM,
// so trips still sort by time and the time can be compared with now.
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
        is24Hour = false // the clock shows 1 to 12 with an AM / PM choice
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
