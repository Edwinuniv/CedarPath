package com.cedarpath.data

import kotlinx.coroutines.flow.Flow

// The one place the ViewModels ask for trip data. It calls the DAO.
class TripRepository(private val dao: TripDao) {

    val upcomingTrips: Flow<List<Trip>> = dao.getUpcomingTrips()

    val completedTrips: Flow<List<Trip>> = dao.getCompletedTrips()

    suspend fun completeTrip(id: Int) = dao.setCompleted(id, true)

    // Gives back the id Room chose for the new trip.
    suspend fun addTrip(trip: Trip): Int = dao.insert(trip).toInt()

    suspend fun updateTrip(trip: Trip) = dao.update(trip)

    suspend fun saveJournal(id: Int, notes: String, rating: Int) = dao.saveJournal(id, notes, rating)

    // The checklist items first, then the trip itself.
    suspend fun deleteTrip(trip: Trip) {
        dao.deleteChecklistOfTrip(trip.id)
        dao.delete(trip)
    }

    fun tripById(id: Int): Flow<Trip?> = dao.getTripById(id)
}
