package com.cedarpath.ui.detail

import android.content.Context
import android.content.Intent
import com.cedarpath.data.Trip
import com.cedarpath.ui.map.durationText
import com.cedarpath.ui.trips.tripDateTime

// The short text sent to friends, for example:
// "Qadisha Valley - 2026-12-10 at 7:30 AM - Medium - 8.0 km, about 2 h 00 min"
fun shareText(trip: Trip): String {
    val text = "${trip.routeName} - ${tripDateTime(trip)} - ${trip.difficulty}"
    // Trips saved without a trail have no distance to share.
    return if (trip.distanceKm == 0.0) text
    else text + " - %.1f km, about %s".format(trip.distanceKm, durationText(trip.walkingMinutes))
}

// An implicit intent: we only say "send this text" (ACTION_SEND),
// and Android shows the apps that can do it (WhatsApp, SMS, email...).
fun shareTrip(context: Context, trip: Trip) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText(trip))
    }
    // createChooser: the share sheet, so the hiker picks the app each time.
    context.startActivity(Intent.createChooser(intent, "Share trip plan"))
}
