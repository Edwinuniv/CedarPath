package com.cedarpath.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.cedarpath.MainActivity
import com.cedarpath.R

// One channel per type of notification, so the hiker can turn each one off in the phone settings.
const val CHANNEL_TRIP_REMINDERS = "trip_reminders"
const val CHANNEL_WEATHER = "weather"
const val CHANNEL_SUGGESTIONS = "suggestions"

// The types of trip notifications. With the trip id they make a different notification id
// for each trip and type, for example trip 3 day-before = 31.
const val NOTIFICATION_DAY_BEFORE = 1
const val NOTIFICATION_JOURNAL = 2
const val NOTIFICATION_WEATHER = 3

fun tripNotificationId(tripId: Int, type: Int): Int = tripId * 10 + type

// The weekly suggestion is not about one trip. 0 is never used by a trip notification (ids start at 1).
const val NOTIFICATION_ID_NEW_HIKE = 0

// The name of the extra that carries the trip id from a notification to MainActivity.
const val EXTRA_TRIP_ID = "tripId"

// Creates the channels (needed since Android 8.0). Creating a channel that already exists does nothing,
// so it is safe to call at every start of the app.
fun createNotificationChannels(context: Context) {
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val channels = listOf(
        NotificationChannel(CHANNEL_TRIP_REMINDERS, "Trip reminders", NotificationManager.IMPORTANCE_DEFAULT),
        NotificationChannel(CHANNEL_WEATHER, "Weather", NotificationManager.IMPORTANCE_DEFAULT),
        NotificationChannel(CHANNEL_SUGGESTIONS, "Suggestions", NotificationManager.IMPORTANCE_LOW)
    )
    for (channel in channels) {
        notificationManager.createNotificationChannel(channel)
    }
}

// True when the app may show notifications.
// Before Android 13 there is nothing to ask; from Android 13 the hiker must allow it.
fun canShowNotifications(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

// Shows one notification. When tripId is given, tapping the notification opens that trip.
// notificationId: a notification with the same id replaces the old one instead of adding a second.
fun showNotification(
    context: Context,
    channelId: String,
    notificationId: Int,
    title: String,
    text: String,
    tripId: Int? = null
) {
    if (!canShowNotifications(context)) return

    // What happens on tap: open MainActivity, with the trip id when there is one.
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        if (tripId != null) putExtra(EXTRA_TRIP_ID, tripId)
    }
    // A PendingIntent lets the system start our activity later, when the hiker taps.
    val pendingIntent = PendingIntent.getActivity(
        context,
        notificationId, // a different number per notification, so each one keeps its own trip id
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, channelId)
        .setContentTitle(title)
        .setContentText(text)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true) // the notification goes away once tapped
        .build()

    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    notificationManager.notify(notificationId, notification)
}
