package com.example.myapplication.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "location_alarms")
data class LocationAlarm(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val enabled: Boolean = true,
    val label: String = "Будильник",
    val latitude: Double,
    val longitude: Double,
    val radius: Float = 500f,
    val soundUri: String = "",
    val ringMode: Int = 0
)