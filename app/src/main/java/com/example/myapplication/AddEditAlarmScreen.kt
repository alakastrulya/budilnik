    package com.example.myapplication

    import android.content.Context
    import androidx.compose.foundation.background
    import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
    import androidx.compose.foundation.layout.*
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.foundation.lazy.rememberLazyListState
    import androidx.compose.foundation.text.selection.TextSelectionColors
    import androidx.compose.material.icons.Icons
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

        LaunchedEffect(alarmId) {
            if (alarmId != null && alarmId != 0) {
                val allAlarms = database.simpleAlarmDao().getAllAlarms().first()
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
                            val newAlarm = SimpleAlarm(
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

    @Composable
    fun NumberPicker(
        value: Int,
        onValueChange: (Int) -> Unit,
        range: IntRange,
        modifier: Modifier = Modifier
    ) {
        val listState = rememberLazyListState()
        val items = range.toList()

        // Синхронизация: при изменении value снаружи — скроллим к нему
        LaunchedEffect(value) {
            listState.animateScrollToItem(value - range.first)
        }

        // Обратная связь: когда пользователь скроллит — определяем новое значение и вызываем onValueChange
        val coroutineScope = rememberCoroutineScope()
        LaunchedEffect(listState) {
            snapshotFlow { listState.firstVisibleItemIndex }
                .collect { index ->
                    val newValue = items.getOrNull(index) ?: value
                    if (newValue != value) {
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
                items(items.size) { index ->
                    val number = items[index]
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

            // Градиенты сверху и снизу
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