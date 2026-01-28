package com.example.myapplication.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.entity.LocationAlarm
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationAlarmDao {
    @Query("SELECT * FROM location_alarms ORDER BY label ASC")
    fun getAllAlarms(): Flow<List<LocationAlarm>>

    @Query("SELECT * FROM location_alarms")
    fun getAllAlarmsBlocking(): List<LocationAlarm>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insert(alarm: LocationAlarm)

    @Delete
    suspend fun delete(alarm: LocationAlarm)

}