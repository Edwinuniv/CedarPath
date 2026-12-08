package com.cedarpath.ui.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cedarpath.data.ChecklistRepository
import com.cedarpath.data.TrailPath
import com.cedarpath.data.Trip
import com.cedarpath.data.TripRepository
import com.cedarpath.data.pathToText
import com.cedarpath.notifications.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Holds the trip list for the screens and saves new trips.
class TripListViewModel(
    private val repository: TripRepository,
    private val checklistRepository: ChecklistRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    // Upcoming trips as state the screen can collect. Starts as an empty list.
    val upcomingTrips = repository.upcomingTrips.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    // The packing count of every trip (for example 5 / 8 packed), found by trip id.
    val packingCounts = checklistRepository.packingCounts.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyMap()
    )

    // Completed trips for the Completed screen, the same way.
    val completedTrips = repository.completedTrips.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    // Called when the user taps Done on a trip after the hike.
    // The trip leaves the upcoming list by itself, because the list is a Flow from Room.
    fun completeTrip(trip: Trip) {
        viewModelScope.launch {
            repository.completeTrip(trip.id)
        }
        reminderScheduler.cancelTripReminders(trip.id)
    }

    // Called by the edit form when the user taps Save.
    // copy() keeps the id and isCompleted of the trip and changes only the edited values.
    fun updateTrip(
        trip: Trip,
        routeName: String,
        date: String,
        startTime: String,
        difficulty: String,
        trail: TrailPath
    ) {
        val updatedTrip = trip.copy(
            routeName = routeName,
            date = date,
            startTime = startTime,
            difficulty = difficulty,
            distanceKm = trail.distanceKm,
            walkingMinutes = trail.walkingMinutes,
            path = pathToText(trail.points)
        )
        viewModelScope.launch {
            repository.updateTrip(updatedTrip)
        }
        // The date may have changed, so the reminders are planned again.
        reminderScheduler.scheduleTripReminders(updatedTrip)
    }

    // Called when the user taps Save journal on a completed trip.
    // The detail screen updates by itself, because the trip is a Flow from Room.
    fun saveJournal(trip: Trip, notes: String, rating: Int) {
        viewModelScope.launch {
            repository.saveJournal(trip.id, notes, rating)
        }
    }

    // Called when the user confirms Delete on the trip detail. The lists update by themselves.
    fun deleteTrip(trip: Trip) {
        viewModelScope.launch {
            repository.deleteTrip(trip)
        }
        reminderScheduler.cancelTripReminders(trip.id)
    }

    // Called by the trip form when the user taps Save. The trail comes from the map.
    // The new trip starts with the essential items already in its checklist.
    fun addTrip(routeName: String, date: String, startTime: String, difficulty: String, trail: TrailPath) {
        val newTrip = Trip(
            routeName = routeName,
            date = date,
            startTime = startTime,
            difficulty = difficulty,
            distanceKm = trail.distanceKm,
            walkingMinutes = trail.walkingMinutes,
            path = pathToText(trail.points)
        )
        viewModelScope.launch {
            val tripId = repository.addTrip(newTrip)
            checklistRepository.addEssentialItems(tripId)
            // The reminders need the id Room just gave to the trip.
            reminderScheduler.scheduleTripReminders(newTrip.copy(id = tripId))
        }
    }
}
