package com.example.myapplication.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "simple_alarms")
data class SimpleAlarm(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
    val label: String = "Будильник",
    val soundUri: String = "",
    val ringMode: Int = 0

)