package com.cedarpath.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cedarpath.ui.theme.CedarPathTheme

// "5 / 8 packed" and a bar that fills up as the hiker ticks items.
@Composable
fun PackingProgress(packed: Int, total: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("$packed / $total packed")
        LinearProgressIndicator(
            // A number from 0 (nothing packed) to 1 (everything packed).
            progress = { if (total == 0) 0f else packed.toFloat() / total },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PackingProgressPreview() {
    CedarPathTheme {
        PackingProgress(packed = 5, total = 8)
    }
}
