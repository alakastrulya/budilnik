package com.example.myapplication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import android.content.Context

class AlarmViewModel(private val alarmDao: AlarmDao) : ViewModel() {

    val alarms: Flow<List<Alarm>> = alarmDao.getAllAlarms()

    fun insertAlarm(alarm: Alarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            alarmDao.insert(alarm)
            if (alarm.enabled) {
                AlarmScheduler.scheduleAlarm(context, alarm)
            }
        }
    }

    fun updateAlarm(alarm: Alarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            alarmDao.insert(alarm) // REPLACE strategy
            if (alarm.enabled) {
                AlarmScheduler.scheduleAlarm(context, alarm)
            } else {
                AlarmScheduler.cancelAlarm(context, alarm)
            }
        }
    }

    fun deleteAlarm(alarm: Alarm, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            alarmDao.delete(alarm)
            AlarmScheduler.cancelAlarm(context, alarm)
        }
    }
}