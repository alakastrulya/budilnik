    package com.example.myapplication

    import android.app.Activity
    import android.content.Context
    import android.content.Intent
    import android.media.RingtoneManager
    import android.net.Uri
    import android.util.Log
    import androidx.activity.compose.rememberLauncherForActivityResult
    import androidx.activity.result.contract.ActivityResultContracts
    import androidx.compose.foundation.background
    import androidx.compose.foundation.clickable
    import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
    import androidx.compose.foundation.layout.*
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.foundation.lazy.rememberLazyListState
    import androidx.compose.foundation.text.selection.TextSelectionColors
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.filled.ChevronRight
    import androidx.compose.material.icons.filled.Close
    import androidx.compose.material3.*
    import androidx.compose.runtime.*
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.draw.scale
    import androidx.compose.ui.graphics.Brush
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
    import kotlinx.coroutines.launch

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun AddEditAlarmScreen(
        navController: NavController,
        alarmId: Int? = null
    ) {
        val context = LocalContext.current
        val database = context.appDatabase()
        val viewModel: SimpleAlarmViewModel = viewModel(
            factory = object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return SimpleAlarmViewModel(database.simpleAlarmDao()) as T
                }
            }
        )

        var hour by remember { mutableStateOf(7) }
        var minute by remember { mutableStateOf(0) }
        var label by remember { mutableStateOf("Будильник") }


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
                val allAlarms = database.simpleAlarmDao().getAllAlarms().first()
                allAlarms.find { it.id == alarmId }?.let { alarm ->
                    hour = alarm.hour
                    minute = alarm.minute
                    label = alarm.label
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
                    title = { Text(if (alarmId == null || alarmId == 0) "Новый будильник" else "Редактировать") },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Filled.Close, contentDescription = "Отмена")
                        }
                    },
                    actions = {
                        TextButton(onClick = {
                            Log.d("AlarmSave", "Сохраняем будильник id=${alarmId ?: 0}, ringMode=$ringMode, label=$label")
                            val newAlarm = SimpleAlarm(
                                id = alarmId ?: 0,
                                hour = hour,
                                minute = minute,
                                label = label,
                                enabled = true,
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
                contentPadding = PaddingValues(bottom = 40.dp) // отступ снизу
            ) {
                item {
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

                    Spacer(modifier = Modifier.height(40.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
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

                    Spacer(modifier = Modifier.height(30.dp))

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(modifier = Modifier.fillMaxWidth(0.8f)) {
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

                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }
    @Composable
    fun NumberPicker(
        value: Int,
        onValueChange: (Int) -> Unit,
        range: IntRange,
        modifier: Modifier = Modifier
    ) {
        val listState = rememberLazyListState()
        val infiniteItems = remember {

            generateSequence(range.last) { it - 1 }
                .take(range.count())
                .toList() +
                    (0..range.last * 3).toList()
        }

        LaunchedEffect(Unit) {
            val offset = range.count() + value
            listState.scrollToItem(offset)
        }


        LaunchedEffect(value) {
            val targetIndex = range.count() + value + range.count()
            listState.animateScrollToItem(targetIndex)
        }


        val coroutineScope = rememberCoroutineScope()
        LaunchedEffect(listState) {
            snapshotFlow { listState.firstVisibleItemIndex }
                .collect { index ->
                    val adjustedIndex = (index - range.count()) % range.count()
                    val newValue = if (adjustedIndex < 0) adjustedIndex + range.count() else adjustedIndex
                    if (newValue in range && newValue != value) {
                        onValueChange(newValue)
                    }
                }
        }

        Box(modifier = modifier.height(200.dp)) {
            LazyColumn(
                state = listState,
                flingBehavior = rememberSnapFlingBehavior(lazyListState = listState),
                modifier = Modifier.fillMaxSize()
            ) {
                items(infiniteItems.size) { index ->
                    val number = infiniteItems[index] % range.count()
                    Text(
                        text = String.format("%02d", number),
                        fontSize = 48.sp,
                        color = if (number == value) Color.White else Color.Gray,
                        fontWeight = if (number == value) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }


            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(Brush.verticalGradient(listOf(Color.Black, Color.Transparent)))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
            )
        }
    }