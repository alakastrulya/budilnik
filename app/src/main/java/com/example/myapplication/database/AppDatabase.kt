package com.example.myapplication.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.myapplication.dao.LocationAlarmDao
import com.example.myapplication.dao.MathAlarmDao
import com.example.myapplication.dao.OrientationAlarmDao
import com.example.myapplication.dao.SimpleAlarmDao
import com.example.myapplication.entity.LocationAlarm
import com.example.myapplication.entity.MathAlarm
import com.example.myapplication.entity.OrientationAlarm
import com.example.myapplication.entity.SimpleAlarm

@Database(
    entities = [SimpleAlarm::class, MathAlarm::class, OrientationAlarm::class, LocationAlarm::class],
    version = 10,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun simpleAlarmDao(): SimpleAlarmDao
    abstract fun mathAlarmDao(): MathAlarmDao
    abstract fun orientationAlarmDao(): OrientationAlarmDao
    abstract fun locationAlarmDao(): LocationAlarmDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "alarm_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}