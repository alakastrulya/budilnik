package com.example.myapplication.ring

import android.Manifest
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
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlarmRingActivity : ComponentActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    @RequiresPermission(Manifest.permission.VIBRATE)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val label = intent.getStringExtra("label") ?: "Будильник"
        val soundUriStr = intent.getStringExtra("sound_uri") ?: ""


        val ringMode = intent.getIntExtra("ring_mode", 0)
        Log.d("AlarmRing", "Будильник сработал! ringMode = $ringMode (0=звук+вибро, 1=только звук, 2=только вибро)")

        val playSound   = ringMode != 2
        val playVibrate = ringMode != 1

        if (playSound) {
            mediaPlayer = MediaPlayer().apply {
                try {
                    val uri = if (soundUriStr.isNotEmpty()) {
                        Uri.parse(soundUriStr)
                    } else {
                        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    }

                    // Попытка установить источник
                    setDataSource(this@AlarmRingActivity, uri)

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
                    Log.d("AlarmRing", "Звук успешно запущен: $uri")
                } catch (e: Exception) {
                    Log.e("AlarmRing", "Не удалось проиграть выбранный звук, используем системный", e)
                    reset()
                    val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    setDataSource(this@AlarmRingActivity, defaultUri)
                    prepare()
                    start()
                }
            }
        }
        // === ВИБРАЦИЯ ===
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

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Box(
                    modifier = Modifier.Companion
                        .fillMaxSize()
                        .background(Color.Companion.Black),
                    contentAlignment = Alignment.Companion.Center
                ) {
                    Column(horizontalAlignment = Alignment.Companion.CenterHorizontally) {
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
                            fontWeight = FontWeight.Companion.Light,
                            color = Color.Companion.White
                        )

                        Spacer(modifier = Modifier.Companion.height(16.dp))

                        Text(
                            text = label,
                            fontSize = 32.sp,
                            color = Color.Companion.White
                        )

                        Spacer(modifier = Modifier.Companion.height(100.dp))

                        Button(
                            onClick = {
                                mediaPlayer?.stop()
                                mediaPlayer?.release()
                                mediaPlayer = null

                                vibrator?.cancel()
                                vibrator = null

                                finish()
                            },
                            modifier = Modifier.Companion.size(120.dp),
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
        mediaPlayer?.apply {
            if (isPlaying) stop()
            release()
        }
        mediaPlayer = null
        vibrator?.cancel()
    }

    private fun getCurrentTime(): String {
        val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
        return formatter.format(Date())
    }
}