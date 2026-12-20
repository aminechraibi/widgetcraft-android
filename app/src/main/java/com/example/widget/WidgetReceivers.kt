package com.example.widget

import android.content.Context
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.example.WidgetCraftApp
import com.example.data.templates.TemplateCatalog
import com.example.domain.model.WidgetSizePreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

abstract class BaseWidgetCraftGlance(
    private val defaultPreset: WidgetSizePreset
) : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(110.dp, 110.dp),
            DpSize(250.dp, 110.dp),
            DpSize(110.dp, 250.dp),
            DpSize(250.dp, 250.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as WidgetCraftApp
        val repo = app.container.repository
        repo.ensureSeeded()

        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val design = repo.getDesignForAppWidget(appWidgetId)
            ?: TemplateCatalog.templates.first().copy(sizePreset = defaultPreset)
        val snapshot = repo.getSnapshotBundle()

        // Decode bitmap ONCE before provideContent to avoid per-size-bucket memory bloat
        val bgBitmap = WidgetBitmapCache.decodeWidgetBackground(
            context = context,
            bundledKey = design.style.bundledImageKey,
            customUriString = design.style.customImageUri,
            sizePreset = design.sizePreset,
            cornerRadiusDp = design.style.cornerRadiusDp
        )

        provideContent {
            // Observe revision preference so state pushes always recompose Glance UI
            val prefs = currentState<Preferences>()
            @Suppress("UNUSED_VARIABLE")
            val revisionTick = prefs[PrefKeyRevisionTimestamp] ?: 0L

            GlanceWidgetRoot(
                design = design,
                snapshot = snapshot,
                backgroundBitmap = bgBitmap
            )
        }
    }

    override suspend fun onDelete(context: Context, glanceId: GlanceId) {
        super.onDelete(context, glanceId)
        val app = context.applicationContext as? WidgetCraftApp ?: return
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(glanceId)
        app.container.repository.unbindAppWidget(appWidgetId)
        WidgetUpdateCoordinator.reconcilePeriodicSchedule(context)
    }
}

class SmallWidgetGlance : BaseWidgetCraftGlance(WidgetSizePreset.SMALL_2X2)
class WideWidgetGlance : BaseWidgetCraftGlance(WidgetSizePreset.WIDE_4X2)
class TallWidgetGlance : BaseWidgetCraftGlance(WidgetSizePreset.TALL_2X4)
class LargeWidgetGlance : BaseWidgetCraftGlance(WidgetSizePreset.LARGE_4X4)

abstract class BaseWidgetCraftReceiver(
    override val glanceAppWidget: GlanceAppWidget
) : GlanceAppWidgetReceiver() {
    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val app = context.applicationContext as? WidgetCraftApp ?: return
        CoroutineScope(Dispatchers.IO).launch {
            appWidgetIds.forEach { app.container.repository.unbindAppWidget(it) }
            WidgetUpdateCoordinator.reconcilePeriodicSchedule(context)
        }
    }
}

class SmallWidgetReceiver : BaseWidgetCraftReceiver(SmallWidgetGlance())
class WideWidgetReceiver : BaseWidgetCraftReceiver(WideWidgetGlance())
class TallWidgetReceiver : BaseWidgetCraftReceiver(TallWidgetGlance())
class LargeWidgetReceiver : BaseWidgetCraftReceiver(LargeWidgetGlance())
