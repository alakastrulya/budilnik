package com.example.myapplication

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OrientationAlarmViewModel(private val dao: OrientationAlarmDao) : ViewModel() {

    val alarms = dao.getAllAlarms()

    fun insertAlarm(alarm: OrientationAlarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insert(alarm)
            if (alarm.enabled) {
                AlarmScheduler.scheduleAlarm(context, alarm, "orientation")
                withContext(Dispatchers.Main) {
                    AlarmAppWidgetProvider.updateAllWidgets(context)
                }
            }
        }
    }

    fun updateAlarm(alarm: OrientationAlarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insert(alarm)
            if (alarm.enabled) {
                AlarmScheduler.scheduleAlarm(context, alarm, "orientation")
                withContext(Dispatchers.Main) {
                    AlarmAppWidgetProvider.updateAllWidgets(context)
                }
            } else {
                AlarmScheduler.cancelAlarm(context, alarm)
            }
        }
    }

    fun deleteAlarm(alarm: OrientationAlarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.delete(alarm)
            AlarmScheduler.cancelAlarm(context, alarm)
            withContext(Dispatchers.Main) {
                AlarmAppWidgetProvider.updateAllWidgets(context)
            }
        }
    }
}