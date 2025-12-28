package com.example.myapplication

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SimpleAlarmViewModel(private val dao: SimpleAlarmDao) : ViewModel() {

    val alarms = dao.getAllAlarms()

    fun insertAlarm(alarm: SimpleAlarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insert(alarm)
            if (alarm.enabled) {
                AlarmScheduler.scheduleAlarm(context, alarm, "simple")
                withContext(Dispatchers.Main) {
                    AlarmAppWidgetProvider.updateAllWidgets(context)
                }
            }
        }
    }

    fun updateAlarm(alarm: SimpleAlarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            AlarmScheduler.cancelAlarm(context, alarm)
            dao.insert(alarm)
            if (alarm.enabled) {
                AlarmScheduler.scheduleAlarm(context, alarm, "simple")
                withContext(Dispatchers.Main) {
                    AlarmAppWidgetProvider.updateAllWidgets(context)
                }
            } else {
                AlarmScheduler.cancelAlarm(context, alarm)
            }
        }
    }

    fun deleteAlarm(alarm: SimpleAlarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.delete(alarm)
            AlarmScheduler.cancelAlarm(context, alarm)
            withContext(Dispatchers.Main) {
                AlarmAppWidgetProvider.updateAllWidgets(context)
            }
        }
    }
}