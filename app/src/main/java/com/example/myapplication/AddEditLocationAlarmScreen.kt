package com.example.myapplication

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditLocationAlarmScreen(
    navController: NavController,
    alarmId: Int? = null
) {
    val context = LocalContext.current
    val database = context.appDatabase()
    val viewModel: LocationAlarmViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return LocationAlarmViewModel(database.locationAlarmDao()) as T
            }
        }
    )

    var label by remember { mutableStateOf("Будильник") }
    var latitude by remember { mutableStateOf("55.7558") }  // Москва по умолчанию
    var longitude by remember { mutableStateOf("37.6173") }
    var radius by remember { mutableStateOf("100") }

    // Запрос разрешений на локацию при открытии экрана
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.all { it.value }
        if (!allGranted) {
            // Можно показать Snackbar или Toast
            // Например: Snackbar("Разрешения на локацию обязательны для работы будильника")
        }
    }

    LaunchedEffect(Unit) {
        locationPermissionLauncher.launch(
            arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION,
                android.Manifest.permission.ACCESS_BACKGROUND_LOCATION,
                android.Manifest.permission.FOREGROUND_SERVICE
            )
        )
    }

    // Загрузка данных при редактировании
    LaunchedEffect(alarmId) {
        if (alarmId != null && alarmId != 0) {
            val allAlarms = database.locationAlarmDao().getAllAlarms().first()
            allAlarms.find { it.id == alarmId }?.let {
                label = it.label
                latitude = it.latitude.toString()
                longitude = it.longitude.toString()
                radius = it.radius.toString()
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
                        val lat = latitude.toDoubleOrNull() ?: 0.0
                        val lon = longitude.toDoubleOrNull() ?: 0.0
                        val rad = radius.toFloatOrNull() ?: 100f

                        if (lat == 0.0 || lon == 0.0) {
                            // Можно добавить проверку
                            return@TextButton
                        }

                        val newAlarm = LocationAlarm(
                            id = alarmId ?: 0,
                            label = label,
                            enabled = true,
                            latitude = lat,
                            longitude = lon,
                            radius = rad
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
            Spacer(modifier = Modifier.height(60.dp))

            Text(
                text = "Будильник сработает при прибытии в заданное место",
                color = Color.White,
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )

            Spacer(modifier = Modifier.height(60.dp))

            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Название") },
                textStyle = LocalTextStyle.current.copy(color = Color.White),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .background(Color.Transparent)
            )

            Spacer(modifier = Modifier.height(40.dp))

            Text("Координаты места", color = Color.White, fontSize = 20.sp)

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = latitude,
                onValueChange = { latitude = it },
                label = { Text("Широта (latitude)") },
                textStyle = LocalTextStyle.current.copy(color = Color.White),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .background(Color.Transparent)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = longitude,
                onValueChange = { longitude = it },
                label = { Text("Долгота (longitude)") },
                textStyle = LocalTextStyle.current.copy(color = Color.White),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .background(Color.Transparent)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = radius,
                onValueChange = { if (it.isEmpty() || it.all { char -> char.isDigit() }) radius = it },
                label = { Text("Радиус (метры)") },
                textStyle = LocalTextStyle.current.copy(color = Color.White),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .background(Color.Transparent)
            )

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}