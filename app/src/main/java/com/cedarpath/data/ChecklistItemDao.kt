package com.cedarpath.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// The database operations we need for a trip's checklist.
@Dao
interface ChecklistItemDao {

    // Saves a new checklist item. Room creates its id.
    @Insert
    suspend fun insert(item: ChecklistItem)

    // All the checklist items of one trip, in the order they were added.
    @Query("SELECT * FROM checklist_items WHERE tripId = :tripId ORDER BY id")
    fun getItemsForTrip(tripId: Int): Flow<List<ChecklistItem>>

    // For every trip: how many items are ticked and how many there are.
    // isChecked is saved as 1 or 0, so SUM counts the ticked items.
    @Query("SELECT tripId, SUM(isChecked) AS packed, COUNT(*) AS total FROM checklist_items GROUP BY tripId")
    fun getPackingCounts(): Flow<List<PackingCount>>

    // Checks or unchecks one item.
    @Query("UPDATE checklist_items SET isChecked = :isChecked WHERE id = :id")
    suspend fun updateChecked(id: Int, isChecked: Boolean)

    // Changes the text of one item, for example to fix a typo.
    @Query("UPDATE checklist_items SET label = :label WHERE id = :id")
    suspend fun updateLabel(id: Int, label: String)

    // Deletes one item. Room finds the row by the item's id.
    @Delete
    suspend fun delete(item: ChecklistItem)
}
