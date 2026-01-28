package com.example.myapplication.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.example.myapplication.widget.AlarmAppWidgetProvider
import com.example.myapplication.MainActivity
import com.example.myapplication.R
import com.example.myapplication.database.appDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class AlarmAppWidgetLargeProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateLargeWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateLargeWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, R.layout.alarm_app_widget_large)

        val openIntent = Intent(context, MainActivity::class.java)
        val openPending = PendingIntent.getActivity(
            context, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root_large, openPending)

        CoroutineScope(Dispatchers.IO).launch {
            val nextAlarm = findNextAlarm(context)
            withContext(Dispatchers.Main) {
                if (nextAlarm != null) {
                    views.setTextViewText(
                        R.id.widget_time_large,
                        String.format("%02d:%02d", nextAlarm.hour, nextAlarm.minute)
                    )
                    views.setTextViewText(
                        R.id.widget_label_large,
                        "${nextAlarm.label} • ${nextAlarm.typeDisplay}"
                    )
                    views.setViewVisibility(R.id.widget_disable_button_large, View.VISIBLE)

                    val disableIntent = Intent(context, AlarmAppWidgetProvider::class.java).apply {
                        action = AlarmAppWidgetProvider.ACTION_DISABLE_ALARM
                        putExtra(AlarmAppWidgetProvider.EXTRA_ALARM_ID, nextAlarm.id)
                        putExtra(
                            AlarmAppWidgetProvider.Companion.EXTRA_ALARM_TYPE,
                            nextAlarm.internalType
                        )
                    }
                    val pending = PendingIntent.getBroadcast(
                        context, nextAlarm.id, disableIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    views.setOnClickPendingIntent(R.id.widget_disable_button_large, pending)
                } else {
                    views.setTextViewText(R.id.widget_time_large, "--:--")
                    views.setTextViewText(R.id.widget_label_large, "Нет активных будильников")
                    views.setViewVisibility(R.id.widget_disable_button_large, View.GONE)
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