package com.example.widget

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.WidgetCraftApp

/**
 * Battery-conscious background worker that refreshes stale weather cache, advances auto-rotating
 * slider widgets, and pushes lightweight Glance updates without keeping any foreground service alive.
 */
class WidgetSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? WidgetCraftApp ?: return Result.success()
        val repo = app.container.repository
        return try {
            val bindings = repo.getAllBindings()
            if (bindings.isEmpty()) {
                WidgetUpdateCoordinator.cancelPeriodicSync(applicationContext)
                return Result.success()
            }

            val designs = repo.getAllCustomDesigns()
            val minWeatherTtl = designs
                .filter { it.refreshIntervalMinutes > 0 }
                .minOfOrNull { it.refreshIntervalMinutes } ?: 60

            // Intelligent caching: skips network hit when cache is still fresh
            repo.refreshWeatherIfNeeded(force = false, ttlMinutes = minWeatherTtl)

            // Advance auto-rotating widgets respecting Android's >=15m WorkManager floor
            val boundDesignIds = bindings.map { it.designId }.toSet()
            designs.filter { it.id in boundDesignIds && it.autoRotateMinutes >= 15 }
                .forEach { repo.advanceSlide(it.id) }

            WidgetUpdateCoordinator.refreshAllPlacedWidgets(applicationContext)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
