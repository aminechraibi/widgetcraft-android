package com.example.data.backup

import com.example.data.db.CountdownEntity
import com.example.data.db.EventEntity
import com.example.data.db.NoteEntity
import com.example.data.db.ReminderEntity
import com.example.data.db.TaskEntity
import com.example.data.db.WeatherCacheEntity
import com.example.data.db.WidgetDesignEntity
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class WidgetCraftBackup(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val designs: List<BackupDesign> = emptyList(),
    val tasks: List<BackupTask> = emptyList(),
    val events: List<BackupEvent> = emptyList(),
    val reminders: List<BackupReminder> = emptyList(),
    val notes: List<BackupNote> = emptyList(),
    val countdowns: List<BackupCountdown> = emptyList(),
    val weather: BackupWeather? = null
)

@JsonClass(generateAdapter = true)
data class BackupDesign(
    val id: String,
    val name: String,
    val category: String,
    val sizePreset: String,
    val layoutType: String,
    val refreshIntervalMinutes: Int,
    val autoRotateMinutes: Int,
    val styleJson: String,
    val blocksJson: String,
    val currentSlideIndex: Int,
    val updatedAtMillis: Long,
    val revision: Int
)

@JsonClass(generateAdapter = true)
data class BackupTask(
    val id: String,
    val title: String,
    val isDone: Boolean,
    val priority: String,
    val dueLabel: String,
    val createdAtMillis: Long
)

@JsonClass(generateAdapter = true)
data class BackupEvent(
    val id: String,
    val title: String,
    val timeLabel: String,
    val location: String,
    val startEpochMillis: Long,
    val accentHex: String
)

@JsonClass(generateAdapter = true)
data class BackupReminder(
    val id: String,
    val title: String,
    val scheduleLabel: String,
    val isCompleted: Boolean
)

@JsonClass(generateAdapter = true)
data class BackupNote(
    val id: String,
    val title: String,
    val body: String,
    val tintHex: String,
    val updatedAtMillis: Long
)

@JsonClass(generateAdapter = true)
data class BackupCountdown(
    val id: String,
    val title: String,
    val targetEpochMillis: Long,
    val accentHex: String
)

@JsonClass(generateAdapter = true)
data class BackupWeather(
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val temperatureC: Double,
    val apparentTempC: Double,
    val humidityPercent: Int,
    val windKmh: Double,
    val conditionLabel: String,
    val weatherCode: Int,
    val highC: Double,
    val lowC: Double,
    val fetchedAtMillis: Long,
    val isUsingFahrenheit: Boolean
)

class BackupCodec {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(WidgetCraftBackup::class.java).indent("  ")

    fun encode(backup: WidgetCraftBackup): String = adapter.toJson(backup)

    fun decode(json: String): Result<WidgetCraftBackup> = runCatching {
        require(json.isNotBlank() && json.length <= 2_000_000) { "Backup file is empty or too large" }
        val parsed = adapter.fromJson(json) ?: error("Invalid backup format")
        require(parsed.schemaVersion in 1..1) { "Unsupported backup schema version: ${parsed.schemaVersion}" }
        parsed
    }

    companion object {
        fun fromEntities(
            designs: List<WidgetDesignEntity>,
            tasks: List<TaskEntity>,
            events: List<EventEntity>,
            reminders: List<ReminderEntity>,
            notes: List<NoteEntity>,
            countdowns: List<CountdownEntity>,
            weather: WeatherCacheEntity?
        ) = WidgetCraftBackup(
            designs = designs.map {
                BackupDesign(
                    id = it.id,
                    name = it.name,
                    category = it.category,
                    sizePreset = it.sizePreset,
                    layoutType = it.layoutType,
                    refreshIntervalMinutes = it.refreshIntervalMinutes,
                    autoRotateMinutes = it.autoRotateMinutes,
                    styleJson = it.styleJson,
                    blocksJson = it.blocksJson,
                    currentSlideIndex = it.currentSlideIndex,
                    updatedAtMillis = it.updatedAtMillis,
                    revision = it.revision
                )
            },
            tasks = tasks.map { BackupTask(it.id, it.title, it.isDone, it.priority, it.dueLabel, it.createdAtMillis) },
            events = events.map { BackupEvent(it.id, it.title, it.timeLabel, it.location, it.startEpochMillis, it.accentHex) },
            reminders = reminders.map { BackupReminder(it.id, it.title, it.scheduleLabel, it.isCompleted) },
            notes = notes.map { BackupNote(it.id, it.title, it.body, it.tintHex, it.updatedAtMillis) },
            countdowns = countdowns.map { BackupCountdown(it.id, it.title, it.targetEpochMillis, it.accentHex) },
            weather = weather?.let {
                BackupWeather(
                    cityName = it.cityName,
                    latitude = it.latitude,
                    longitude = it.longitude,
                    temperatureC = it.temperatureC,
                    apparentTempC = it.apparentTempC,
                    humidityPercent = it.humidityPercent,
                    windKmh = it.windKmh,
                    conditionLabel = it.conditionLabel,
                    weatherCode = it.weatherCode,
                    highC = it.highC,
                    lowC = it.lowC,
                    fetchedAtMillis = it.fetchedAtMillis,
                    isUsingFahrenheit = it.isUsingFahrenheit
                )
            }
        )
    }
}
