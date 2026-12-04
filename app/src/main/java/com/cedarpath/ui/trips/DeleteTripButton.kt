package com.cedarpath.ui.trips

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

// A Delete button that first asks "Are you sure?", because deleting cannot be undone.
// onConfirm is called only when the user taps Delete in the dialog.
@Composable
fun DeleteTripButton(tripName: String, onConfirm: () -> Unit) {
    var showDialog by rememberSaveable { mutableStateOf(false) }

    OutlinedButton(onClick = { showDialog = true }) {
        Text("Delete", color = MaterialTheme.colorScheme.error)
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false }, // tap outside the dialog = cancel
            title = { Text("Delete this trip?") },
            text = { Text("\"$tripName\" and its checklist will be deleted. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    onConfirm()
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }
}
