package com.example.myapplication.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.widget.AlarmAppWidgetProvider
import com.example.myapplication.scheduler.AlarmScheduler
import com.example.myapplication.dao.MathAlarmDao
import com.example.myapplication.entity.MathAlarm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MathAlarmViewModel(private val dao: MathAlarmDao) : ViewModel() {

    val alarms = dao.getAllAlarms()

    fun insertAlarm(alarm: MathAlarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insert(alarm)
            if (alarm.enabled) {
                AlarmScheduler.scheduleAlarm(context, alarm, "math")
                withContext(Dispatchers.Main) {
                    AlarmAppWidgetProvider.Companion.updateAllWidgets(context)
                }
            }
        }
    }

    fun updateAlarm(alarm: MathAlarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insert(alarm)
            if (alarm.enabled) {
                AlarmScheduler.scheduleAlarm(context, alarm, "math")
                withContext(Dispatchers.Main) {
                    AlarmAppWidgetProvider.Companion.updateAllWidgets(context)
                }
            } else {
                AlarmScheduler.cancelAlarm(context, alarm)
            }
        }
    }

    fun deleteAlarm(alarm: MathAlarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.delete(alarm)
            AlarmScheduler.cancelAlarm(context, alarm)
            withContext(Dispatchers.Main) {
                AlarmAppWidgetProvider.Companion.updateAllWidgets(context)
            }
        }
    }
}