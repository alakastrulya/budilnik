package com.example.myapplication.screen

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.myapplication.database.appDatabase
import com.example.myapplication.entity.MathAlarm
import com.example.myapplication.viewmodel.MathAlarmViewModel
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMathAlarmScreen(
    navController: NavController,
    alarmId: Int? = null
) {
    val context = LocalContext.current
    val database = context.appDatabase()
    val viewModel: MathAlarmViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return MathAlarmViewModel(database.mathAlarmDao()) as T
            }
        }
    )

    var hour by remember { mutableStateOf(7) }
    var minute by remember { mutableStateOf(0) }
    var label by remember { mutableStateOf("Будильник") }
    var difficulty by remember { mutableStateOf("Средняя") }
    var soundUri by remember { mutableStateOf("") }
    var selectedSound by remember { mutableStateOf("Стандартный") }
    var ringMode by remember { mutableStateOf(0) }


    val ringtoneLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)?.let { uri ->
                val ringtone = RingtoneManager.getRingtone(context, uri)
                selectedSound = ringtone?.getTitle(context) ?: "Выбранный звук"
                soundUri = uri.toString()
            }
        }
    }


    LaunchedEffect(alarmId) {
        if (alarmId != null && alarmId != 0) {
            val allAlarms = database.mathAlarmDao().getAllAlarms().first()
            allAlarms.find { it.id == alarmId }?.let { alarm ->
                hour = alarm.hour
                minute = alarm.minute
                label = alarm.label
                difficulty = alarm.difficulty
                soundUri = alarm.soundUri
                ringMode = alarm.ringMode

                if (alarm.soundUri.isNotEmpty()) {
                    val uri = Uri.parse(alarm.soundUri)
                    val ringtone = RingtoneManager.getRingtone(context, uri)
                    selectedSound = ringtone?.getTitle(context) ?: "Выбранный звук"
                }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Математический будильник") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.Close, contentDescription = "Отмена")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        val newAlarm = MathAlarm(
                            id = alarmId ?: 0,
                            hour = hour,
                            minute = minute,
                            label = label,
                            enabled = true,
                            difficulty = difficulty,
                            soundUri = soundUri,
                            ringMode = ringMode
                        )
                        if (alarmId == null || alarmId == 0) {
                            viewModel.insertAlarm(newAlarm, context)
                        } else {
                            viewModel.updateAlarm(newAlarm, context)
                        }
                        navController.popBackStack()
                    }) {
                        Text("Сохранить", color = Color(0xFF007AFF))
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.Black),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(50.dp))

                Box(modifier = Modifier.height(200.dp).width(360.dp)) {
                    NumberPicker(
                        value = hour,
                        onValueChange = { hour = it },
                        range = 0..23,
                        modifier = Modifier.align(Alignment.CenterStart).width(160.dp)
                    )
                    NumberPicker(
                        value = minute,
                        onValueChange = { minute = it },
                        range = 0..59,
                        modifier = Modifier.align(Alignment.CenterEnd).width(160.dp)
                    )
                    Text(
                        text = ":",
                        fontSize = 60.sp,
                        color = Color.White,
                        modifier = Modifier.align(Alignment.Center).offset(y = (-60).dp)
                    )
                }

                Spacer(modifier = Modifier.height(50.dp))

                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Название") },
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    modifier = Modifier.fillMaxWidth(0.88f).background(Color.Transparent)
                )

                Spacer(modifier = Modifier.height(40.dp))

                Text("Сложность", color = Color.White, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(12.dp))

                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    TextField(
                        value = difficulty,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        colors = ExposedDropdownMenuDefaults.textFieldColors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier.menuAnchor().fillMaxWidth(0.88f)
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        listOf("Лёгкая", "Средняя", "Сложная").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option, color = Color.White) },
                                onClick = {
                                    difficulty = option
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))


                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .clickable {
                            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Выберите звук будильника")
                                putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, if (soundUri.isNotEmpty()) Uri.parse(soundUri) else null)
                            }
                            ringtoneLauncher.launch(intent)
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Звук", color = Color.White, fontSize = 18.sp)
                    Spacer(Modifier.weight(1f))
                    Text(selectedSound, color = Color(0xFFAAAAAA), fontSize = 16.sp)
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFFAAAAAA))
                }

                Spacer(modifier = Modifier.height(24.dp))


                Column(modifier = Modifier.fillMaxWidth(0.88f)) {
                    listOf(
                        "Звук + вибрация" to 0,
                        "Только звук" to 1,
                        "Только вибрация" to 2
                    ).forEach { (text, mode) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { ringMode = mode }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = ringMode == mode,
                                onClick = { ringMode = mode },
                                colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF007AFF))
                            )
                            Text(text, color = Color.White, fontSize = 18.sp, modifier = Modifier.padding(start = 16.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(120.dp))
            }
        }
    }
}