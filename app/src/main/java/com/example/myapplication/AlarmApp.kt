package com.example.myapplication

import android.app.Application
import android.content.Context

class AlarmApp : Application() {

    lateinit var database: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        // Создаём базу один раз при старте приложения
        database = AppDatabase.getDatabase(this)
    }
}

// Вспомогательная функция для доступа из Composable
fun Context.appDatabase(): AppDatabase {
    return (this.applicationContext as AlarmApp).database
}