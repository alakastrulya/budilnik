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
import com.example.myapplication.entity.LocationAlarm
import com.example.myapplication.viewmodel.LocationAlarmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationAlarmListScreen(navController: NavController) {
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

    val alarms by viewModel.alarms.collectAsState(initial = emptyList())
    var isEditing by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("По геолокации", fontWeight = FontWeight.Bold) },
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
                    IconButton(onClick = { navController.navigate("add_location") }) {
                        Icon(Icons.Filled.Add, contentDescription = "Добавить")
                    }
                }
            )
        },
        containerColor = Color.Black
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(alarms) { alarm ->
                LocationAlarmItem(
                    alarm = alarm,
                    isEditing = isEditing,
                    onToggle = { enabled ->
                        val updated = alarm.copy(enabled = enabled)
                        viewModel.updateAlarm(updated, context)
                    },
                    onDelete = { viewModel.deleteAlarm(alarm, context) },
                    onClick = {
                        if (!isEditing) navController.navigate("edit_location/${alarm.id}")
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationAlarmItem(
    alarm: LocationAlarm,
    isEditing: Boolean,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = {
            Text(
                text = alarm.label,
                fontSize = 32.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        },
        supportingContent = {
            Column {
                Text(
                    text = "Место: ${alarm.latitude}, ${alarm.longitude}",
                    fontSize = 16.sp,
                    color = Color(0xFFAAAAAA)
                )
                Text(
                    text = "Радиус: ${alarm.radius.toInt()} м",
                    fontSize = 14.sp,
                    color = Color(0xFF666666)
                )
            }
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