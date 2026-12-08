package com.cedarpath.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// One hiking trip, saved as one row in the "trips" table.
@Entity(tableName = "trips")
data class Trip(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val routeName: String,
    val date: String, // typed as "YYYY-MM-DD" so trips sort by date
    val startTime: String = "", // "HH:mm" in 24 hours, for example "07:30"
    val difficulty: String, // "Easy", "Medium" or "Hard"
    val isCompleted: Boolean = false,
    // The trail chosen on the map. It is saved so the trail can be shown again
    // without internet, which is often missing in the mountains.
    val distanceKm: Double = 0.0,
    val walkingMinutes: Int = 0,
    val path: String = "", // every point as "lat,lon;lat,lon;..." (see TrailRepository.kt)
    // The trail journal, written after the hike (see the Completed screen).
    val journalNotes: String = "",
    val rating: Int = 0 // 1 to 5 stars, 0 = not rated yet
)
