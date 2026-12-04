package com.cedarpath.data

import kotlinx.coroutines.flow.Flow

// The one place the ViewModels ask for trip data. It calls the DAO.
class TripRepository(private val dao: TripDao) {

    val upcomingTrips: Flow<List<Trip>> = dao.getUpcomingTrips()

    val completedTrips: Flow<List<Trip>> = dao.getCompletedTrips()

    suspend fun completeTrip(id: Int) = dao.setCompleted(id, true)

    suspend fun addTrip(trip: Trip) = dao.insert(trip)

    suspend fun updateTrip(trip: Trip) = dao.update(trip)

    suspend fun saveJournal(id: Int, notes: String, rating: Int) = dao.saveJournal(id, notes, rating)

    // The checklist items first, then the trip itself.
    suspend fun deleteTrip(trip: Trip) {
        dao.deleteChecklistOfTrip(trip.id)
        dao.delete(trip)
    }

    fun tripById(id: Int): Flow<Trip?> = dao.getTripById(id)
}
