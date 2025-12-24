package com.example.myapplication

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Будильники", fontWeight = FontWeight.Bold) },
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
                    onToggle = { enabled ->
                        val updated = alarm.copy(enabled = enabled)
                        viewModel.updateAlarm(updated, context)
                    },
                    onClick = { navController.navigate("edit/${alarm.id}") }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmItem(alarm: Alarm, onToggle: (Boolean) -> Unit, onClick: () -> Unit) {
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
        trailingContent = {
            Switch(
                checked = alarm.enabled,
                onCheckedChange = onToggle
            )
        },
        modifier = Modifier.clickable(onClick = onClick)
    )
    Divider() // В Material 3 это просто Divider(), а не HorizontalDivider
}