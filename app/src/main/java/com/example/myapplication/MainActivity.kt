package com.example.myapplication

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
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
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.myapplication.database.appDatabase
import com.example.myapplication.entity.SimpleAlarm
import com.example.myapplication.screen.AddEditAlarmScreen
import com.example.myapplication.screen.AddEditLocationAlarmScreen
import com.example.myapplication.screen.AddEditMathAlarmScreen
import com.example.myapplication.screen.AddEditOrientationAlarmScreen
import com.example.myapplication.screen.LocationAlarmListScreen
import com.example.myapplication.screen.MathAlarmListScreen
import com.example.myapplication.screen.OrientationAlarmListScreen
import com.example.myapplication.viewmodel.SimpleAlarmViewModel
import com.example.myapplication.widget.AlarmAppWidgetProvider
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        createNotificationChannel()
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                var showMainScreen by remember { mutableStateOf(false) }
                if (showMainScreen) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        enterTransition = {
                            fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.95f, animationSpec = tween(300))
                        },
                        exitTransition = {
                            fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 0.95f, animationSpec = tween(300))
                        },
                        popEnterTransition = {
                            fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.95f, animationSpec = tween(300))
                        },
                        popExitTransition = {
                            fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 0.95f, animationSpec = tween(300))
                        }) {
                        composable("home") { HomeScreen(navController) }
                        composable("simple") { AlarmListScreen(navController) }
                        composable("add_simple") { AddEditAlarmScreen(navController) }
                        composable("edit_simple/{alarmId}") { backStackEntry ->
                            val alarmId = backStackEntry.arguments?.getString("alarmId")?.toIntOrNull()
                            AddEditAlarmScreen(navController, alarmId)
                        }
                        composable("math") { MathAlarmListScreen(navController) }
                        composable("add_math") { AddEditMathAlarmScreen(navController) }
                        composable("edit_math/{alarmId}") { backStackEntry ->
                            val alarmId = backStackEntry.arguments?.getString("alarmId")?.toIntOrNull()
                            AddEditMathAlarmScreen(navController, alarmId)
                        }
                        composable("orientation") { OrientationAlarmListScreen(navController) }
                        composable("add_orientation") { AddEditOrientationAlarmScreen(navController) }
                        composable("edit_orientation/{alarmId}") { backStackEntry ->
                            val alarmId = backStackEntry.arguments?.getString("alarmId")?.toIntOrNull()
                            AddEditOrientationAlarmScreen(navController, alarmId)
                        }
                        composable("location") { LocationAlarmListScreen(navController) }
                        composable("add_location") { AddEditLocationAlarmScreen(navController) }
                        composable("edit_location/{alarmId}") { backStackEntry ->
                            val alarmId = backStackEntry.arguments?.getString("alarmId")?.toIntOrNull()
                            AddEditLocationAlarmScreen(navController, alarmId)
                        }
                    }
                }
                else {
                    SplashBellAnimation {
                        showMainScreen = true
                        AlarmAppWidgetProvider.updateAllWidgets(this@MainActivity)
                    }
                }
            }
            AlarmAppWidgetProvider.updateAllWidgets(this)}
    }
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "alarm_channel",
                "Будильники",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Канал для срабатывания будильников"
                setSound(null, null)
                enableVibration(false)
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }



    override fun onResume() {
        super.onResume()
        AlarmAppWidgetProvider.updateAllWidgets(this)
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Будильник", fontWeight = FontWeight.Bold, fontSize = 20.sp) }
            )
        },
        containerColor = Color.Black,
        contentColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.Black),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            AlarmTypeCard(
                title = "Обычный",
                description = "Простой будильник по времени",
                onClick = { navController.navigate("simple") }
            )

            AlarmTypeCard(
                title = "Математический",
                description = "Решите пример, чтобы выключить",
                onClick = { navController.navigate("math") }
            )
            AlarmTypeCard(
                title = "По ориентации",
                description = "Сработает в горизонтальном положении",
                onClick = { navController.navigate("orientation") }            )

            AlarmTypeCard(
                title = "По геолокации",
                description = "Сработает в заданном месте",
                onClick = { navController.navigate("location") }            )
        }
    }
}

@Composable
fun AlarmTypeCard(title: String, description: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .height(100.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text(description, fontSize = 16.sp, color = Color(0xFFAAAAAA))
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFAAAAAA),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmListScreen(navController: NavController) {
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
                    IconButton(onClick = { navController.navigate("add_simple") }) {
                        Icon(Icons.Filled.Add, contentDescription = "Добавить будильник")
                    }
                }
            )
        },
        containerColor = Color.Black
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding)) {
            items(alarms, key = { it.id }) { alarm ->
                SimpleAlarmItem(
                    alarm = alarm,
                    isEditing = isEditing,
                    onToggle = { enabled ->
                        val updated = alarm.copy(enabled = enabled)
                        viewModel.updateAlarm(updated, context)
                    },
                    onDelete = { viewModel.deleteAlarm(alarm, context) },
                    onClick = {
                        if (!isEditing) {
                            navController.navigate("edit_simple/${alarm.id}")
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleAlarmItem(
    alarm: SimpleAlarm,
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
                IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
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
            Switch(checked = alarm.enabled, onCheckedChange = onToggle)
        },
        modifier = Modifier.clickable(enabled = !isEditing, onClick = onClick)
    )
    Divider(color = Color(0xFF333333))


}

@Composable
fun SplashBellAnimation(onAnimationEnd: () -> Unit) {
    var startMain by remember { mutableStateOf(false) }

    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.notification_bell))
    val progress by animateLottieCompositionAsState(
        composition,
        iterations = 1,
        isPlaying = true
    )

    LaunchedEffect(progress) {
        if (progress == 1f) {
            delay(500)
            startMain = true
            delay(600)
            onAnimationEnd()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {

        AnimatedVisibility(
            visible = !startMain,
            exit = fadeOut(animationSpec = tween(600)) + scaleOut(animationSpec = tween(600))
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LottieAnimation(
                    composition = composition,
                    progress = { progress },
                    modifier = Modifier.size(300.dp)
                )

                Text(
                    text = "Будильник",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 40.dp)
                )
            }
        }
    }
}
