package com.example.myapplication

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "simple_alarms")
data class SimpleAlarm(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
    val label: String = "Будильник",
    val soundUri: String = "",  // URI выбранного рингтона (пусто = стандартный)
    val vibrate: Boolean = true  // по умолчанию вибрация включена
)