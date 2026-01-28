package com.example.myapplication.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "math_alarms")
data class MathAlarm(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
    val label: String = "Будильник",
    val difficulty: String = "Средняя",  // Лёгкая, Средняя, Сложная
    val soundUri: String = "",
    val ringMode: Int = 0
)