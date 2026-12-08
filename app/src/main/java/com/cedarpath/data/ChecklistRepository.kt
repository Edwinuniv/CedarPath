package com.cedarpath.data

import kotlinx.coroutines.flow.Flow

// The one place the ViewModels ask for checklist data. It calls the DAO.
class ChecklistRepository(private val dao: ChecklistItemDao) {

    fun itemsForTrip(tripId: Int): Flow<List<ChecklistItem>> = dao.getItemsForTrip(tripId)

    suspend fun addItem(item: ChecklistItem) = dao.insert(item)

    // Puts the essential items (see EssentialItems.kt) in the checklist of a new trip.
    suspend fun addEssentialItems(tripId: Int) {
        for (label in essentialItems) {
            dao.insert(ChecklistItem(tripId = tripId, label = label))
        }
    }

    suspend fun setChecked(id: Int, isChecked: Boolean) = dao.updateChecked(id, isChecked)

    suspend fun renameItem(id: Int, label: String) = dao.updateLabel(id, label)

    suspend fun deleteItem(item: ChecklistItem) = dao.delete(item)
}
