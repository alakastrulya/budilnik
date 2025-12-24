package com.example.myapplication

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context

@Database(
    entities = [SimpleAlarm::class, MathAlarm::class, OrientationAlarm::class],
    version = 4,  // ← увеличь до 4 (или 5, если было 3)
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun simpleAlarmDao(): SimpleAlarmDao
    abstract fun mathAlarmDao(): MathAlarmDao
    abstract fun orientationAlarmDao(): OrientationAlarmDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "alarm_database"
                )
                    .fallbackToDestructiveMigration()  // ← ЭТО ВАЖНО! Очистит базу и создаст новую
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}