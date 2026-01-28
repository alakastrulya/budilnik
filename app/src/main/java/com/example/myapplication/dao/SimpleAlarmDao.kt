package com.example.myapplication.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.entity.SimpleAlarm
import kotlinx.coroutines.flow.Flow

@Dao
interface SimpleAlarmDao {
    @Query("SELECT * FROM simple_alarms ORDER BY hour, minute")
    fun getAllAlarms(): Flow<List<SimpleAlarm>>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insert(alarm: SimpleAlarm)

    @Delete
    suspend fun delete(alarm: SimpleAlarm)

    @Query("SELECT * FROM simple_alarms")
    fun getAllAlarmsBlocking(): List<SimpleAlarm>
}