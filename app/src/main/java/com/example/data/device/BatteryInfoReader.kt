package com.example.data.device

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.example.domain.model.BatterySnapshot

/**
 * Zero-service, event-driven battery reader using the sticky ACTION_BATTERY_CHANGED broadcast.
 */
object BatteryInfoReader {
    fun readSnapshot(context: Context): BatterySnapshot {
        val intent = context.applicationContext.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        ) ?: return BatterySnapshot(
            percent = 0,
            isCharging = false,
            temperatureC = 0f,
            statusLabel = "Unknown"
        )

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val percent = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 0

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val rawTemp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
        val tempC = rawTemp / 10f

        val label = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "On Battery"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Plugged In"
            else -> "Normal"
        }

        return BatterySnapshot(
            percent = percent.coerceIn(0, 100),
            isCharging = isCharging,
            temperatureC = tempC,
            statusLabel = label
        )
    }
}
