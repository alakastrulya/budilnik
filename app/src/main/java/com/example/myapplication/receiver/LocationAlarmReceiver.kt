package com.example.myapplication.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.myapplication.ring.LocationAlarmRingActivity
import com.google.android.gms.location.GeofencingEvent

class LocationAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent)

        val alarmId = intent.getIntExtra("alarm_id", -1)
        val label = intent.getStringExtra("label") ?: "Будильник"
        val soundUri = intent.getStringExtra("sound_uri") ?: ""
        val ringMode = intent.getIntExtra("ring_mode", 0)

        val ringIntent = Intent(context, LocationAlarmRingActivity::class.java).apply {
            putExtra("alarm_id", alarmId)
            putExtra("label", label)
            putExtra("sound_uri", soundUri)
            putExtra("ring_mode", ringMode)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        context.startActivity(ringIntent)
        if (geofencingEvent?.hasError() == true) {
            Log.e("LocationReceiver", "Geofence error: ${geofencingEvent.errorCode}")
            return
        }

        if (geofencingEvent?.triggeringGeofences?.isNotEmpty() == true) {
            val ringIntent = Intent(context, LocationAlarmRingActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            context.startActivity(ringIntent)
        }
    }
}