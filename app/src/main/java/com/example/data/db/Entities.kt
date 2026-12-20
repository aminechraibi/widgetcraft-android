package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "widget_designs")
data class WidgetDesignEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val sizePreset: String,
    val layoutType: String,
    val refreshIntervalMinutes: Int,
    val autoRotateMinutes: Int,
    val styleJson: String,
    val blocksJson: String,
    val isTemplate: Boolean,
    val currentSlideIndex: Int,
    val updatedAtMillis: Long,
    val revision: Int
)

@Entity(tableName = "widget_bindings")
data class WidgetBindingEntity(
    @PrimaryKey val appWidgetId: Int,
    val designId: String,
    val sizePreset: String,
    val boundAtMillis: Long
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val isDone: Boolean,
    val priority: String,
    val dueLabel: String,
    val createdAtMillis: Long
)

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val timeLabel: String,
    val location: String,
    val startEpochMillis: Long,
    val accentHex: String
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val id: String,
    val title: String,
    val scheduleLabel: String,
    val isCompleted: Boolean
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val tintHex: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "countdowns")
data class CountdownEntity(
    @PrimaryKey val id: String,
    val title: String,
    val targetEpochMillis: Long,
    val accentHex: String
)

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val id: Int = 1,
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
