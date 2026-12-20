package com.example.data.repository

import android.content.Context
import com.example.data.db.ContentDao
import com.example.data.db.CountdownEntity
import com.example.data.db.EventEntity
import com.example.data.db.NoteEntity
import com.example.data.db.ReminderEntity
import com.example.data.db.TaskEntity
import com.example.data.db.WeatherCacheEntity
import com.example.data.db.WidgetBindingDao
import com.example.data.db.WidgetBindingEntity
import com.example.data.db.WidgetDesignDao
import com.example.data.db.WidgetDesignEntity
import com.example.data.backup.BackupCodec
import com.example.data.device.BatteryInfoReader
import com.example.data.serialization.WidgetJsonCodec
import com.example.data.templates.TemplateCatalog
import com.example.data.weather.WeatherService
import com.example.domain.model.BatterySnapshot
import com.example.domain.model.CachedWeather
import com.example.domain.model.CitySearchResult
import com.example.domain.model.CountdownItem
import com.example.domain.model.EventItem
import com.example.domain.model.NoteItem
import com.example.domain.model.ReminderItem
import com.example.domain.model.TaskItem
import com.example.domain.model.WidgetCategory
import com.example.domain.model.WidgetDesign
import com.example.domain.model.WidgetLayoutType
import com.example.domain.model.WidgetSizePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import java.util.concurrent.TimeUnit

data class WidgetSnapshotBundle(
    val tasks: List<TaskItem>,
    val events: List<EventItem>,
    val reminders: List<ReminderItem>,
    val notes: List<NoteItem>,
    val countdowns: List<CountdownItem>,
    val weather: CachedWeather?,
    val battery: BatterySnapshot
)

class WidgetRepository(
    private val context: Context,
    private val designDao: WidgetDesignDao,
    private val bindingDao: WidgetBindingDao,
    private val contentDao: ContentDao,
    private val codec: WidgetJsonCodec,
    private val backupCodec: BackupCodec,
    private val weatherService: WeatherService
) {
    val customDesigns: Flow<List<WidgetDesign>> =
        designDao.observeCustomDesigns().map { list -> list.map(::entityToDesign) }

    val bindings: Flow<List<WidgetBindingEntity>> = bindingDao.observeAll()

    val tasks: Flow<List<TaskItem>> = contentDao.observeTasks().map { list ->
        list.map { TaskItem(it.id, it.title, it.isDone, it.priority, it.dueLabel, it.createdAtMillis) }
    }

    val events: Flow<List<EventItem>> = contentDao.observeEvents().map { list ->
        list.map { EventItem(it.id, it.title, it.timeLabel, it.location, it.startEpochMillis, it.accentHex) }
    }

    val reminders: Flow<List<ReminderItem>> = contentDao.observeReminders().map { list ->
        list.map { ReminderItem(it.id, it.title, it.scheduleLabel, it.isCompleted) }
    }

    val notes: Flow<List<NoteItem>> = contentDao.observeNotes().map { list ->
        list.map { NoteItem(it.id, it.title, it.body, it.tintHex, it.updatedAtMillis) }
    }

    val countdowns: Flow<List<CountdownItem>> = contentDao.observeCountdowns().map { list ->
        list.map { CountdownItem(it.id, it.title, it.targetEpochMillis, it.accentHex) }
    }

    val cachedWeather: Flow<CachedWeather?> = contentDao.observeWeather().map { it?.toDomain() }

    suspend fun ensureSeeded() {
        if (designDao.countCustomDesigns() > 0) return

        val now = System.currentTimeMillis()
        designDao.upsertAll(TemplateCatalog.getInitialStarterWidgets().map(::designToEntity))

        contentDao.upsertTasks(
            listOf(
                TaskEntity("task_1", "Finalize Q1 product roadmap", false, "High", "Today", now),
                TaskEntity("task_2", "Review widget spacing tokens", false, "Normal", "Today", now - 10_000),
                TaskEntity("task_3", "Send studio release notes", true, "Low", "Done", now - 20_000)
            )
        )
        contentDao.upsertEvents(
            listOf(
                EventEntity("ev_1", "Design Crit", "10:30 AM", "Studio Room B", now + TimeUnit.HOURS.toMillis(2), "#2563EB"),
                EventEntity("ev_2", "Coffee with Maya", "2:00 PM", "Blue Bottle", now + TimeUnit.HOURS.toMillis(5), "#059669"),
                EventEntity("ev_3", "Sprint Sync", "4:30 PM", "Meet Link", now + TimeUnit.HOURS.toMillis(7), "#7C3AED")
            )
        )
        contentDao.upsertReminders(
            listOf(
                ReminderEntity("rem_1", "Water plants on balcony", "Every Tue & Fri", false),
                ReminderEntity("rem_2", "Backup design library", "Sunday 6:00 PM", false)
            )
        )
        contentDao.upsertNotes(
            listOf(
                NoteEntity(
                    "note_1",
                    "Daily Intention",
                    "Keep the morning calm, ship one crisp milestone, and protect deep focus.",
                    "#FEF3C7",
                    now
                )
            )
        )
        contentDao.upsertCountdowns(
            listOf(
                CountdownEntity("cd_1", "Product Launch", now + TimeUnit.DAYS.toMillis(18), "#EA580C"),
                CountdownEntity("cd_2", "Kyoto Trip", now + TimeUnit.DAYS.toMillis(46), "#0284C7")
            )
        )
        if (contentDao.getWeather() == null) {
            contentDao.upsertWeather(
                WeatherCacheEntity(
                    id = 1,
                    cityName = "San Francisco",
                    latitude = 37.7749,
                    longitude = -122.4194,
                    temperatureC = 17.5,
                    apparentTempC = 16.8,
                    humidityPercent = 64,
                    windKmh = 14.2,
                    conditionLabel = "Partly Cloudy",
                    weatherCode = 2,
                    highC = 20.0,
                    lowC = 12.0,
                    fetchedAtMillis = 0L, // marked stale so first refresh fetches live Open-Meteo data
                    isUsingFahrenheit = false
                )
            )
        }
    }

    suspend fun getDesignById(id: String): WidgetDesign? {
        return designDao.getById(id)?.let(::entityToDesign)
            ?: TemplateCatalog.templates.firstOrNull { it.id == id }
    }

    suspend fun getDesignForAppWidget(appWidgetId: Int): WidgetDesign? {
        val binding = bindingDao.getByAppWidgetId(appWidgetId) ?: return designDao.getCustomDesigns().firstOrNull()?.let(::entityToDesign)
        return getDesignById(binding.designId) ?: designDao.getCustomDesigns().firstOrNull()?.let(::entityToDesign)
    }

    suspend fun getAllCustomDesigns(): List<WidgetDesign> =
        designDao.getCustomDesigns().map(::entityToDesign)

    suspend fun getAllBindings(): List<WidgetBindingEntity> = bindingDao.getAll()

    suspend fun saveDesign(design: WidgetDesign): WidgetDesign {
        val updated = design.copy(
            isTemplate = false,
            updatedAtMillis = System.currentTimeMillis(),
            revision = design.revision + 1
        )
        designDao.upsert(designToEntity(updated))
        return updated
    }

    suspend fun duplicateDesign(sourceId: String): WidgetDesign? {
        val source = getDesignById(sourceId) ?: return null
        val copy = source.copy(
            id = "w_${UUID.randomUUID().toString().take(8)}",
            name = "${source.name} Copy",
            isTemplate = false,
            updatedAtMillis = System.currentTimeMillis(),
            revision = 1
        )
        designDao.upsert(designToEntity(copy))
        return copy
    }

    suspend fun cloneTemplate(templateId: String): WidgetDesign? {
        val template = TemplateCatalog.templates.firstOrNull { it.id == templateId } ?: return null
        val copy = template.copy(
            id = "w_${UUID.randomUUID().toString().take(8)}",
            isTemplate = false,
            updatedAtMillis = System.currentTimeMillis(),
            revision = 1
        )
        designDao.upsert(designToEntity(copy))
        return copy
    }

    suspend fun deleteDesign(id: String) {
        bindingDao.deleteByDesignId(id)
        designDao.deleteById(id)
    }

    suspend fun bindAppWidget(appWidgetId: Int, designId: String, sizePreset: WidgetSizePreset) {
        bindingDao.upsert(
            WidgetBindingEntity(
                appWidgetId = appWidgetId,
                designId = designId,
                sizePreset = sizePreset.name,
                boundAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun unbindAppWidget(appWidgetId: Int) {
        bindingDao.deleteByAppWidgetId(appWidgetId)
    }

    suspend fun advanceSlide(designId: String): WidgetDesign? {
        val design = designDao.getById(designId)?.let(::entityToDesign) ?: return null
        val slideBlock = design.blocks.firstOrNull { it.sliderItems.isNotEmpty() }
        val count = slideBlock?.sliderItems?.size ?: 1
        val next = (design.currentSlideIndex + 1) % count.coerceAtLeast(1)
        designDao.updateSlideIndex(designId, next)
        return design.copy(currentSlideIndex = next, revision = design.revision + 1)
    }

    suspend fun toggleFirstUndoneTaskOrFirst() {
        val list = contentDao.getTasks()
        val target = list.firstOrNull { !it.isDone } ?: list.firstOrNull() ?: return
        contentDao.toggleTask(target.id)
    }

    suspend fun toggleTask(id: String) = contentDao.toggleTask(id)

    suspend fun saveTask(task: TaskItem) {
        contentDao.upsertTask(
            TaskEntity(task.id, task.title, task.isDone, task.priority, task.dueLabel, task.createdAtMillis)
        )
    }

    suspend fun deleteTask(id: String) = contentDao.deleteTask(id)

    suspend fun saveEvent(event: EventItem) {
        contentDao.upsertEvent(
            EventEntity(event.id, event.title, event.timeLabel, event.location, event.startEpochMillis, event.accentHex)
        )
    }

    suspend fun deleteEvent(id: String) = contentDao.deleteEvent(id)

    suspend fun saveReminder(reminder: ReminderItem) {
        contentDao.upsertReminder(
            ReminderEntity(reminder.id, reminder.title, reminder.scheduleLabel, reminder.isCompleted)
        )
    }

    suspend fun toggleReminder(id: String) = contentDao.toggleReminder(id)
    suspend fun deleteReminder(id: String) = contentDao.deleteReminder(id)

    suspend fun saveNote(note: NoteItem) {
        contentDao.upsertNote(
            NoteEntity(note.id, note.title, note.body, note.tintHex, System.currentTimeMillis())
        )
    }

    suspend fun deleteNote(id: String) = contentDao.deleteNote(id)

    suspend fun saveCountdown(countdown: CountdownItem) {
        contentDao.upsertCountdown(
            CountdownEntity(countdown.id, countdown.title, countdown.targetEpochMillis, countdown.accentHex)
        )
    }

    suspend fun deleteCountdown(id: String) = contentDao.deleteCountdown(id)

    suspend fun searchCities(query: String): Result<List<CitySearchResult>> =
        weatherService.searchCities(query)

    suspend fun selectWeatherCity(city: CitySearchResult): Result<CachedWeather> {
        val currentUnit = contentDao.getWeather()?.isUsingFahrenheit ?: false
        val result = weatherService.fetchCurrentWeather(
            cityName = city.name,
            latitude = city.latitude,
            longitude = city.longitude,
            isUsingFahrenheit = currentUnit
        )
        result.onSuccess { weather ->
            contentDao.upsertWeather(weather.toEntity())
        }
        return result
    }

    suspend fun toggleWeatherUnit() {
        val current = contentDao.getWeather() ?: return
        contentDao.upsertWeather(current.copy(isUsingFahrenheit = !current.isUsingFahrenheit))
    }

    suspend fun refreshWeatherIfNeeded(force: Boolean = false, ttlMinutes: Int = 30): Result<CachedWeather?> {
        val existing = contentDao.getWeather()?.toDomain() ?: return Result.success(null)
        if (!force && !existing.isStale(ttlMinutes)) {
            return Result.success(existing)
        }
        val fetched = weatherService.fetchCurrentWeather(
            cityName = existing.cityName,
            latitude = existing.latitude,
            longitude = existing.longitude,
            isUsingFahrenheit = existing.isUsingFahrenheit
        )
        return fetched.map { w ->
            contentDao.upsertWeather(w.toEntity())
            w
        }
    }

    suspend fun getSnapshotBundle(): WidgetSnapshotBundle {
        return WidgetSnapshotBundle(
            tasks = contentDao.getTasks().map { TaskItem(it.id, it.title, it.isDone, it.priority, it.dueLabel, it.createdAtMillis) },
            events = contentDao.getEvents().map { EventItem(it.id, it.title, it.timeLabel, it.location, it.startEpochMillis, it.accentHex) },
            reminders = contentDao.getReminders().map { ReminderItem(it.id, it.title, it.scheduleLabel, it.isCompleted) },
            notes = contentDao.getNotes().map { NoteItem(it.id, it.title, it.body, it.tintHex, it.updatedAtMillis) },
            countdowns = contentDao.getCountdowns().map { CountdownItem(it.id, it.title, it.targetEpochMillis, it.accentHex) },
            weather = contentDao.getWeather()?.toDomain(),
            battery = BatteryInfoReader.readSnapshot(context)
        )
    }

    suspend fun exportBackupJson(): String {
        val backup = BackupCodec.fromEntities(
            designs = designDao.getCustomDesigns(),
            tasks = contentDao.getTasks(),
            events = contentDao.getEvents(),
            reminders = contentDao.getReminders(),
            notes = contentDao.getNotes(),
            countdowns = contentDao.getCountdowns(),
            weather = contentDao.getWeather()
        )
        return backupCodec.encode(backup)
    }

    suspend fun importBackupJson(json: String): Result<Int> = runCatching {
        val parsed = backupCodec.decode(json).getOrThrow()
        designDao.upsertAll(
            parsed.designs.map {
                WidgetDesignEntity(
                    id = it.id,
                    name = it.name,
                    category = it.category,
                    sizePreset = it.sizePreset,
                    layoutType = it.layoutType,
                    refreshIntervalMinutes = if (it.refreshIntervalMinutes <= 0) 0 else it.refreshIntervalMinutes.coerceAtLeast(15),
                    autoRotateMinutes = if (it.autoRotateMinutes <= 0) 0 else it.autoRotateMinutes.coerceAtLeast(15),
                    styleJson = it.styleJson,
                    blocksJson = it.blocksJson,
                    isTemplate = false,
                    currentSlideIndex = it.currentSlideIndex,
                    updatedAtMillis = it.updatedAtMillis,
                    revision = it.revision + 1
                )
            }
        )
        contentDao.upsertTasks(parsed.tasks.map { TaskEntity(it.id, it.title, it.isDone, it.priority, it.dueLabel, it.createdAtMillis) })
        contentDao.upsertEvents(parsed.events.map { EventEntity(it.id, it.title, it.timeLabel, it.location, it.startEpochMillis, it.accentHex) })
        contentDao.upsertReminders(parsed.reminders.map { ReminderEntity(it.id, it.title, it.scheduleLabel, it.isCompleted) })
        contentDao.upsertNotes(parsed.notes.map { NoteEntity(it.id, it.title, it.body, it.tintHex, it.updatedAtMillis) })
        contentDao.upsertCountdowns(parsed.countdowns.map { CountdownEntity(it.id, it.title, it.targetEpochMillis, it.accentHex) })
        parsed.weather?.let {
            contentDao.upsertWeather(
                WeatherCacheEntity(
                    id = 1,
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
            )
        }
        parsed.designs.size
    }

    suspend fun clearAllLocalData() {
        bindingDao.deleteAllBindings()
        designDao.deleteAllCustomDesigns()
        contentDao.deleteAllTasks()
        contentDao.deleteAllEvents()
        contentDao.deleteAllReminders()
        contentDao.deleteAllNotes()
        contentDao.deleteAllCountdowns()
        contentDao.deleteWeatherCache()
    }

    private fun entityToDesign(entity: WidgetDesignEntity): WidgetDesign {
        return WidgetDesign(
            id = entity.id,
            name = entity.name,
            category = enumValueOrDefault(entity.category, WidgetCategory.PRODUCTIVITY),
            sizePreset = enumValueOrDefault(entity.sizePreset, WidgetSizePreset.WIDE_4X2),
            layoutType = enumValueOrDefault(entity.layoutType, WidgetLayoutType.GRID),
            refreshIntervalMinutes = entity.refreshIntervalMinutes,
            autoRotateMinutes = entity.autoRotateMinutes,
            style = codec.decodeStyle(entity.styleJson),
            blocks = codec.decodeBlocks(entity.blocksJson),
            isTemplate = entity.isTemplate,
            currentSlideIndex = entity.currentSlideIndex,
            updatedAtMillis = entity.updatedAtMillis,
            revision = entity.revision
        )
    }

    private fun designToEntity(design: WidgetDesign): WidgetDesignEntity {
        return WidgetDesignEntity(
            id = design.id,
            name = design.name,
            category = design.category.name,
            sizePreset = design.sizePreset.name,
            layoutType = design.layoutType.name,
            refreshIntervalMinutes = design.refreshIntervalMinutes,
            autoRotateMinutes = design.autoRotateMinutes,
            styleJson = codec.encodeStyle(design.style),
            blocksJson = codec.encodeBlocks(design.blocks),
            isTemplate = design.isTemplate,
            currentSlideIndex = design.currentSlideIndex,
            updatedAtMillis = design.updatedAtMillis,
            revision = design.revision
        )
    }

    private fun WeatherCacheEntity.toDomain() = CachedWeather(
        cityName = cityName,
        latitude = latitude,
        longitude = longitude,
        temperatureC = temperatureC,
        apparentTempC = apparentTempC,
        humidityPercent = humidityPercent,
        windKmh = windKmh,
        conditionLabel = conditionLabel,
        weatherCode = weatherCode,
        highC = highC,
        lowC = lowC,
        fetchedAtMillis = fetchedAtMillis,
        isUsingFahrenheit = isUsingFahrenheit
    )

    private fun CachedWeather.toEntity() = WeatherCacheEntity(
        id = 1,
        cityName = cityName,
        latitude = latitude,
        longitude = longitude,
        temperatureC = temperatureC,
        apparentTempC = apparentTempC,
        humidityPercent = humidityPercent,
        windKmh = windKmh,
        conditionLabel = conditionLabel,
        weatherCode = weatherCode,
        highC = highC,
        lowC = lowC,
        fetchedAtMillis = fetchedAtMillis,
        isUsingFahrenheit = isUsingFahrenheit
    )

    private inline fun <reified T : Enum<T>> enumValueOrDefault(name: String, default: T): T {
        return try {
            enumValueOf<T>(name)
        } catch (_: IllegalArgumentException) {
            default
        }
    }
}
