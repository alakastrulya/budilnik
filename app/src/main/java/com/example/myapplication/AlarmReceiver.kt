package com.example.myapplication

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra("alarm_id", -1)
        val label = intent.getStringExtra("label") ?: "Будильник"
        val type = intent.getStringExtra("type") ?: "simple"

        val ringIntent = when (type) {
            "math" -> Intent(context, MathAlarmRingActivity::class.java)
            "orientation" -> Intent(context, OrientationAlarmRingActivity::class.java)
            else -> Intent(context, AlarmRingActivity::class.java)  // simple и любой другой
        }.apply {
            putExtra("alarm_id", alarmId)
            putExtra("label", label)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        context.startActivity(ringIntent)
    }
}