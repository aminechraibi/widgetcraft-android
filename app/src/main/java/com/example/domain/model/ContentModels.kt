package com.example.domain.model

data class TaskItem(
    val id: String,
    val title: String,
    val isDone: Boolean,
    val priority: String = "Normal",
    val dueLabel: String = "Today",
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class EventItem(
    val id: String,
    val title: String,
    val timeLabel: String,
    val location: String,
    val startEpochMillis: Long,
    val accentHex: String = "#2563EB"
)

data class ReminderItem(
    val id: String,
    val title: String,
    val scheduleLabel: String,
    val isCompleted: Boolean = false
)

data class NoteItem(
    val id: String,
    val title: String,
    val body: String,
    val tintHex: String = "#FEF3C7",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class CountdownItem(
    val id: String,
    val title: String,
    val targetEpochMillis: Long,
    val accentHex: String = "#EA580C"
)

data class CachedWeather(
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
    val isUsingFahrenheit: Boolean = false
) {
    fun displayTemp(valueC: Double = temperatureC): String {
        return if (isUsingFahrenheit) {
            "${Math.round(valueC * 9.0 / 5.0 + 32)}°F"
        } else {
            "${Math.round(valueC)}°C"
        }
    }

    fun isStale(ttlMinutes: Int): Boolean {
        val ttlMillis = ttlMinutes.coerceAtLeast(15) * 60_000L
        return System.currentTimeMillis() - fetchedAtMillis > ttlMillis
    }
}

data class BatterySnapshot(
    val percent: Int,
    val isCharging: Boolean,
    val temperatureC: Float,
    val statusLabel: String
)

data class CitySearchResult(
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
) {
    val displayTitle: String
        get() = listOfNotNull(
            name.takeIf { it.isNotBlank() },
            region.takeIf { it.isNotBlank() && it != name },
            country.takeIf { it.isNotBlank() }
        ).joinToString(", ")
}
