package com.example.myapplication.ring

import android.annotation.SuppressLint
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.database.appDatabase
import com.example.myapplication.entity.LocationAlarm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocationAlarmRingActivity : ComponentActivity() {
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    @SuppressLint("MissingPermission")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        val alarmId = intent.getIntExtra("alarm_id", -1)
        if (alarmId == -1) {
            finish()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val database = appDatabase()
            val alarm = try {
                database.locationAlarmDao().getAllAlarmsBlocking().find { it.id == alarmId }
            } catch (e: Exception) {
                Log.e("LocationAlarmRing", "Ошибка чтения базы", e)
                null
            }

            if (alarm == null) {
                withContext(Dispatchers.Main) { finish() }
                return@launch
            }

            withContext(Dispatchers.Main) {
                playAlarm(alarm)
                setupUi(alarm.label)
            }
        }
    }

    private fun setupUi(label: String) {
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Box(
                    modifier = Modifier.Companion
                        .fillMaxSize()
                        .background(Color.Companion.Black),
                    contentAlignment = Alignment.Companion.Center
                ) {
                    Column(horizontalAlignment = Alignment.Companion.CenterHorizontally) {
                        Text(
                            text = getCurrentTime(),
                            fontSize = 80.sp,
                            fontWeight = FontWeight.Companion.Light,
                            color = Color.Companion.White
                        )
                        Spacer(modifier = Modifier.Companion.height(16.dp))
                        Text(
                            "Вы прибыли в заданное место!",
                            fontSize = 32.sp,
                            color = Color.Companion.White
                        )
                        Spacer(modifier = Modifier.Companion.height(20.dp))
                        Text(label, fontSize = 24.sp, color = Color.Companion.White)
                        Spacer(modifier = Modifier.Companion.height(80.dp))
                        Button(
                            onClick = { stopAndFinish() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF))
                        ) {
                            Text("Стоп", fontSize = 24.sp)
                        }
                    }
                }
            }
        }
    }

    private fun playAlarm(alarm: LocationAlarm) {
        val playSound = alarm.ringMode != 2
        val playVibrate = alarm.ringMode != 1

        if (playSound) {
            mediaPlayer = MediaPlayer().apply {
                try {
                    val uri = if (alarm.soundUri.isNotEmpty()) {
                        Uri.parse(alarm.soundUri)
                    } else {
                        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    }
                    setDataSource(this@LocationAlarmRingActivity, uri)
                    isLooping = true
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ALARM)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        setAudioStreamType(AudioManager.STREAM_ALARM)
                    }
                    prepare()
                    start()
                    Log.d("LocationAlarmRing", "Звук запущен: $uri")
                } catch (e: Exception) {
                    Log.e("LocationAlarmRing", "Не удалось запустить звук", e)
                    reset()
                    val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    setDataSource(this@LocationAlarmRingActivity, defaultUri)
                    prepare()
                    start()
                }
            }
        }

        if (playVibrate) {
            vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val pattern = VibrationEffect.createWaveform(longArrayOf(1000, 500), 0)
                    vibrator?.vibrate(pattern)
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(longArrayOf(1000, 500), 0)
                }
            }
        }
    }

    private fun stopAndFinish() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        vibrator?.cancel()
        vibrator = null
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAndFinish()
    }

    private fun getCurrentTime(): String {
        val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
        return formatter.format(Date())
    }
}