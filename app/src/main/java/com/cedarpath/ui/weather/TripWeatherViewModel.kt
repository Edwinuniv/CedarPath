package com.cedarpath.ui.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cedarpath.data.DayForecast
import com.cedarpath.data.FORECAST_DAYS_AHEAD
import com.cedarpath.data.Trip
import com.cedarpath.data.TripRepository
import com.cedarpath.data.WeatherRepository
import com.cedarpath.data.textToPath
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDate

// What the weather card shows. Only one state at a time.
sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Content(val forecast: DayForecast) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
    // The trip is more than 15 days away: no forecast exists yet.
    data class TooFarAhead(val availableFrom: String) : WeatherUiState
    // No forecast to show: the trip is in the past or has no trail (no place).
    data class NotAvailable(val message: String) : WeatherUiState
}

// Loads the weather of the trip day at the start of its trail.
class TripWeatherViewModel(
    private val tripId: Int,
    private val tripRepository: TripRepository,
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        loadWeather()
    }

    // Also used by the Retry button.
    fun loadWeather() {
        _uiState.value = WeatherUiState.Loading
        viewModelScope.launch {
            // first(): we only need the trip once, not every change of it.
            val trip = tripRepository.tripById(tripId).first()
            _uiState.value = if (trip == null) {
                WeatherUiState.NotAvailable("Trip not found.")
            } else {
                forecastFor(trip)
            }
        }
    }

    // Decides if a forecast can exist for this trip, and asks the server only when it can.
    private suspend fun forecastFor(trip: Trip): WeatherUiState {
        val start = textToPath(trip.path).firstOrNull()
            ?: return WeatherUiState.NotAvailable("No trail saved for this trip, so no place for the weather.")

        val tripDay = LocalDate.parse(trip.date)
        val today = LocalDate.now()
        if (tripDay.isBefore(today)) {
            return WeatherUiState.NotAvailable("The weather forecast is shown for upcoming trips only.")
        }
        if (tripDay.isAfter(today.plusDays(FORECAST_DAYS_AHEAD))) {
            return WeatherUiState.TooFarAhead(tripDay.minusDays(FORECAST_DAYS_AHEAD).toString())
        }

        return try {
            WeatherUiState.Content(weatherRepository.getForecast(start.lat, start.lon, trip.date))
        } catch (e: IOException) {
            WeatherUiState.Error("No internet connection. Check it and try again.")
        } catch (e: HttpException) {
            WeatherUiState.Error("The weather server is not available right now. Try again later.")
        } catch (e: IllegalStateException) {
            WeatherUiState.Error("No forecast was found for this day.")
        }
    }
}
