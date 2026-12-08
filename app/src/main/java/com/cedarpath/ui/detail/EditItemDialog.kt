package com.cedarpath.ui.detail

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

// A dialog to change the text of a checklist item. It starts with the current text.
@Composable
fun EditItemDialog(
    currentLabel: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var label by rememberSaveable { mutableStateOf(currentLabel) }

    AlertDialog(
        onDismissRequest = onDismiss, // tap outside the dialog = cancel
        title = { Text("Edit item") },
        text = {
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Item") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(label.trim()) },
                enabled = label.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
