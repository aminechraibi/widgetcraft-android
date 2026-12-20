package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WidgetDesignDao {
    @Query("SELECT * FROM widget_designs WHERE isTemplate = 0 ORDER BY updatedAtMillis DESC")
    fun observeCustomDesigns(): Flow<List<WidgetDesignEntity>>

    @Query("SELECT * FROM widget_designs WHERE isTemplate = 0 ORDER BY updatedAtMillis DESC")
    suspend fun getCustomDesigns(): List<WidgetDesignEntity>

    @Query("SELECT * FROM widget_designs WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): WidgetDesignEntity?

    @Query("SELECT * FROM widget_designs WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<WidgetDesignEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: WidgetDesignEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<WidgetDesignEntity>)

    @Query("DELETE FROM widget_designs WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE widget_designs SET currentSlideIndex = :slideIndex, revision = revision + 1 WHERE id = :id")
    suspend fun updateSlideIndex(id: String, slideIndex: Int)

    @Query("SELECT COUNT(*) FROM widget_designs WHERE isTemplate = 0")
    suspend fun countCustomDesigns(): Int

    @Query("DELETE FROM widget_designs WHERE isTemplate = 0")
    suspend fun deleteAllCustomDesigns()
}

@Dao
interface WidgetBindingDao {
    @Query("SELECT * FROM widget_bindings ORDER BY boundAtMillis DESC")
    fun observeAll(): Flow<List<WidgetBindingEntity>>

    @Query("SELECT * FROM widget_bindings")
    suspend fun getAll(): List<WidgetBindingEntity>

    @Query("SELECT * FROM widget_bindings WHERE appWidgetId = :appWidgetId LIMIT 1")
    suspend fun getByAppWidgetId(appWidgetId: Int): WidgetBindingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(binding: WidgetBindingEntity)

    @Query("DELETE FROM widget_bindings WHERE appWidgetId = :appWidgetId")
    suspend fun deleteByAppWidgetId(appWidgetId: Int)

    @Query("DELETE FROM widget_bindings WHERE designId = :designId")
    suspend fun deleteByDesignId(designId: String)

    @Query("DELETE FROM widget_bindings")
    suspend fun deleteAllBindings()
}

@Dao
interface ContentDao {
    @Query("SELECT * FROM tasks ORDER BY isDone ASC, createdAtMillis DESC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY isDone ASC, createdAtMillis DESC")
    suspend fun getTasks(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTasks(tasks: List<TaskEntity>)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: String)

    @Query("UPDATE tasks SET isDone = NOT isDone WHERE id = :id")
    suspend fun toggleTask(id: String)

    @Query("SELECT * FROM events ORDER BY startEpochMillis ASC")
    fun observeEvents(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events ORDER BY startEpochMillis ASC")
    suspend fun getEvents(): List<EventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvent(event: EventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvents(events: List<EventEntity>)

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun deleteEvent(id: String)

    @Query("SELECT * FROM reminders ORDER BY isCompleted ASC, id DESC")
    fun observeReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders ORDER BY isCompleted ASC, id DESC")
    suspend fun getReminders(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: ReminderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminders(reminders: List<ReminderEntity>)

    @Query("UPDATE reminders SET isCompleted = NOT isCompleted WHERE id = :id")
    suspend fun toggleReminder(id: String)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminder(id: String)

    @Query("SELECT * FROM notes ORDER BY updatedAtMillis DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes ORDER BY updatedAtMillis DESC")
    suspend fun getNotes(): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotes(notes: List<NoteEntity>)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNote(id: String)

    @Query("SELECT * FROM countdowns ORDER BY targetEpochMillis ASC")
    fun observeCountdowns(): Flow<List<CountdownEntity>>

    @Query("SELECT * FROM countdowns ORDER BY targetEpochMillis ASC")
    suspend fun getCountdowns(): List<CountdownEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCountdown(countdown: CountdownEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCountdowns(countdowns: List<CountdownEntity>)

    @Query("DELETE FROM countdowns WHERE id = :id")
    suspend fun deleteCountdown(id: String)

    @Query("SELECT * FROM weather_cache WHERE id = 1 LIMIT 1")
    fun observeWeather(): Flow<WeatherCacheEntity?>

    @Query("SELECT * FROM weather_cache WHERE id = 1 LIMIT 1")
    suspend fun getWeather(): WeatherCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeather(weather: WeatherCacheEntity)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()

    @Query("DELETE FROM events")
    suspend fun deleteAllEvents()

    @Query("DELETE FROM reminders")
    suspend fun deleteAllReminders()

    @Query("DELETE FROM notes")
    suspend fun deleteAllNotes()

    @Query("DELETE FROM countdowns")
    suspend fun deleteAllCountdowns()

    @Query("DELETE FROM weather_cache")
    suspend fun deleteWeatherCache()
}
