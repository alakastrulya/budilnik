package com.example.myapplication

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.myapplication.database.appDatabase
import com.example.myapplication.ring.LocationAlarmRingActivity
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.Tasks
import kotlinx.coroutines.runBlocking

class LocationWorker(private val appContext: Context, params: WorkerParameters) : Worker(appContext, params) {

    override fun doWork(): Result = runBlocking {
        Log.d("LocationWorker", "Worker запущен — начинаем получать локацию...")

        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(appContext)

        try {
            val cancellationToken = CancellationTokenSource()
            val locationResult = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationToken.token
            )

            val location = Tasks.await(locationResult)

            if (location != null) {
                Log.d("LocationWorker", "ЛОКАЦИЯ УСПЕШНО ПОЛУЧЕНА: ${location.latitude}, ${location.longitude}")

                val database = appContext.appDatabase()
                val dao = database.locationAlarmDao()
                val alarms = dao.getAllAlarmsBlocking()

                if (alarms.isEmpty()) {
                    Log.d("LocationWorker", "Нет активных будильников по геолокации")
                    return@runBlocking Result.success()
                }

                alarms.forEach { alarm ->
                    if (alarm.enabled) {
                        val distance = FloatArray(1)
                        android.location.Location.distanceBetween(
                            location.latitude,
                            location.longitude,
                            alarm.latitude,
                            alarm.longitude,
                            distance
                        )

                        Log.d("LocationWorker", "Будильник '${alarm.label}': расстояние ${distance[0].toInt()} м (радиус ${alarm.radius.toInt()} м)")

                        if (distance[0] <= alarm.radius) {
                            Log.d("LocationWorker", "🎉 БУДИЛЬНИК СРАБОТАЛ! ${alarm.label}")

                            val intent = Intent(appContext, LocationAlarmRingActivity::class.java).apply {
                                putExtra("alarm_id", alarm.id)
                                putExtra("label", alarm.label)
                                putExtra("sound_uri", alarm.soundUri)
                                putExtra("ring_mode", alarm.ringMode)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            }

                            val pendingIntent = PendingIntent.getActivity(
                                appContext,
                                alarm.id,
                                intent,
                                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                            )

                            try {
                                pendingIntent.send()
                                Log.d("LocationWorker", "Будильник запущен через ресивер: ${alarm.label}")
                            } catch (e: Exception) {
                                Log.e("LocationWorker", "Не удалось запустить ресивер", e)
                            }

                            val notification = NotificationCompat.Builder(appContext, "alarm_channel")
                                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                                .setContentTitle("Будильник сработал!")
                                .setContentText(alarm.label)
                                .setPriority(NotificationCompat.PRIORITY_MAX)
                                .setCategory(NotificationCompat.CATEGORY_ALARM)
                                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                                .setFullScreenIntent(pendingIntent, true)
                                .setAutoCancel(false)
                                .setOngoing(true)
                                .setSound(
                                    if (alarm.soundUri.isNotEmpty()) {
                                        Uri.parse(alarm.soundUri)
                                    } else {
                                        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                                            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                                    }
                                )

                                .apply {
                                    if (alarm.ringMode != 1) {
                                        setVibrate(longArrayOf(0, 1000, 500, 1000))
                                    }
                                }
                                .build()
                            NotificationManagerCompat.from(appContext).notify(alarm.id, notification)


                            val database = appContext.appDatabase()
                            val dao = database.locationAlarmDao()
                            runBlocking {
                                dao.insert(alarm.copy(enabled = false))
                            }
                            Log.d("LocationWorker", "Будильник '${alarm.label}' отключён после срабатывания")
                        }
                    }
                }
            } else {
                Log.w("LocationWorker", "Локация null — возможно, эмулятор не дал координаты")
            }
        } catch (e: SecurityException) {
            Log.e("LocationWorker", "Нет разрешения на локацию", e)
        } catch (e: Exception) {
            Log.e("LocationWorker", "Ошибка при получении локации", e)
        }

        Result.success()
    }
}