package com.example.myapplication.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myapplication.ring.AlarmRingActivity
import com.example.myapplication.ring.MathAlarmRingActivity
import com.example.myapplication.ring.OrientationAlarmRingActivity

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra("alarm_id", -1)
        val label = intent.getStringExtra("label") ?: "Будильник"
        val type = intent.getStringExtra("type") ?: "simple"

        val soundUri = intent.getStringExtra("sound_uri") ?: ""
        val ringMode = intent.getIntExtra("ring_mode", 0)

        val ringIntent = when (type) {
            "math" -> Intent(context, MathAlarmRingActivity::class.java)
            "orientation" -> Intent(context, OrientationAlarmRingActivity::class.java)
            else -> Intent(context, AlarmRingActivity::class.java)
        }.apply {
            putExtra("alarm_id", alarmId)
            putExtra("label", label)
            putExtra("sound_uri", soundUri)
            putExtra("ring_mode", ringMode)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        context.startActivity(ringIntent)
    }
}

@Composable
fun RingModeSelector(ringMode: Int, onChange: (Int) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Режим звука", color = Color.White)

        Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.Center) {
            listOf(
                0 to "Звук + Вибрация",
                1 to "Только звук",
                2 to "Только вибрация"
            ).forEach { (value, title) ->
                Button(
                    onClick = { onChange(value) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (ringMode == value) Color(0xFF007AFF) else Color.DarkGray
                    ),
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Text(title)
                }
            }
        }
    }
}
