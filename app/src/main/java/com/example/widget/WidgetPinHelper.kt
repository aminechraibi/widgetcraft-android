package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import com.example.WidgetCraftApp
import com.example.domain.model.WidgetSizePreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

enum class PinRequestResult {
    REQUESTED,
    UNSUPPORTED_LAUNCHER,
    FAILED
}

object WidgetPinHelper {
    private const val EXTRA_DESIGN_ID = "extra_design_id"
    private const val EXTRA_SIZE_PRESET = "extra_size_preset"

    fun isPinSupported(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val appWidgetManager = AppWidgetManager.getInstance(context)
        return appWidgetManager.isRequestPinAppWidgetSupported
    }

    fun requestPin(
        context: Context,
        designId: String,
        sizePreset: WidgetSizePreset
    ): PinRequestResult {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return PinRequestResult.UNSUPPORTED_LAUNCHER
        }
        val appWidgetManager = AppWidgetManager.getInstance(context)
        if (!appWidgetManager.isRequestPinAppWidgetSupported) {
            return PinRequestResult.UNSUPPORTED_LAUNCHER
        }

        val providerClass = when (sizePreset) {
            WidgetSizePreset.SMALL_2X2 -> SmallWidgetReceiver::class.java
            WidgetSizePreset.WIDE_4X2 -> WideWidgetReceiver::class.java
            WidgetSizePreset.TALL_2X4 -> TallWidgetReceiver::class.java
            WidgetSizePreset.LARGE_4X4 -> LargeWidgetReceiver::class.java
        }

        val callbackIntent = Intent(context, WidgetPinResultReceiver::class.java).apply {
            putExtra(EXTRA_DESIGN_ID, designId)
            putExtra(EXTRA_SIZE_PRESET, sizePreset.name)
        }

        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val successCallback = PendingIntent.getBroadcast(
            context,
            designId.hashCode(),
            callbackIntent,
            flags
        )

        return try {
            val accepted = appWidgetManager.requestPinAppWidget(
                ComponentName(context, providerClass),
                null,
                successCallback
            )
            if (accepted) PinRequestResult.REQUESTED else PinRequestResult.UNSUPPORTED_LAUNCHER
        } catch (_: Exception) {
            PinRequestResult.FAILED
        }
    }

    fun extractDesignId(intent: Intent): String? = intent.getStringExtra(EXTRA_DESIGN_ID)

    fun extractSizePreset(intent: Intent): WidgetSizePreset {
        val raw = intent.getStringExtra(EXTRA_SIZE_PRESET) ?: return WidgetSizePreset.WIDE_4X2
        return runCatching { WidgetSizePreset.valueOf(raw) }.getOrDefault(WidgetSizePreset.WIDE_4X2)
    }
}

class WidgetPinResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        val designId = WidgetPinHelper.extractDesignId(intent) ?: return
        val sizePreset = WidgetPinHelper.extractSizePreset(intent)

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return

        val pendingResult = goAsync()
        val app = context.applicationContext as? WidgetCraftApp
        if (app == null) {
            pendingResult.finish()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.container.repository.bindAppWidget(appWidgetId, designId, sizePreset)
                WidgetUpdateCoordinator.refreshAllPlacedWidgets(context)
                WidgetUpdateCoordinator.reconcilePeriodicSchedule(context)
            } finally {
                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "Widget added to home screen", Toast.LENGTH_SHORT).show()
                }
                pendingResult.finish()
            }
        }
    }
}
