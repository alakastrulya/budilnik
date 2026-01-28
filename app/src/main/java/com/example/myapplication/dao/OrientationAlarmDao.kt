package com.example.myapplication.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.entity.OrientationAlarm
import kotlinx.coroutines.flow.Flow

@Dao
interface OrientationAlarmDao {
    @Query("SELECT * FROM orientation_alarms ORDER BY hour, minute")
    fun getAllAlarms(): Flow<List<OrientationAlarm>>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insert(alarm: OrientationAlarm)

    @Delete
    suspend fun delete(alarm: OrientationAlarm)

    @Query("SELECT * FROM orientation_alarms")
    fun getAllAlarmsBlocking(): List<OrientationAlarm>
}