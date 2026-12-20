package com.example.domain.model

import androidx.compose.ui.graphics.Color
import com.squareup.moshi.JsonClass

enum class WidgetSizePreset(
    val displayName: String,
    val gridLabel: String,
    val cellWidth: Int,
    val cellHeight: Int,
    val previewWidthDp: Int,
    val previewHeightDp: Int,
    val maxBitmapWidthPx: Int,
    val maxBitmapHeightPx: Int
) {
    SMALL_2X2("Small", "2×2", 2, 2, 168, 168, 360, 360),
    WIDE_4X2("Wide", "4×2", 4, 2, 332, 168, 680, 340),
    TALL_2X4("Tall", "2×4", 2, 4, 168, 320, 340, 680),
    LARGE_4X4("Large", "4×4", 4, 4, 332, 316, 680, 680)
}

enum class WidgetLayoutType(val displayName: String, val description: String) {
    COLUMN("Column", "Vertical stack of blocks"),
    ROW("Row", "Side-by-side horizontal split"),
    GRID("Grid", "Balanced 2-column bento grid"),
    CARD("Card", "Single hero card with footer"),
    STACK("Stack", "Layered hero with overlay chips"),
    LIST("List", "Compact scrollable feed rows"),
    ROTATING("Slider", "Auto-rotating content deck")
}

enum class WidgetBlockType(
    val displayName: String,
    val shortLabel: String,
    val defaultIconKey: String
) {
    CLOCK("Digital Clock", "Clock", "schedule"),
    WEATHER("Weather", "Weather", "wb_sunny"),
    TASK_LIST("Tasks", "Tasks", "check_circle"),
    UPCOMING_EVENTS("Upcoming Events", "Events", "event"),
    REMINDER("Reminder", "Reminder", "notifications"),
    CALENDAR("Calendar Mini", "Calendar", "calendar_month"),
    NOTE("Sticky Note", "Note", "sticky_note_2"),
    COUNTDOWN("Countdown", "Timer", "hourglass_top"),
    BATTERY("Battery Info", "Battery", "battery_charging_full"),
    IMAGE("Photo / Art", "Photo", "photo"),
    PROGRESS("Progress Ring", "Progress", "donut_large"),
    SLIDER_ITEM("Quote / Slide", "Slide", "view_carousel")
}

enum class WidgetFontFamily(val displayName: String) {
    SANS("Sans"),
    DISPLAY("Display"),
    MONO("Mono"),
    SERIF("Serif")
}

enum class WidgetActionType(val displayName: String) {
    OPEN_APP("Open WidgetCraft"),
    OPEN_EDITOR("Edit This Widget"),
    REFRESH_WIDGET("Refresh Data"),
    NEXT_SLIDE("Next Slide"),
    TOGGLE_TASK("Toggle First Task"),
    OPEN_CLOCK("Open Clock App"),
    OPEN_CALENDAR("Open Calendar")
}

enum class WidgetCategory(val displayName: String) {
    ALL("All"),
    PRODUCTIVITY("Focus"),
    TIME_WEATHER("Time & Weather"),
    LIFESTYLE("Lifestyle"),
    SYSTEM("System")
}

@JsonClass(generateAdapter = true)
data class WidgetStyleConfig(
    val backgroundColorHex: String = "#FFFFFF",
    val secondaryColorHex: String = "#EFF6FF",
    val useGradient: Boolean = true,
    val opacity: Float = 0.96f,
    val cornerRadiusDp: Int = 24,
    val borderWidthDp: Float = 1f,
    val borderColorHex: String = "#E2E8F0",
    val paddingDp: Int = 14,
    val itemSpacingDp: Int = 10,
    val textColorHex: String = "#0F172A",
    val mutedTextColorHex: String = "#64748B",
    val accentColorHex: String = "#2563EB",
    val fontFamily: WidgetFontFamily = WidgetFontFamily.SANS,
    val fontScale: Float = 1.0f,
    val showShadow: Boolean = true,
    val bundledImageKey: String? = null,
    val customImageUri: String? = null,
    val overlayDim: Float = 0.35f
)

@JsonClass(generateAdapter = true)
data class WidgetBlock(
    val id: String,
    val type: WidgetBlockType,
    val title: String,
    val subtitle: String = "",
    val iconKey: String = type.defaultIconKey,
    val actionType: WidgetActionType = WidgetActionType.OPEN_APP,
    val maxItems: Int = 3,
    val showIcon: Boolean = true,
    val showBadge: Boolean = true,
    val accentOverrideHex: String? = null,
    val progressPercent: Int = 68,
    val noteBody: String = "Ship the clean design system before Friday.",
    val targetEpochMillis: Long = System.currentTimeMillis() + 14L * 24 * 60 * 60 * 1000,
    val sliderItems: List<String> = listOf(
        "Small consistent steps build remarkable work.",
        "Focus on clarity before complexity.",
        "Protect your deep work block today."
    )
)

data class WidgetDesign(
    val id: String,
    val name: String,
    val category: WidgetCategory,
    val sizePreset: WidgetSizePreset,
    val layoutType: WidgetLayoutType,
    val refreshIntervalMinutes: Int, // 0 = manual only, >=15 = Android WorkManager periodic
    val autoRotateMinutes: Int, // 0 = off, >=15 for Android battery compliance
    val style: WidgetStyleConfig,
    val blocks: List<WidgetBlock>,
    val isTemplate: Boolean = false,
    val currentSlideIndex: Int = 0,
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val revision: Int = 1
)

fun parseColorSafe(hex: String, fallback: Color = Color(0xFF2563EB)): Color {
    return try {
        val cleaned = hex.trim().removePrefix("#")
        val parsed = when (cleaned.length) {
            6 -> 0xFF000000L or cleaned.toLong(16)
            8 -> cleaned.toLong(16)
            else -> return fallback
        }
        Color(parsed.toInt())
    } catch (_: IllegalArgumentException) {
        fallback
    }
}

fun parseAndroidColorSafe(hex: String, fallback: Int = android.graphics.Color.WHITE): Int {
    return try {
        android.graphics.Color.parseColor(hex.trim())
    } catch (_: IllegalArgumentException) {
        fallback
    }
}

fun applyAlpha(color: Color, alpha: Float): Color {
    return color.copy(alpha = (color.alpha * alpha).coerceIn(0f, 1f))
}

fun applyAlphaInt(argb: Int, alpha: Float): Int {
    val a = (android.graphics.Color.alpha(argb) * alpha.coerceIn(0f, 1f)).toInt().coerceIn(0, 255)
    return android.graphics.Color.argb(
        a,
        android.graphics.Color.red(argb),
        android.graphics.Color.green(argb),
        android.graphics.Color.blue(argb)
    )
}
