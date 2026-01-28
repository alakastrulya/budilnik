package com.example.myapplication.database

import android.app.Application
import android.content.Context

class AlarmApp : Application() {

    lateinit var database: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()

        database = AppDatabase.getDatabase(this)
    }
}


fun Context.appDatabase(): AppDatabase {
    return (this.applicationContext as AlarmApp).database
}