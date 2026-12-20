package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.WidgetCraftApp
import com.example.data.db.WidgetBindingEntity
import com.example.data.device.BatteryInfoReader
import com.example.data.preferences.AppSettings
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.DateFormatMode
import com.example.data.preferences.TimeFormatMode
import com.example.data.templates.TemplateCatalog
import com.example.domain.model.BatterySnapshot
import com.example.domain.model.CachedWeather
import com.example.domain.model.CitySearchResult
import com.example.domain.model.CountdownItem
import com.example.domain.model.EventItem
import com.example.domain.model.NoteItem
import com.example.domain.model.ReminderItem
import com.example.domain.model.TaskItem
import com.example.domain.model.WidgetDesign
import com.example.widget.PinRequestResult
import com.example.widget.WidgetBitmapCache
import com.example.widget.WidgetPinHelper
import com.example.widget.WidgetUpdateCoordinator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class StudioViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as WidgetCraftApp
    private val repo = app.container.repository
    private val prefsRepo = app.container.preferencesRepository

    val settings: StateFlow<AppSettings> = prefsRepo.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val customDesigns: StateFlow<List<WidgetDesign>> = repo.customDesigns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bindings: StateFlow<List<WidgetBindingEntity>> = repo.bindings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskItem>> = repo.tasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val events: StateFlow<List<EventItem>> = repo.events
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminders: StateFlow<List<ReminderItem>> = repo.reminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteItem>> = repo.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val countdowns: StateFlow<List<CountdownItem>> = repo.countdowns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weather: StateFlow<CachedWeather?> = repo.cachedWeather
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val templates: List<WidgetDesign> = TemplateCatalog.templates

    private val _battery = MutableStateFlow(BatteryInfoReader.readSnapshot(application))
    val battery: StateFlow<BatterySnapshot> = _battery.asStateFlow()

    private val _cityResults = MutableStateFlow<List<CitySearchResult>>(emptyList())
    val cityResults: StateFlow<List<CitySearchResult>> = _cityResults.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _lastPinResult = MutableStateFlow<PinRequestResult?>(null)
    val lastPinResult: StateFlow<PinRequestResult?> = _lastPinResult.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            refreshBattery()
            // Event-driven stale check on launch; skips network if cache is fresh
            repo.refreshWeatherIfNeeded(force = false, ttlMinutes = 30)
        }
    }

    fun refreshBattery() {
        _battery.value = BatteryInfoReader.readSnapshot(getApplication())
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun clearPinResult() {
        _lastPinResult.value = null
    }

    fun duplicateWidget(designId: String) {
        viewModelScope.launch {
            val copy = repo.duplicateDesign(designId)
            if (copy != null) {
                _statusMessage.value = "Duplicated \"${copy.name}\""
            }
        }
    }

    fun deleteWidget(designId: String) {
        viewModelScope.launch {
            repo.deleteDesign(designId)
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
            WidgetUpdateCoordinator.reconcilePeriodicSchedule(getApplication())
            _statusMessage.value = "Widget deleted"
        }
    }

    fun createFromTemplate(templateId: String, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val created = repo.cloneTemplate(templateId)
            if (created != null) {
                onCreated(created.id)
            }
        }
    }

    fun requestPinToHomeScreen(design: WidgetDesign) {
        val result = WidgetPinHelper.requestPin(getApplication(), design.id, design.sizePreset)
        _lastPinResult.value = result
        if (result == PinRequestResult.UNSUPPORTED_LAUNCHER) {
            _statusMessage.value = "Launcher restricts pinning — see Add Widget guide"
        } else if (result == PinRequestResult.FAILED) {
            _statusMessage.value = "Could not open launcher pin prompt"
        }
    }

    fun refreshAllDataAndWidgets(forceWeather: Boolean = true) {
        viewModelScope.launch {
            _isRefreshing.value = true
            refreshBattery()
            val wResult = repo.refreshWeatherIfNeeded(force = forceWeather, ttlMinutes = 15)
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
            WidgetUpdateCoordinator.reconcilePeriodicSchedule(getApplication())
            _isRefreshing.value = false
            _statusMessage.value = if (wResult.isSuccess) {
                "Widgets & cache refreshed"
            } else {
                "Offline — showing cached weather"
            }
        }
    }

    fun clearBitmapCache() {
        WidgetBitmapCache.clear()
        _statusMessage.value = "Image cache cleared"
    }

    fun advanceSlide(designId: String) {
        viewModelScope.launch {
            repo.advanceSlide(designId)
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
        }
    }

    // Content Hub CRUD (each write triggers event-driven Glance updates)
    fun addTask(title: String, priority: String = "Normal", dueLabel: String = "Today") {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repo.saveTask(TaskItem(id = "t_${UUID.randomUUID().toString().take(8)}", title = clean, isDone = false, priority = priority, dueLabel = dueLabel))
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
        }
    }

    fun toggleTask(id: String) {
        viewModelScope.launch {
            repo.toggleTask(id)
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch {
            repo.deleteTask(id)
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
        }
    }

    fun addEvent(title: String, timeLabel: String, location: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repo.saveEvent(
                EventItem(
                    id = "ev_${UUID.randomUUID().toString().take(8)}",
                    title = clean,
                    timeLabel = timeLabel.ifBlank { "12:00 PM" },
                    location = location.ifBlank { "General" },
                    startEpochMillis = System.currentTimeMillis() + 3_600_000L
                )
            )
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
        }
    }

    fun deleteEvent(id: String) {
        viewModelScope.launch {
            repo.deleteEvent(id)
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
        }
    }

    fun addReminder(title: String, schedule: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repo.saveReminder(
                ReminderItem(
                    id = "rem_${UUID.randomUUID().toString().take(8)}",
                    title = clean,
                    scheduleLabel = schedule.ifBlank { "Daily" }
                )
            )
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
        }
    }

    fun toggleReminder(id: String) {
        viewModelScope.launch {
            repo.toggleReminder(id)
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
        }
    }

    fun deleteReminder(id: String) {
        viewModelScope.launch {
            repo.deleteReminder(id)
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
        }
    }

    fun saveNote(id: String?, title: String, body: String, tintHex: String = "#FEF3C7") {
        if (title.isBlank() && body.isBlank()) return
        viewModelScope.launch {
            repo.saveNote(
                NoteItem(
                    id = id ?: "n_${UUID.randomUUID().toString().take(8)}",
                    title = title.ifBlank { "Note" },
                    body = body,
                    tintHex = tintHex
                )
            )
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
        }
    }

    fun deleteNote(id: String) {
        viewModelScope.launch {
            repo.deleteNote(id)
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
        }
    }

    fun addCountdown(title: String, daysFromNow: Int) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        val target = System.currentTimeMillis() + daysFromNow.coerceAtLeast(0) * 86_400_000L
        viewModelScope.launch {
            repo.saveCountdown(
                CountdownItem(
                    id = "cd_${UUID.randomUUID().toString().take(8)}",
                    title = clean,
                    targetEpochMillis = target
                )
            )
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
        }
    }

    fun deleteCountdown(id: String) {
        viewModelScope.launch {
            repo.deleteCountdown(id)
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
        }
    }

    fun searchCities(query: String) {
        viewModelScope.launch {
            if (query.trim().length < 2) {
                _cityResults.value = emptyList()
                return@launch
            }
            repo.searchCities(query).onSuccess {
                _cityResults.value = it
            }.onFailure {
                _statusMessage.value = "City search unavailable offline"
            }
        }
    }

    fun selectCity(city: CitySearchResult) {
        viewModelScope.launch {
            _isRefreshing.value = true
            _cityResults.value = emptyList()
            repo.selectWeatherCity(city).onSuccess {
                WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
                _statusMessage.value = "Weather set to ${city.name}"
            }.onFailure {
                _statusMessage.value = "Could not fetch weather for ${city.name}"
            }
            _isRefreshing.value = false
        }
    }

    fun toggleWeatherUnit() {
        viewModelScope.launch {
            repo.toggleWeatherUnit()
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setTimeFormat(format: TimeFormatMode) {
        viewModelScope.launch { prefsRepo.setTimeFormat(format) }
    }

    fun setDateFormat(format: DateFormatMode) {
        viewModelScope.launch { prefsRepo.setDateFormat(format) }
    }

    fun setDefaultRefreshMinutes(minutes: Int) {
        viewModelScope.launch { prefsRepo.setDefaultRefreshMinutes(minutes) }
    }

    suspend fun exportBackupJson(): String = repo.exportBackupJson()

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            repo.importBackupJson(json)
                .onSuccess { count ->
                    WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
                    WidgetUpdateCoordinator.reconcilePeriodicSchedule(getApplication(), forceReplace = true)
                    _statusMessage.value = "Restored $count widgets from backup"
                }
                .onFailure { err ->
                    _statusMessage.value = "Invalid backup: ${err.message ?: "parse error"}"
                }
        }
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            repo.clearAllLocalData()
            WidgetBitmapCache.clear()
            WidgetUpdateCoordinator.cancelPeriodicSync(getApplication())
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
            _statusMessage.value = "All local data cleared"
        }
    }

    fun showFeedback(message: String) {
        _statusMessage.value = message
    }
}
