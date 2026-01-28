package com.example.myapplication.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.example.myapplication.widget.AlarmAppWidgetSmallProvider
import com.example.myapplication.scheduler.AlarmScheduler
import com.example.myapplication.MainActivity
import com.example.myapplication.R
import com.example.myapplication.database.appDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class AlarmAppWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_DISABLE_ALARM = "com.example.myapplication.ACTION_DISABLE_ALARM"
        const val EXTRA_ALARM_ID = "extra_alarm_id"
        const val EXTRA_ALARM_TYPE = "extra_alarm_type"

        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, AlarmAppWidgetProvider::class.java)
            val allWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
            val mainIds = appWidgetManager.getAppWidgetIds(
                ComponentName(
                    context,
                    AlarmAppWidgetProvider::class.java
                )
            )
            val smallIds = appWidgetManager.getAppWidgetIds(
                ComponentName(
                    context,
                    AlarmAppWidgetSmallProvider::class.java
                )
            )
            val largeIds = appWidgetManager.getAppWidgetIds(
                ComponentName(
                    context,
                    AlarmAppWidgetLargeProvider::class.java
                )
            )

            if (largeIds.isNotEmpty()) {
                val intentLarge = Intent(context, AlarmAppWidgetLargeProvider::class.java)
                intentLarge.action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                intentLarge.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, largeIds)
                context.sendBroadcast(intentLarge)
            }
            if (smallIds.isNotEmpty()) {
                val intentSmall = Intent(context, AlarmAppWidgetSmallProvider::class.java)
                intentSmall.action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                intentSmall.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, smallIds)
                context.sendBroadcast(intentSmall)
            }

            if (mainIds.isNotEmpty()) {
                val intent = Intent(context, AlarmAppWidgetProvider::class.java)
                intent.action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, mainIds)
                context.sendBroadcast(intent)
            }

            val updateIntent = Intent(context, AlarmAppWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, allWidgetIds)
            }
            context.sendBroadcast(updateIntent)
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (ACTION_DISABLE_ALARM == intent.action) {
            val alarmId = intent.getIntExtra(EXTRA_ALARM_ID, -1)
            val alarmType = intent.getStringExtra(EXTRA_ALARM_TYPE) ?: return

            if (alarmId != -1) {
                CoroutineScope(Dispatchers.IO).launch {
                    val database = context.appDatabase()
                    when (alarmType) {
                        "simple" -> {
                            val dao = database.simpleAlarmDao()
                            val alarm = dao.getAllAlarmsBlocking().find { it.id == alarmId }
                            if (alarm != null) {
                                dao.insert(alarm.copy(enabled = false))
                                AlarmScheduler.cancelAlarm(context, alarm)
                            }
                        }
                        "math" -> {
                            val dao = database.mathAlarmDao()
                            val alarm = dao.getAllAlarmsBlocking().find { it.id == alarmId }
                            if (alarm != null) {
                                dao.insert(alarm.copy(enabled = false))
                                AlarmScheduler.cancelAlarm(context, alarm)
                            }
                        }
                        "orientation" -> {
                            val dao = database.orientationAlarmDao()
                            val alarm = dao.getAllAlarmsBlocking().find { it.id == alarmId }
                            if (alarm != null) {
                                dao.insert(alarm.copy(enabled = false))
                                AlarmScheduler.cancelAlarm(context, alarm)
                            }
                        }
                    }
                    withContext(Dispatchers.Main) {
                        updateAllWidgets(context)
                    }
                }
            }
        }
    }

    private fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, R.layout.alarm_app_widget)

        val openAppIntent = Intent(context, MainActivity::class.java)
        val openPendingIntent = PendingIntent.getActivity(
            context, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, openPendingIntent)

        CoroutineScope(Dispatchers.IO).launch {
            val nextAlarm = findNextAlarm(context)
            withContext(Dispatchers.Main) {
                if (nextAlarm != null) {
                    views.setTextViewText(
                        R.id.widget_time,
                        String.format("%02d:%02d", nextAlarm.hour, nextAlarm.minute)
                    )
                    views.setTextViewText(
                        R.id.widget_label,
                        "${nextAlarm.label} • ${nextAlarm.typeDisplay}"
                    )
                    views.setViewVisibility(R.id.widget_disable_button, View.VISIBLE)

                    val disableIntent = Intent(context, AlarmAppWidgetProvider::class.java).apply {
                        action = AlarmAppWidgetProvider.ACTION_DISABLE_ALARM
                        putExtra(AlarmAppWidgetProvider.EXTRA_ALARM_ID, nextAlarm.id)
                        putExtra(EXTRA_ALARM_TYPE, nextAlarm.internalType)
                    }
                    val pendingIntent = PendingIntent.getBroadcast(
                        context, nextAlarm.id, disableIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    views.setOnClickPendingIntent(R.id.widget_disable_button, pendingIntent)
                } else {
                    views.setTextViewText(R.id.widget_time, "--:--")
                    views.setTextViewText(R.id.widget_label, "Нет активных будильников")
                    views.setViewVisibility(R.id.widget_disable_button, View.GONE)
                }

                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }

    private suspend fun findNextAlarm(context: Context): NextAlarmInfo? =
        withContext(Dispatchers.IO) {
            val database = context.appDatabase()
            val now = Calendar.getInstance()
            val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

            val candidates = mutableListOf<NextAlarmInfo>()


            database.simpleAlarmDao().getAllAlarmsBlocking()
                .filter { it.enabled }
                .forEach {
                    val minutes = it.hour * 60 + it.minute
                    val offset = if (minutes <= currentMinutes) 1440 else 0
                    candidates.add(
                        NextAlarmInfo(
                            id = it.id,
                            hour = it.hour,
                            minute = it.minute,
                            label = it.label,
                            typeDisplay = "Обычный",
                            internalType = "simple",
                            totalMinutes = minutes + offset
                        )
                    )
                }


            database.mathAlarmDao().getAllAlarmsBlocking()
                .filter { it.enabled }
                .forEach {
                    val minutes = it.hour * 60 + it.minute
                    val offset = if (minutes <= currentMinutes) 1440 else 0
                    candidates.add(
                        NextAlarmInfo(
                            id = it.id,
                            hour = it.hour,
                            minute = it.minute,
                            label = it.label,
                            typeDisplay = "Математический",
                            internalType = "math",
                            totalMinutes = minutes + offset
                        )
                    )
                }


            database.orientationAlarmDao().getAllAlarmsBlocking()
                .filter { it.enabled }
                .forEach {
                    val minutes = it.hour * 60 + it.minute
                    val offset = if (minutes <= currentMinutes) 1440 else 0
                    candidates.add(
                        NextAlarmInfo(
                            id = it.id,
                            hour = it.hour,
                            minute = it.minute,
                            label = it.label,
                            typeDisplay = "По ориентации",
                            internalType = "orientation",
                            totalMinutes = minutes + offset
                        )
                    )
                }

            return@withContext candidates.minByOrNull { it.totalMinutes }
        }

    private data class NextAlarmInfo(
        val id: Int,
        val hour: Int,
        val minute: Int,
        val label: String,
        val typeDisplay: String,
        val internalType: String,
        val totalMinutes: Int
    )
}