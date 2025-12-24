package com.example.myapplication

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Временно используем стандартную MaterialTheme (тёмная, как в iOS Clock)
            MaterialTheme(colorScheme = darkColorScheme()) {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "main") {
                    composable("main") { AlarmListScreen(navController) }
                    composable("add") { AddEditAlarmScreen(navController) }
                    composable("edit/{alarmId}") { backStackEntry ->
                        val alarmId = backStackEntry.arguments?.getString("alarmId")?.toIntOrNull()
                        AddEditAlarmScreen(navController, alarmId)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmListScreen(navController: NavController) {
    val context = LocalContext.current
    val database = context.appDatabase()
    val viewModel: AlarmViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return AlarmViewModel(database.alarmDao()) as T
            }
        }
    )

    val alarms by viewModel.alarms.collectAsState(initial = emptyList())
    var isEditing by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Будильники", fontWeight = FontWeight.Bold) },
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
                    IconButton(onClick = { navController.navigate("add") }) {
                        Icon(Icons.Filled.Add, contentDescription = "Добавить будильник")
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding)) {
            items(alarms, key = { it.id }) { alarm ->
                AlarmItem(
                    alarm = alarm,
                    isEditing = isEditing,
                    onToggle = { enabled ->
                        val updated = alarm.copy(enabled = enabled)
                        viewModel.updateAlarm(updated, context)
                    },
                    onDelete = {
                        viewModel.deleteAlarm(alarm, context)
                    },
                    onClick = {
                        if (!isEditing) {
                            navController.navigate("edit/${alarm.id}")
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmItem(
    alarm: Alarm,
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
                color = MaterialTheme.colorScheme.onBackground
            )
        },
        supportingContent = {
            Text(
                text = alarm.label,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        },
        leadingContent = if (isEditing) {
            {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(Color.Red, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("–", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else null,
        trailingContent = {
            Switch(
                checked = alarm.enabled,
                onCheckedChange = onToggle
            )
        },
        modifier = Modifier.clickable(enabled = !isEditing, onClick = onClick)
    )
    Divider()
}