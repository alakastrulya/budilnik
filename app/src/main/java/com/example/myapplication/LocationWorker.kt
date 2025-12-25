package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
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
            // Принудительно запрашиваем свежую локацию
            val cancellationToken = CancellationTokenSource()
            val locationResult = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationToken.token
            )

            // Tasks.await вместо .await()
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
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            }
                            appContext.startActivity(intent)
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