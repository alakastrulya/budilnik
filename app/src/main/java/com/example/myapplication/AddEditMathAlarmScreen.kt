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

    LaunchedEffect(alarmId) {
        if (alarmId != null && alarmId != 0) {
            val allAlarms = database.mathAlarmDao().getAllAlarms().first()
            allAlarms.find { it.id == alarmId }?.let {
                hour = it.hour
                minute = it.minute
                label = it.label
                // difficulty = it.difficulty // если будешь сохранять в базу (пока не сохраняем)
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
                            difficulty = difficulty  // сохраняем сложность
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
            Spacer(modifier = Modifier.height(80.dp))

            Box(modifier = Modifier.height(200.dp).width(360.dp)) {
                NumberPicker(value = hour, onValueChange = { hour = it }, range = 0..23, modifier = Modifier.align(Alignment.CenterStart).width(160.dp))
                NumberPicker(value = minute, onValueChange = { minute = it }, range = 0..59, modifier = Modifier.align(Alignment.CenterEnd).width(160.dp))
                Text(":", fontSize = 60.sp, color = Color.White, modifier = Modifier.align(Alignment.Center).offset(y = (-60).dp))
            }

            Spacer(modifier = Modifier.height(60.dp))

            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Название") },
                textStyle = LocalTextStyle.current.copy(color = Color.White),
                modifier = Modifier.fillMaxWidth(0.8f).background(Color.Transparent)
            )

            Spacer(modifier = Modifier.height(40.dp))

            Text("Сложность", color = Color.White, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(16.dp))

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
                        disabledTextColor = Color.White.copy(alpha = 0.6f),
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent
                    ),
                    modifier = Modifier.menuAnchor().fillMaxWidth(0.8f)
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf("Лёгкая", "Средняя", "Сложная").forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = {
                            difficulty = option
                            expanded = false
                        })
                    }
                }
            }
        }
    }
}