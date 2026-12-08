package com.cedarpath.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cedarpath.data.ReminderSettings
import com.cedarpath.ui.theme.CedarPathTheme

// A switch for each reminder. It only displays the settings and reports the changes.
@Composable
fun SettingsScreen(
    settings: ReminderSettings,
    onDayBeforeChange: (Boolean) -> Unit,
    onWeatherChange: (Boolean) -> Unit,
    onJournalChange: (Boolean) -> Unit,
    onNewHikeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Choose the reminders you want.")
        ReminderSwitch(
            title = "The day before a trip",
            description = "The trip and the items still to pack",
            checked = settings.dayBefore,
            onCheckedChange = onDayBeforeChange
        )
        ReminderSwitch(
            title = "Weather",
            description = "The forecast of the trip day, the evening before",
            checked = settings.weather,
            onCheckedChange = onWeatherChange
        )
        ReminderSwitch(
            title = "Journal after the hike",
            description = "On the evening of the trip day, if it is not marked done",
            checked = settings.journal,
            onCheckedChange = onJournalChange
        )
        ReminderSwitch(
            title = "New hike suggestions",
            description = "Once a week, when no hike is planned",
            checked = settings.newHike,
            onCheckedChange = onNewHikeChange
        )
    }
}

// One line: the name of the reminder, a short explanation, and its switch on the right.
@Composable
fun ReminderSwitch(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    CedarPathTheme {
        SettingsScreen(
            settings = ReminderSettings(weather = false),
            onDayBeforeChange = { },
            onWeatherChange = { },
            onJournalChange = { },
            onNewHikeChange = { }
        )
    }
}
