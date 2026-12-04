package com.cedarpath.ui.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cedarpath.data.SuggestedTrail
import com.cedarpath.data.TrailPath
import com.cedarpath.data.TrailPoint
import com.cedarpath.data.TrailRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// What the trail part of the form shows. Only one state at a time.
sealed interface TrailPathUiState {
    data object ChoosingPoints : TrailPathUiState // waiting for the user to choose the start and end
    data object Loading : TrailPathUiState
    data class Content(val path: TrailPath) : TrailPathUiState
    data class Error(val message: String) : TrailPathUiState
}

// Keeps the start and end the user chose on the map and loads the walking path between them.
// savedTrail is given when editing a trip: the form then opens with that trail already drawn.
class TripFormViewModel(
    private val trailRepository: TrailRepository,
    savedTrail: TrailPath? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow<TrailPathUiState>(
        if (savedTrail != null) TrailPathUiState.Content(savedTrail) else TrailPathUiState.ChoosingPoints
    )
    val uiState = _uiState.asStateFlow()

    // The points chosen on the map: empty, only the start, or the start and the end.
    private val _chosenPoints = MutableStateFlow<List<TrailPoint>>(
        if (savedTrail != null) listOf(savedTrail.points.first(), savedTrail.points.last()) else emptyList()
    )
    val chosenPoints = _chosenPoints.asStateFlow()

    // First tap = start. Second tap = end, then the path is loaded.
    // A third tap starts a new trail from that point.
    fun onMapTap(point: TrailPoint) {
        if (_chosenPoints.value.size == 1) {
            _chosenPoints.value = _chosenPoints.value + point
            loadPath()
        } else {
            _chosenPoints.value = listOf(point)
            _uiState.value = TrailPathUiState.ChoosingPoints
        }
    }

    // A suggested trail already has its start and end.
    fun chooseTrail(trail: SuggestedTrail) {
        _chosenPoints.value = listOf(
            TrailPoint(trail.startLat, trail.startLon),
            TrailPoint(trail.endLat, trail.endLon)
        )
        loadPath()
    }

    // Removes the trail, so the user can draw their own one on the map.
    fun clearTrail() {
        _chosenPoints.value = emptyList()
        _uiState.value = TrailPathUiState.ChoosingPoints
    }

    // Also used by the Retry button.
    fun loadPath() {
        val points = _chosenPoints.value
        if (points.size < 2) return
        _uiState.value = TrailPathUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                val path = trailRepository.getTrailPath(points[0].lat, points[0].lon, points[1].lat, points[1].lon)
                TrailPathUiState.Content(path)
            } catch (e: IOException) {
                TrailPathUiState.Error("No internet connection. Check it and try again.")
            } catch (e: HttpException) {
                TrailPathUiState.Error("The trail server is not available right now. Try again later.")
            } catch (e: IllegalStateException) {
                TrailPathUiState.Error("No walking path was found between these two points.")
            }
        }
    }
}
