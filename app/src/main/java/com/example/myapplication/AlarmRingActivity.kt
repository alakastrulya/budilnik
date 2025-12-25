package com.example.myapplication

import android.Manifest
import android.content.Context
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

class AlarmRingActivity : ComponentActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    @RequiresPermission(Manifest.permission.VIBRATE)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val label = intent.getStringExtra("label") ?: "Будильник"
        val soundUriStr = intent.getStringExtra("sound_uri") ?: ""
        val vibrate = intent.getBooleanExtra("vibrate", true)

        // Создаём MediaPlayer
        mediaPlayer = MediaPlayer()
        var ringtonePlayed = false

        try {
            if (soundUriStr.isNotEmpty()) {
                mediaPlayer?.setDataSource(this, Uri.parse(soundUriStr))
                mediaPlayer?.prepare()
                mediaPlayer?.isLooping = true
                mediaPlayer?.start()
                ringtonePlayed = true
            }
        } catch (e: Exception) {
            Log.e("AlarmRing", "Не удалось загрузить выбранный звук", e)
        }

        if (!ringtonePlayed) {
            try {
                val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                mediaPlayer?.reset()
                mediaPlayer?.setDataSource(this, defaultUri)
                mediaPlayer?.prepare()
                mediaPlayer?.isLooping = true
                mediaPlayer?.start()
                ringtonePlayed = true
            } catch (e: Exception) {
                Log.e("AlarmRing", "Не удалось загрузить системный звук", e)
            }
        }

        // Вибрация
        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (vibrate && vibrator?.hasVibrator() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val pattern = VibrationEffect.createWaveform(longArrayOf(1000, 500), 0)
                vibrator?.vibrate(pattern)
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(longArrayOf(1000, 500), 0)
            }
        }

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val currentTime = remember { mutableStateOf(getCurrentTime()) }

                        LaunchedEffect(Unit) {
                            while (true) {
                                delay(1000)
                                currentTime.value = getCurrentTime()
                            }
                        }

                        Text(
                            text = currentTime.value,
                            fontSize = 80.sp,
                            fontWeight = FontWeight.Light,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = label,
                            fontSize = 32.sp,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(100.dp))

                        Button(
                            onClick = {
                                // ОСТАНАВЛИВАЕМ ВСЁ!
                                mediaPlayer?.stop()
                                mediaPlayer?.release()
                                mediaPlayer = null

                                vibrator?.cancel()
                                vibrator = null

                                finish()
                            },
                            modifier = Modifier.size(120.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333))
                        ) {
                            Text("Стоп", fontSize = 24.sp)
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Дополнительная защита — на случай, если активити убьют
        mediaPlayer?.stop()
        mediaPlayer?.release()
        vibrator?.cancel()
    }

    private fun getCurrentTime(): String {
        val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
        return formatter.format(Date())
    }
}