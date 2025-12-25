package com.example.myapplication

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class LocationAlarmViewModel(private val dao: LocationAlarmDao) : ViewModel() {

    val alarms = dao.getAllAlarms()

    fun insertAlarm(alarm: LocationAlarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insert(alarm)
            if (alarm.enabled) {
                startLocationChecking(context)
            }
        }
    }

    fun updateAlarm(alarm: LocationAlarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insert(alarm)
            if (alarm.enabled) {
                startLocationChecking(context)
            }
        }
    }

    fun deleteAlarm(alarm: LocationAlarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.delete(alarm)
            // Можно добавить логику отмены WorkManager, если нужно
            // Но в упрощённой версии — не обязательно
        }
    }

    private fun startLocationChecking(context: Context) {
        val workRequest = PeriodicWorkRequestBuilder<LocationWorker>(30, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "location_check_work",  // уникальное имя
            ExistingPeriodicWorkPolicy.KEEP,  // если уже запущен — не дублировать
            workRequest
        )
    }
}