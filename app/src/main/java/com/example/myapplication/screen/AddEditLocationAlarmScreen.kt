package com.example.myapplication.screen

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.myapplication.database.appDatabase
import com.example.myapplication.entity.LocationAlarm
import com.example.myapplication.viewmodel.LocationAlarmViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch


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

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var label by remember { mutableStateOf("Будильник") }
    var latitude by remember { mutableStateOf("55.7558") }
    var longitude by remember { mutableStateOf("37.6173") }
    var radius by remember { mutableStateOf("100") }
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


    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        val backgroundGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            permissions[Manifest.permission.ACCESS_BACKGROUND_LOCATION] ?: false
        } else true

        if (!fineGranted || !coarseGranted || !backgroundGranted) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    "Для работы геобудильника нужны разрешения на локацию (включая 'Всегда')!",
                    duration = SnackbarDuration.Long
                )
            }
        }
    }


    LaunchedEffect(Unit) {
        val perms = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            perms.add(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        }
        locationPermissionLauncher.launch(perms.toTypedArray())
    }


    val hasLocationPermissions = remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                    (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED
                    } else true)
        )
    }


    LaunchedEffect(alarmId) {
        if (alarmId != null && alarmId != 0) {
            val allAlarms = database.locationAlarmDao().getAllAlarms().first()
            allAlarms.find { it.id == alarmId }?.let { alarm ->
                label = alarm.label
                latitude = alarm.latitude.toString()
                longitude = alarm.longitude.toString()
                radius = alarm.radius.toString()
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
                title = { Text(if (alarmId == null || alarmId == 0) "Новый геобудильник" else "Редактировать") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.Close, contentDescription = "Отмена")
                    }
                },
                actions = {
                    TextButton(onClick = {

                        val fineOk = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        val coarseOk = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        val backgroundOk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED
                        } else true

                        if (!fineOk || !coarseOk || !backgroundOk) {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Нельзя сохранить: дайте разрешения на локацию (включая 'Разрешить всегда')",
                                    duration = SnackbarDuration.Long
                                )
                            }
                            return@TextButton
                        }

                        val lat = latitude.toDoubleOrNull() ?: 0.0
                        val lon = longitude.toDoubleOrNull() ?: 0.0
                        val rad = radius.toFloatOrNull() ?: 100f

                        val newAlarm = LocationAlarm(
                            id = alarmId ?: 0,
                            label = label,
                            enabled = true,
                            latitude = lat,
                            longitude = lon,
                            radius = rad,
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
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.Black),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = "Будильник сработает при прибытии в заданное место",
                    color = Color.White,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )

                Spacer(modifier = Modifier.height(50.dp))

                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Название") },
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    modifier = Modifier.fillMaxWidth(0.88f).background(Color.Transparent)
                )

                Spacer(modifier = Modifier.height(40.dp))

                Text("Координаты места", color = Color.White, fontSize = 20.sp)

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = latitude,
                    onValueChange = { latitude = it },
                    label = { Text("Широта (latitude)") },
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    modifier = Modifier.fillMaxWidth(0.88f).background(Color.Transparent)
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = longitude,
                    onValueChange = { longitude = it },
                    label = { Text("Долгота (longitude)") },
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    modifier = Modifier.fillMaxWidth(0.88f).background(Color.Transparent)
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = radius,
                    onValueChange = { if (it.isEmpty() || it.all { char -> char.isDigit() }) radius = it },
                    label = { Text("Радиус (метры)") },
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    modifier = Modifier.fillMaxWidth(0.88f).background(Color.Transparent)
                )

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