package com.example.myapplication.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.widget.AlarmAppWidgetProvider
import com.example.myapplication.scheduler.AlarmScheduler
import com.example.myapplication.dao.SimpleAlarmDao
import com.example.myapplication.entity.SimpleAlarm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class  SimpleAlarmViewModel(private val dao: SimpleAlarmDao) : ViewModel() {

    val alarms = dao.getAllAlarms()

    fun insertAlarm(alarm: SimpleAlarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insert(alarm)
            if (alarm.enabled) {
                AlarmScheduler.scheduleAlarm(context, alarm, "simple")
                withContext(Dispatchers.Main) {
                    AlarmAppWidgetProvider.Companion.updateAllWidgets(context)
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
                    AlarmAppWidgetProvider.Companion.updateAllWidgets(context)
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
                AlarmAppWidgetProvider.Companion.updateAllWidgets(context)
            }
        }
    }
}