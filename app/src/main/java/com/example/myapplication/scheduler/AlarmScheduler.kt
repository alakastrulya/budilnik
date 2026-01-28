package com.example.myapplication.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import com.example.myapplication.receiver.AlarmReceiver
import com.example.myapplication.entity.LocationAlarm
import com.example.myapplication.entity.MathAlarm
import com.example.myapplication.entity.OrientationAlarm
import com.example.myapplication.entity.SimpleAlarm
import java.util.Calendar

object AlarmScheduler {
    private const val TAG = "AlarmScheduler"

    private fun getRequestCode(alarmId: Int): Int = if (alarmId == 0) 10000 else alarmId

    fun scheduleAlarm(context: Context, alarm: Any, type: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                requestExactAlarmPermission(context)
                return
            }
        }

        val id = when (alarm) {
            is SimpleAlarm -> alarm.id
            is MathAlarm -> alarm.id
            is OrientationAlarm -> alarm.id
            is LocationAlarm -> alarm.id
            else -> return
        }

        val hour = when (alarm) {
            is SimpleAlarm -> alarm.hour
            is MathAlarm -> alarm.hour
            is OrientationAlarm -> alarm.hour
            else -> return
        }

        val minute = when (alarm) {
            is SimpleAlarm -> alarm.minute
            is MathAlarm -> alarm.minute
            is OrientationAlarm -> alarm.minute
            else -> return
        }

        val label = when (alarm) {
            is SimpleAlarm -> alarm.label
            is MathAlarm -> alarm.label
            is OrientationAlarm -> alarm.label
            is LocationAlarm -> alarm.label
            else -> "Будильник"
        }

        val soundUri = when (alarm) {
            is SimpleAlarm -> alarm.soundUri
            is MathAlarm -> alarm.soundUri
            is OrientationAlarm -> alarm.soundUri
            is LocationAlarm -> alarm.soundUri
            else -> ""
        }

        val ringMode = when (alarm) {
            is SimpleAlarm -> alarm.ringMode
            is MathAlarm -> alarm.ringMode
            is OrientationAlarm -> alarm.ringMode
            is LocationAlarm -> alarm.ringMode
            else -> 0
        }


        cancelAlarm(context, id)

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarm_id", id)
            putExtra("label", label)
            putExtra("type", type)
            putExtra("sound_uri", soundUri)
            putExtra("ring_mode", ringMode)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            getRequestCode(id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
        Log.d(TAG, "Будильник запланирован: $type id=$id ${hour}:${minute}")
    }

    private fun cancelAlarm(context: Context, alarmId: Int) {
        if (alarmId == 0) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            getRequestCode(alarmId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        Log.d(TAG, "Будильник отменён id=$alarmId")
    }


    fun cancelAlarm(context: Context, alarm: SimpleAlarm) {
        cancelAlarm(context, alarm.id)
    }

    fun cancelAlarm(context: Context, alarm: MathAlarm) {
        cancelAlarm(context, alarm.id)
    }

    fun cancelAlarm(context: Context, alarm: OrientationAlarm) {
        cancelAlarm(context, alarm.id)
    }

    fun cancelAlarm(context: Context, alarm: LocationAlarm) {
        cancelAlarm(context, alarm.id)
    }

    private fun requestExactAlarmPermission(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)            }
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                Log.e(TAG, "Не удалось открыть настройки", e)
            }
        }
    }
}