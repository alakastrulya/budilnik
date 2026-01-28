package com.example.myapplication.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.example.myapplication.database.appDatabase
import com.example.myapplication.entity.OrientationAlarm
import com.example.myapplication.viewmodel.OrientationAlarmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrientationAlarmListScreen(navController: NavController) {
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

    val alarms by viewModel.alarms.collectAsState(initial = emptyList())
    var isEditing by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("По ориентации", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (isEditing) {
                        TextButton(onClick = { isEditing = false }) {
                            Text("Готово", color = Color(0xFF007AFF))
                        }
                    } else {
                        TextButton(onClick = { isEditing = true }) {
                            Text("Править", color = Color(0xFF007AFF))
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("add_orientation") }) {
                        Icon(Icons.Filled.Add, contentDescription = "Добавить")
                    }
                }
            )
        },
        containerColor = Color.Black,
        contentColor = Color.White
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(alarms) { alarm ->
                OrientationAlarmItem(
                    alarm = alarm,
                    isEditing = isEditing,
                    onToggle = { enabled ->
                        val updated = alarm.copy(enabled = enabled)
                        viewModel.updateAlarm(updated, context)
                    },
                    onDelete = { viewModel.deleteAlarm(alarm, context) },
                    onClick = {
                        if (!isEditing) navController.navigate("edit_orientation/${alarm.id}")
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrientationAlarmItem(
    alarm: OrientationAlarm,
    isEditing: Boolean,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = {
            Text(
                text = String.format("%02d:%02d", alarm.hour, alarm.minute),
                fontSize = 48.sp,
                fontWeight = FontWeight.Light,
                color = Color.White
            )
        },
        supportingContent = {
            Text(
                text = alarm.label,
                color = Color(0xFFAAAAAA)
            )
        },
        leadingContent = if (isEditing) {
            {
                IconButton(onClick = onDelete) {
                    Box(
                        modifier = Modifier.size(28.dp).background(Color.Red, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("–", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else null,
        trailingContent = {
            Switch(checked = alarm.enabled, onCheckedChange = onToggle)
        },
        modifier = Modifier.clickable(enabled = !isEditing, onClick = onClick)
    )
    Divider(color = Color(0xFF333333))
}