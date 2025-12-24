package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditOrientationAlarmScreen(
    navController: NavController,
    alarmId: Int? = null
) {
    val context = LocalContext.current
    val database = context.appDatabase()
    val viewModel: OrientationAlarmViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return OrientationAlarmViewModel(database.orientationAlarmDao()) as T
            }
        }
    )

    var hour by remember { mutableStateOf(7) }
    var minute by remember { mutableStateOf(0) }
    var label by remember { mutableStateOf("Будильник") }

    LaunchedEffect(alarmId) {
        if (alarmId != null && alarmId != 0) {
            val allAlarms = database.orientationAlarmDao().getAllAlarms().first()
            allAlarms.find { it.id == alarmId }?.let {
                hour = it.hour
                minute = it.minute
                label = it.label
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (alarmId == null || alarmId == 0) "Новый будильник" else "Редактировать") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.Close, contentDescription = "Отмена")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        val newAlarm = OrientationAlarm(
                            id = alarmId ?: 0,
                            hour = hour,
                            minute = minute,
                            label = label,
                            enabled = true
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
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.Black),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(50.dp))

            Box(
                modifier = Modifier
                    .height(200.dp)
                    .width(360.dp)
            ) {
                NumberPicker(value = hour, onValueChange = { hour = it }, range = 0..23, modifier = Modifier.align(Alignment.CenterStart).width(160.dp))
                NumberPicker(value = minute, onValueChange = { minute = it }, range = 0..59, modifier = Modifier.align(Alignment.CenterEnd).width(160.dp))
                Text(
                    text = ":",
                    fontSize = 60.sp,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-60).dp)
                )
            }

            Spacer(modifier = Modifier.height(50.dp))

            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Название") },
                textStyle = LocalTextStyle.current.copy(color = Color.White),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .background(Color.Transparent)
            )
        }
    }
}