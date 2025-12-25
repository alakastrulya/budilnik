package com.example.myapplication

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices

object GeofenceManager {

    private const val TAG = "GeofenceManager"

    fun addGeofence(context: Context, alarm: LocationAlarm) {
        val geofence = Geofence.Builder()
            .setRequestId(alarm.id.toString())
            .setCircularRegion(alarm.latitude, alarm.longitude, alarm.radius)
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
            .build()

        val geofencingRequest = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(geofence)
            .build()

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id,
            Intent(context, LocationAlarmReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val geofencingClient = LocationServices.getGeofencingClient(context)

        try {
            geofencingClient.addGeofences(geofencingRequest, pendingIntent)
                .addOnSuccessListener {
                    Log.d(TAG, "Geofence успешно добавлен для будильника ${alarm.id}")
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Ошибка при добавлении geofence", e)
                }
        } catch (e: SecurityException) {
            Log.e(TAG, "Нет разрешения на геолокацию для добавления geofence", e)
        }
    }

    fun removeGeofence(context: Context, alarmId: Int) {
        val geofencingClient = LocationServices.getGeofencingClient(context)

        try {
            geofencingClient.removeGeofences(listOf(alarmId.toString()))
                .addOnSuccessListener {
                    Log.d(TAG, "Geofence успешно удалён для будильника $alarmId")
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Ошибка при удалении geofence", e)
                }
        } catch (e: SecurityException) {
            Log.e(TAG, "Нет разрешения на геолокацию для удаления geofence", e)
        }
    }
}