package com.example.widget

import android.content.Context
import android.content.Intent
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.example.WidgetCraftApp

val ActionParamDesignId = ActionParameters.Key<String>("design_id")
val ActionParamTaskId = ActionParameters.Key<String>("task_id")

/**
 * Zero-argument ActionCallback required by Glance RunCallbackAction reflection.
 */
class ToggleTaskWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val app = context.applicationContext as? WidgetCraftApp ?: return
        val taskId = parameters[ActionParamTaskId]
        if (!taskId.isNullOrBlank()) {
            app.container.repository.toggleTask(taskId)
        } else {
            app.container.repository.toggleFirstUndoneTaskOrFirst()
        }
        WidgetUpdateCoordinator.refreshAllPlacedWidgets(context)
    }
}

class NextSlideWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val app = context.applicationContext as? WidgetCraftApp ?: return
        val designId = parameters[ActionParamDesignId] ?: return
        app.container.repository.advanceSlide(designId)
        WidgetUpdateCoordinator.refreshAllPlacedWidgets(context)
    }
}

class RefreshWidgetDataAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val app = context.applicationContext as? WidgetCraftApp ?: return
        app.container.repository.refreshWeatherIfNeeded(force = true)
        WidgetUpdateCoordinator.refreshAllPlacedWidgets(context)
    }
}

class OpenClockWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_CALENDAR)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val clockIntent = Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(clockIntent) }
            .onFailure { runCatching { context.startActivity(intent) } }
    }
}

class OpenCalendarWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_CALENDAR)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }
}
