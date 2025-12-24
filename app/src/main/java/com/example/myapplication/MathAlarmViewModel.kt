package com.example.myapplication

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MathAlarmViewModel(private val dao: MathAlarmDao) : ViewModel() {

    val alarms = dao.getAllAlarms()

    fun insertAlarm(alarm: MathAlarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insert(alarm)
            if (alarm.enabled) {
                AlarmScheduler.scheduleAlarm(context, alarm, "math")
            }
        }
    }

    fun updateAlarm(alarm: MathAlarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insert(alarm)
            if (alarm.enabled) {
                AlarmScheduler.scheduleAlarm(context, alarm, "math")
            } else {
                AlarmScheduler.cancelAlarm(context, alarm)
            }
        }
    }

    fun deleteAlarm(alarm: MathAlarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.delete(alarm)
            AlarmScheduler.cancelAlarm(context, alarm)
        }
    }
}