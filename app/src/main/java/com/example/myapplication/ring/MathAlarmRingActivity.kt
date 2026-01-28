package com.example.myapplication.ring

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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class MathAlarmRingActivity : ComponentActivity() {

    var mediaPlayer: MediaPlayer? = null
    var vibrator: Vibrator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val label = intent.getStringExtra("label") ?: "Будильник"

        val soundUriStr = intent.getStringExtra("sound_uri") ?: ""
        val ringMode = intent.getIntExtra("ring_mode", 0)
        val playSound = ringMode != 2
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

                    setDataSource(this@MathAlarmRingActivity, uri)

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
                    setDataSource(this@MathAlarmRingActivity, defaultUri)
                    prepare()
                    start()
                }
            }
        }
        if (playVibrate) {
            vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(1000, 500), 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(longArrayOf(1000, 500), 0)
            }
        }


        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                MathRingScreen(label = label, onCorrectAnswer = { finish() })
            }
        }


    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.stop()
        mediaPlayer?.release()
        vibrator?.cancel()
        mediaPlayer = null
        vibrator = null
    }

}

@Composable
fun MathRingScreen(label: String, onCorrectAnswer: () -> Unit) {
    val a = remember { Random.nextInt(1, 20) }
    val b = remember { Random.nextInt(1, 20) }
    val operation = remember { listOf("+", "-", "×").random() }
    val correctAnswer = remember {
        when (operation) {
            "+" -> a + b
            "-" -> a - b
            "×" -> a * b
            else -> 0
        }
    }

    var userAnswer by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = getCurrentTime(),
                fontSize = 80.sp,
                fontWeight = FontWeight.Light,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = label, fontSize = 32.sp, color = Color.White)

            Spacer(modifier = Modifier.height(80.dp))

            Text(
                text = "$a $operation $b = ?",
                fontSize = 48.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(40.dp))

            OutlinedTextField(
                value = userAnswer,
                onValueChange = {
                    userAnswer = it.filter { char -> char.isDigit() || char == '-' }
                    showError = false
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                keyboardActions = KeyboardActions(onDone = {
                    checkAnswer(userAnswer, correctAnswer, onCorrectAnswer, { showError = true })
                }),
                isError = showError,
                supportingText = if (showError) { { Text("Неверно!", color = Color.Red) } } else null,
                textStyle = LocalTextStyle.current.copy(color = Color.White),  // ← белый текст
                modifier = Modifier
                    .width(200.dp)
                    .background(Color.Transparent)  // ← прозрачный фон
            )
            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    checkAnswer(userAnswer, correctAnswer, onCorrectAnswer, { showError = true })
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF))
            ) {
                Text("Проверить", fontSize = 20.sp)
            }
        }
    }
}

private fun checkAnswer(
    userInput: String,
    correct: Int,
    onCorrect: () -> Unit,
    onWrong: () -> Unit
) {
    val answer = userInput.toIntOrNull()
    if (answer == correct) {
        onCorrect()
    } else {
        onWrong()
    }
}

private fun getCurrentTime(): String {
    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    return formatter.format(Date())
}