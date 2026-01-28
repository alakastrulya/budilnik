package com.example.myapplication.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.entity.MathAlarm
import kotlinx.coroutines.flow.Flow

@Dao
interface MathAlarmDao {
    @Query("SELECT * FROM math_alarms ORDER BY hour, minute")
    fun getAllAlarms(): Flow<List<MathAlarm>>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insert(alarm: MathAlarm)

    @Delete
    suspend fun delete(alarm: MathAlarm)

    @Query("SELECT * FROM math_alarms")
    fun getAllAlarmsBlocking(): List<MathAlarm>
}