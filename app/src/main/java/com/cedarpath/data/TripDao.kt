package com.cedarpath.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// The database operations we need for trips.
@Dao
interface TripDao {

    // Saves a new trip. Room creates its id and gives it back, so the checklist can use it.
    @Insert
    suspend fun insert(trip: Trip): Long

    // All trips that are not completed yet, the nearest date and time first.
    @Query("SELECT * FROM trips WHERE isCompleted = 0 ORDER BY date, startTime")
    fun getUpcomingTrips(): Flow<List<Trip>>

    // All completed trips, the most recent first.
    @Query("SELECT * FROM trips WHERE isCompleted = 1 ORDER BY date DESC, startTime DESC")
    fun getCompletedTrips(): Flow<List<Trip>>

    // Marks one trip as completed (true) or not completed (false).
    @Query("UPDATE trips SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun setCompleted(id: Int, isCompleted: Boolean)

    // Saves the journal of a completed trip: what the hiker wrote and their stars.
    @Query("UPDATE trips SET journalNotes = :notes, rating = :rating WHERE id = :id")
    suspend fun saveJournal(id: Int, notes: String, rating: Int)

    // Saves the changes of an edited trip. Room finds the row by the trip's id.
    @Update
    suspend fun update(trip: Trip)

    // Deletes one trip. Room finds the row by the trip's id.
    @Delete
    suspend fun delete(trip: Trip)

    // Deletes the checklist items of a trip, so no items are left without their trip.
    @Query("DELETE FROM checklist_items WHERE tripId = :tripId")
    suspend fun deleteChecklistOfTrip(tripId: Int)

    // One trip found by its id, for the detail screen. Null if it does not exist.
    @Query("SELECT * FROM trips WHERE id = :id")
    fun getTripById(id: Int): Flow<Trip?>
}
