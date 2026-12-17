package com.cedarpath.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cedarpath.data.AppDatabase
import com.cedarpath.data.SettingsRepository
import com.cedarpath.data.dataStore
import com.cedarpath.data.ChecklistRepository
import com.cedarpath.data.TripRepository
import com.cedarpath.ui.trips.timeText
import kotlinx.coroutines.flow.first

// The key of the trip id in the work's input data.
const val KEY_TRIP_ID = "tripId"

// Runs the day before a trip, even when the app is closed, and reminds the hiker
// of the trip and of the items still to pack, for example:
// "Tomorrow 7:30 AM: Qadisha Valley" - "3 items still unpacked"
class TripReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        // The hiker turned this reminder off in the Settings screen.
        val settings = SettingsRepository(applicationContext.dataStore).reminderSettings.first()
        if (!settings.dayBefore) return Result.success()

        val tripId = inputData.getInt(KEY_TRIP_ID, -1)
        // The worker reads the data through the repositories, like the ViewModels.
        val db = AppDatabase.getDatabase(applicationContext)
        val trip = TripRepository(db.tripDao()).tripById(tripId).first()
        // The trip was deleted or already done: nothing to remind.
        if (trip == null || trip.isCompleted) return Result.success()

        val items = ChecklistRepository(db.checklistItemDao()).itemsForTrip(tripId).first()
        val unpacked = items.count { !it.isChecked }
        val packingText = when (unpacked) {
            0 -> "Everything is packed. Have a great hike!"
            1 -> "1 item still unpacked"
            else -> "$unpacked items still unpacked"
        }
        val time = if (trip.startTime.isBlank()) "" else " ${timeText(trip.startTime)}"

        showNotification(
            context = applicationContext,
            channelId = CHANNEL_TRIP_REMINDERS,
            notificationId = tripNotificationId(tripId, NOTIFICATION_DAY_BEFORE),
            title = "Tomorrow$time: ${trip.routeName}",
            text = packingText,
            tripId = tripId
        )
        return Result.success()
    }
}
