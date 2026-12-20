package com.example.widget

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.WidgetCraftApp
import java.util.concurrent.TimeUnit

val PrefKeyRevisionTimestamp = longPreferencesKey("revision_ts")

object WidgetUpdateCoordinator {
    private const val UNIQUE_SYNC_WORK = "widgetcraft_periodic_sync"

    suspend fun refreshAllPlacedWidgets(context: Context) {
        val manager = GlanceAppWidgetManager(context)
        val ts = System.currentTimeMillis()
        updateClass(context, manager, SmallWidgetGlance::class.java, SmallWidgetGlance(), ts)
        updateClass(context, manager, WideWidgetGlance::class.java, WideWidgetGlance(), ts)
        updateClass(context, manager, TallWidgetGlance::class.java, TallWidgetGlance(), ts)
        updateClass(context, manager, LargeWidgetGlance::class.java, LargeWidgetGlance(), ts)
    }

    private suspend fun updateClass(
        context: Context,
        manager: GlanceAppWidgetManager,
        clazz: Class<out GlanceAppWidget>,
        widget: GlanceAppWidget,
        ts: Long
    ) {
        val ids = manager.getGlanceIds(clazz)
        for (glanceId in ids) {
            runCatching {
                updateAppWidgetState(context, glanceId) { prefs ->
                    prefs[PrefKeyRevisionTimestamp] = ts
                }
                widget.update(context, glanceId)
            }
        }
    }

    suspend fun reconcilePeriodicSchedule(context: Context, forceReplace: Boolean = false) {
        val app = context.applicationContext as? WidgetCraftApp ?: return
        val repo = app.container.repository
        val bindings = repo.getAllBindings()
        if (bindings.isEmpty()) {
            cancelPeriodicSync(context)
            return
        }

        val boundIds = bindings.map { it.designId }.toSet()
        val activeIntervals = repo.getAllCustomDesigns()
            .filter { it.id in boundIds }
            .flatMap { listOf(it.refreshIntervalMinutes, it.autoRotateMinutes) }
            .filter { it > 0 }

        val targetMinutes = activeIntervals.minOrNull()?.coerceAtLeast(15)
        if (targetMinutes == null) {
            cancelPeriodicSync(context)
            return
        }

        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()

        val request = PeriodicWorkRequestBuilder<WidgetSyncWorker>(
            targetMinutes.toLong(),
            TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()

        val policy = if (forceReplace) {
            ExistingPeriodicWorkPolicy.UPDATE
        } else {
            ExistingPeriodicWorkPolicy.KEEP
        }

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_SYNC_WORK,
            policy,
            request
        )
    }

    fun cancelPeriodicSync(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_SYNC_WORK)
    }
}
