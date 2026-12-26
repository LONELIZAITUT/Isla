package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.local.IslandPreferences
import com.example.data.repository.IslandRepository
import com.example.system.DeviceController

class IslaDinamicaApp : Application() {
    lateinit var database: AppDatabase
        private set

    lateinit var preferences: IslandPreferences
        private set

    lateinit var repository: IslandRepository
        private set

    lateinit var deviceController: DeviceController
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        preferences = IslandPreferences(this)
        repository = IslandRepository(database, preferences)
        deviceController = DeviceController(this)
    }
}
