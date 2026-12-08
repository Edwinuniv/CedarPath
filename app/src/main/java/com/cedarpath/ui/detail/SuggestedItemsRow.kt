package com.cedarpath.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cedarpath.ui.theme.CedarPathTheme

// A row of suggested items. Tapping one adds it to the checklist,
// then it disappears from the row because it is now in the list.
@Composable
fun SuggestedItemsRow(
    suggestions: List<String>,
    onAdd: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Suggested for this trip", style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(suggestions) { label ->
                OutlinedButton(onClick = { onAdd(label) }) {
                    Text("+ $label")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SuggestedItemsRowPreview() {
    CedarPathTheme {
        SuggestedItemsRow(suggestions = listOf("Trekking poles", "Headlamp"), onAdd = { })
    }
}
