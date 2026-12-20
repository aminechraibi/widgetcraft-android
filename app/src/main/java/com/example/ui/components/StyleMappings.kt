package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.domain.model.WidgetBlockType
import com.example.domain.model.WidgetFontFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily

fun iconForKey(key: String): ImageVector = when (key) {
    "schedule" -> Icons.Rounded.Schedule
    "wb_sunny" -> Icons.Rounded.WbSunny
    "check_circle" -> Icons.Rounded.CheckCircle
    "event" -> Icons.Rounded.Event
    "notifications" -> Icons.Rounded.Notifications
    "calendar_month" -> Icons.Rounded.CalendarMonth
    "sticky_note_2" -> Icons.Rounded.StickyNote2
    "hourglass_top" -> Icons.Rounded.HourglassTop
    "battery_charging_full" -> Icons.Rounded.BatteryChargingFull
    "photo" -> Icons.Rounded.Photo
    "donut_large" -> Icons.Rounded.DonutLarge
    "view_carousel" -> Icons.Rounded.ViewCarousel
    else -> Icons.Rounded.Widgets
}

fun iconForBlockType(type: WidgetBlockType): ImageVector = iconForKey(type.defaultIconKey)

fun iconForWeatherCode(code: Int): ImageVector = when (code) {
    0, 1 -> Icons.Rounded.WbSunny
    2 -> Icons.Rounded.WbCloudy
    3, 45, 48 -> Icons.Rounded.Cloud
    51, 53, 55, 61, 63, 65, 80, 81, 82 -> Icons.Rounded.Grain
    95, 96, 99 -> Icons.Rounded.Thunderstorm
    else -> Icons.Rounded.WbCloudy
}

fun composeFontFor(family: WidgetFontFamily) = when (family) {
    WidgetFontFamily.SANS -> PlusJakartaSansFamily
    WidgetFontFamily.DISPLAY -> SpaceGroteskFamily
    WidgetFontFamily.MONO -> JetBrainsMonoFamily
    WidgetFontFamily.SERIF -> PlayfairDisplayFamily
}

val AvailableIconKeys = listOf(
    "schedule", "wb_sunny", "check_circle", "event",
    "notifications", "calendar_month", "sticky_note_2",
    "hourglass_top", "battery_charging_full", "photo",
    "donut_large", "view_carousel"
)

val StudioColorSwatches = listOf(
    "#FFFFFF", "#F8FAFC", "#EFF6FF", "#E0F2FE",
    "#ECFDF5", "#FEF9EC", "#FFF7ED", "#F5F3FF",
    "#1E293B", "#0F172A", "#2563EB", "#4F46E5",
    "#0284C7", "#059669", "#D97706", "#EA580C",
    "#7C3AED", "#DC2626"
)
