package com.cedarpath.ui.weather

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cedarpath.data.DayForecast
import com.cedarpath.ui.theme.CedarPathTheme

// A number without decimals, or "?" when the server did not send it.
private fun Double?.rounded(): String = if (this == null) "?" else "%.0f".format(this)

// The weather on the trip day. It only displays the state and reports Retry.
// It is on its own card, so it is easy to find on the trip screen.
@Composable
fun TripWeatherCard(state: WeatherUiState, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        TripWeatherContent(state = state, onRetry = onRetry)
    }
}

// What is inside the card.
@Composable
private fun TripWeatherContent(state: WeatherUiState, onRetry: () -> Unit) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Weather on the trip day", style = MaterialTheme.typography.titleMedium)
        // when on a sealed interface must handle every state.
        when (state) {
            is WeatherUiState.Loading -> Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Text("Loading the weather...")
            }
            is WeatherUiState.Content -> {
                val f = state.forecast
                Text("${f.description} (at ${f.elevationMeters} m)")
                Text(
                    "${f.minTemperature.rounded()}° to ${f.maxTemperature.rounded()}°C" +
                        " - rain ${f.rainChance ?: "?"}% - wind ${f.maxWindKmh.rounded()} km/h"
                )
                // A tip that fits this weather, for example "A cool day: bring a jacket."
                Text(
                    weatherAdvice(f),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            is WeatherUiState.TooFarAhead -> Text(
                "The forecast will be available from ${state.availableFrom} (15 days before the trip)."
            )
            is WeatherUiState.NotAvailable -> Text(state.message)
            is WeatherUiState.Error -> Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    state.message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = onRetry) { Text("Retry") }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TripWeatherCardPreview() {
    CedarPathTheme {
        TripWeatherCard(
            state = WeatherUiState.Content(
                DayForecast("Snow showers", -4.8, 0.6, 88, 31.8, 1930)
            ),
            onRetry = { }
        )
    }
}
