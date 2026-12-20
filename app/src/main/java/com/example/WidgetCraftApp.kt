package com.example

import android.app.Application
import com.example.data.backup.BackupCodec
import com.example.data.db.WidgetDatabase
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.repository.WidgetRepository
import com.example.data.serialization.WidgetJsonCodec
import com.example.data.weather.WeatherService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    val database: WidgetDatabase by lazy { WidgetDatabase.getInstance(application) }
    val jsonCodec: WidgetJsonCodec by lazy { WidgetJsonCodec() }
    val backupCodec: BackupCodec by lazy { BackupCodec() }
    val weatherService: WeatherService by lazy { WeatherService() }
    val preferencesRepository: AppPreferencesRepository by lazy { AppPreferencesRepository(application) }
    val repository: WidgetRepository by lazy {
        WidgetRepository(
            context = application,
            designDao = database.widgetDesignDao(),
            bindingDao = database.widgetBindingDao(),
            contentDao = database.contentDao(),
            codec = jsonCodec,
            backupCodec = backupCodec,
            weatherService = weatherService
        )
    }
}

class WidgetCraftApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.repository.ensureSeeded()
        }
    }
}
