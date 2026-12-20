package com.example.data.templates

import com.example.domain.model.WidgetActionType
import com.example.domain.model.WidgetBlock
import com.example.domain.model.WidgetBlockType
import com.example.domain.model.WidgetCategory
import com.example.domain.model.WidgetDesign
import com.example.domain.model.WidgetFontFamily
import com.example.domain.model.WidgetLayoutType
import com.example.domain.model.WidgetSizePreset
import com.example.domain.model.WidgetStyleConfig
import java.util.concurrent.TimeUnit

object TemplateCatalog {
    private val now = System.currentTimeMillis()

    val templates: List<WidgetDesign> = listOf(
        WidgetDesign(
            id = "tpl_morning_bento",
            name = "Morning Focus Bento",
            category = WidgetCategory.PRODUCTIVITY,
            sizePreset = WidgetSizePreset.WIDE_4X2,
            layoutType = WidgetLayoutType.GRID,
            refreshIntervalMinutes = 30,
            autoRotateMinutes = 0,
            style = WidgetStyleConfig(
                backgroundColorHex = "#FFFFFF",
                secondaryColorHex = "#EFF6FF",
                useGradient = true,
                opacity = 0.96f,
                cornerRadiusDp = 24,
                borderWidthDp = 1f,
                borderColorHex = "#DBEAFE",
                paddingDp = 14,
                itemSpacingDp = 10,
                textColorHex = "#0F172A",
                mutedTextColorHex = "#64748B",
                accentColorHex = "#2563EB",
                fontFamily = WidgetFontFamily.DISPLAY
            ),
            blocks = listOf(
                WidgetBlock(
                    id = "b_clock",
                    type = WidgetBlockType.CLOCK,
                    title = "Today",
                    actionType = WidgetActionType.OPEN_CLOCK
                ),
                WidgetBlock(
                    id = "b_tasks",
                    type = WidgetBlockType.TASK_LIST,
                    title = "Top Tasks",
                    maxItems = 3,
                    actionType = WidgetActionType.TOGGLE_TASK
                )
            ),
            isTemplate = true
        ),
        WidgetDesign(
            id = "tpl_minimal_clock",
            name = "Editorial Clock",
            category = WidgetCategory.TIME_WEATHER,
            sizePreset = WidgetSizePreset.SMALL_2X2,
            layoutType = WidgetLayoutType.CARD,
            refreshIntervalMinutes = 0,
            autoRotateMinutes = 0,
            style = WidgetStyleConfig(
                backgroundColorHex = "#F8FAFC",
                secondaryColorHex = "#E0E7FF",
                useGradient = true,
                opacity = 0.95f,
                cornerRadiusDp = 28,
                borderWidthDp = 1.5f,
                borderColorHex = "#C7D2FE",
                paddingDp = 16,
                itemSpacingDp = 8,
                textColorHex = "#1E293B",
                mutedTextColorHex = "#475569",
                accentColorHex = "#4F46E5",
                fontFamily = WidgetFontFamily.DISPLAY
            ),
            blocks = listOf(
                WidgetBlock(
                    id = "b_edit_clock",
                    type = WidgetBlockType.CLOCK,
                    title = "Local Time",
                    subtitle = "Event-driven",
                    actionType = WidgetActionType.OPEN_CLOCK
                )
            ),
            isTemplate = true
        ),
        WidgetDesign(
            id = "tpl_weather_strip",
            name = "Skyline Weather",
            category = WidgetCategory.TIME_WEATHER,
            sizePreset = WidgetSizePreset.WIDE_4X2,
            layoutType = WidgetLayoutType.ROW,
            refreshIntervalMinutes = 60,
            autoRotateMinutes = 0,
            style = WidgetStyleConfig(
                backgroundColorHex = "#E0F2FE",
                secondaryColorHex = "#F8FAFC",
                useGradient = true,
                opacity = 0.96f,
                cornerRadiusDp = 24,
                borderWidthDp = 1f,
                borderColorHex = "#BAE6FD",
                paddingDp = 16,
                itemSpacingDp = 12,
                textColorHex = "#0C4A6E",
                mutedTextColorHex = "#0369A1",
                accentColorHex = "#0284C7",
                fontFamily = WidgetFontFamily.SANS
            ),
            blocks = listOf(
                WidgetBlock(
                    id = "b_weather",
                    type = WidgetBlockType.WEATHER,
                    title = "Weather",
                    actionType = WidgetActionType.REFRESH_WIDGET
                ),
                WidgetBlock(
                    id = "b_battery",
                    type = WidgetBlockType.BATTERY,
                    title = "Device Power",
                    actionType = WidgetActionType.REFRESH_WIDGET
                )
            ),
            isTemplate = true
        ),
        WidgetDesign(
            id = "tpl_daily_command",
            name = "Daily Command Hub",
            category = WidgetCategory.PRODUCTIVITY,
            sizePreset = WidgetSizePreset.LARGE_4X4,
            layoutType = WidgetLayoutType.GRID,
            refreshIntervalMinutes = 30,
            autoRotateMinutes = 0,
            style = WidgetStyleConfig(
                backgroundColorHex = "#FFFFFF",
                secondaryColorHex = "#F1F5F9",
                useGradient = true,
                opacity = 0.98f,
                cornerRadiusDp = 26,
                borderWidthDp = 1f,
                borderColorHex = "#E2E8F0",
                paddingDp = 14,
                itemSpacingDp = 10,
                textColorHex = "#0F172A",
                mutedTextColorHex = "#64748B",
                accentColorHex = "#2563EB",
                fontFamily = WidgetFontFamily.SANS
            ),
            blocks = listOf(
                WidgetBlock(
                    id = "b_hub_clock",
                    type = WidgetBlockType.CLOCK,
                    title = "Clock"
                ),
                WidgetBlock(
                    id = "b_hub_weather",
                    type = WidgetBlockType.WEATHER,
                    title = "Weather"
                ),
                WidgetBlock(
                    id = "b_hub_tasks",
                    type = WidgetBlockType.TASK_LIST,
                    title = "Focus List",
                    maxItems = 3,
                    actionType = WidgetActionType.TOGGLE_TASK
                ),
                WidgetBlock(
                    id = "b_hub_events",
                    type = WidgetBlockType.UPCOMING_EVENTS,
                    title = "Up Next",
                    maxItems = 2,
                    actionType = WidgetActionType.OPEN_CALENDAR
                )
            ),
            isTemplate = true
        ),
        WidgetDesign(
            id = "tpl_countdown_coral",
            name = "Launch Countdown",
            category = WidgetCategory.LIFESTYLE,
            sizePreset = WidgetSizePreset.SMALL_2X2,
            layoutType = WidgetLayoutType.CARD,
            refreshIntervalMinutes = 60,
            autoRotateMinutes = 0,
            style = WidgetStyleConfig(
                backgroundColorHex = "#FFF7ED",
                secondaryColorHex = "#FFEDD5",
                useGradient = true,
                opacity = 0.98f,
                cornerRadiusDp = 24,
                borderWidthDp = 1f,
                borderColorHex = "#FED7AA",
                paddingDp = 16,
                itemSpacingDp = 8,
                textColorHex = "#7C2D12",
                mutedTextColorHex = "#9A3412",
                accentColorHex = "#EA580C",
                fontFamily = WidgetFontFamily.MONO
            ),
            blocks = listOf(
                WidgetBlock(
                    id = "b_cd",
                    type = WidgetBlockType.COUNTDOWN,
                    title = "Launch Day",
                    targetEpochMillis = now + TimeUnit.DAYS.toMillis(18)
                )
            ),
            isTemplate = true
        ),
        WidgetDesign(
            id = "tpl_photo_postcard",
            name = "Coastal Postcard",
            category = WidgetCategory.LIFESTYLE,
            sizePreset = WidgetSizePreset.SMALL_2X2,
            layoutType = WidgetLayoutType.STACK,
            refreshIntervalMinutes = 0,
            autoRotateMinutes = 0,
            style = WidgetStyleConfig(
                backgroundColorHex = "#0F172A",
                secondaryColorHex = "#1E293B",
                useGradient = false,
                opacity = 1.0f,
                cornerRadiusDp = 26,
                borderWidthDp = 1f,
                borderColorHex = "#FFFFFF",
                paddingDp = 14,
                itemSpacingDp = 6,
                textColorHex = "#FFFFFF",
                mutedTextColorHex = "#E2E8F0",
                accentColorHex = "#38BDF8",
                fontFamily = WidgetFontFamily.SERIF,
                bundledImageKey = "coastal",
                overlayDim = 0.28f
            ),
            blocks = listOf(
                WidgetBlock(
                    id = "b_photo_clock",
                    type = WidgetBlockType.CLOCK,
                    title = "Quiet Morning"
                ),
                WidgetBlock(
                    id = "b_photo_note",
                    type = WidgetBlockType.IMAGE,
                    title = "Coastline"
                )
            ),
            isTemplate = true
        ),
        WidgetDesign(
            id = "tpl_sticky_serif",
            name = "Warm Editorial Note",
            category = WidgetCategory.LIFESTYLE,
            sizePreset = WidgetSizePreset.WIDE_4X2,
            layoutType = WidgetLayoutType.CARD,
            refreshIntervalMinutes = 0,
            autoRotateMinutes = 0,
            style = WidgetStyleConfig(
                backgroundColorHex = "#FEF9EC",
                secondaryColorHex = "#FDE68A",
                useGradient = false,
                opacity = 0.98f,
                cornerRadiusDp = 22,
                borderWidthDp = 1f,
                borderColorHex = "#FCD34D",
                paddingDp = 16,
                itemSpacingDp = 8,
                textColorHex = "#451A03",
                mutedTextColorHex = "#92400E",
                accentColorHex = "#D97706",
                fontFamily = WidgetFontFamily.SERIF
            ),
            blocks = listOf(
                WidgetBlock(
                    id = "b_note",
                    type = WidgetBlockType.NOTE,
                    title = "Daily Intention",
                    noteBody = "Keep your morning calm, choose one meaningful milestone, and finish it cleanly."
                )
            ),
            isTemplate = true
        ),
        WidgetDesign(
            id = "tpl_tall_agenda",
            name = "Tall Calendar & Agenda",
            category = WidgetCategory.PRODUCTIVITY,
            sizePreset = WidgetSizePreset.TALL_2X4,
            layoutType = WidgetLayoutType.COLUMN,
            refreshIntervalMinutes = 30,
            autoRotateMinutes = 0,
            style = WidgetStyleConfig(
                backgroundColorHex = "#FFFFFF",
                secondaryColorHex = "#ECFDF5",
                useGradient = true,
                opacity = 0.97f,
                cornerRadiusDp = 24,
                borderWidthDp = 1f,
                borderColorHex = "#A7F3D0",
                paddingDp = 14,
                itemSpacingDp = 12,
                textColorHex = "#064E3B",
                mutedTextColorHex = "#047857",
                accentColorHex = "#059669",
                fontFamily = WidgetFontFamily.SANS
            ),
            blocks = listOf(
                WidgetBlock(
                    id = "b_cal",
                    type = WidgetBlockType.CALENDAR,
                    title = "This Month",
                    actionType = WidgetActionType.OPEN_CALENDAR
                ),
                WidgetBlock(
                    id = "b_ev",
                    type = WidgetBlockType.UPCOMING_EVENTS,
                    title = "Upcoming",
                    maxItems = 3,
                    actionType = WidgetActionType.OPEN_CALENDAR
                ),
                WidgetBlock(
                    id = "b_rem",
                    type = WidgetBlockType.REMINDER,
                    title = "Reminders",
                    maxItems = 2
                )
            ),
            isTemplate = true
        ),
        WidgetDesign(
            id = "tpl_system_vital",
            name = "Battery & Sprint Goal",
            category = WidgetCategory.SYSTEM,
            sizePreset = WidgetSizePreset.WIDE_4X2,
            layoutType = WidgetLayoutType.ROW,
            refreshIntervalMinutes = 30,
            autoRotateMinutes = 0,
            style = WidgetStyleConfig(
                backgroundColorHex = "#F8FAFC",
                secondaryColorHex = "#ECFDF5",
                useGradient = true,
                opacity = 0.96f,
                cornerRadiusDp = 22,
                borderWidthDp = 1f,
                borderColorHex = "#CBD5E1",
                paddingDp = 14,
                itemSpacingDp = 12,
                textColorHex = "#0F172A",
                mutedTextColorHex = "#475569",
                accentColorHex = "#059669",
                fontFamily = WidgetFontFamily.MONO
            ),
            blocks = listOf(
                WidgetBlock(
                    id = "b_sys_bat",
                    type = WidgetBlockType.BATTERY,
                    title = "Power",
                    actionType = WidgetActionType.REFRESH_WIDGET
                ),
                WidgetBlock(
                    id = "b_sys_prog",
                    type = WidgetBlockType.PROGRESS,
                    title = "Weekly Goal",
                    subtitle = "4 of 6 completed",
                    progressPercent = 72
                )
            ),
            isTemplate = true
        ),
        WidgetDesign(
            id = "tpl_quote_slider",
            name = "Auto-Rotating Deck",
            category = WidgetCategory.LIFESTYLE,
            sizePreset = WidgetSizePreset.WIDE_4X2,
            layoutType = WidgetLayoutType.ROTATING,
            refreshIntervalMinutes = 30,
            autoRotateMinutes = 15,
            style = WidgetStyleConfig(
                backgroundColorHex = "#F5F3FF",
                secondaryColorHex = "#FFFFFF",
                useGradient = true,
                opacity = 0.98f,
                cornerRadiusDp = 24,
                borderWidthDp = 1f,
                borderColorHex = "#DDD6FE",
                paddingDp = 16,
                itemSpacingDp = 10,
                textColorHex = "#2E1065",
                mutedTextColorHex = "#6D28D9",
                accentColorHex = "#7C3AED",
                fontFamily = WidgetFontFamily.SERIF
            ),
            blocks = listOf(
                WidgetBlock(
                    id = "b_slide",
                    type = WidgetBlockType.SLIDER_ITEM,
                    title = "Daily Spark",
                    actionType = WidgetActionType.NEXT_SLIDE,
                    sliderItems = listOf(
                        "Simplicity is the highest form of clarity.",
                        "Ship small improvements every single day.",
                        "Quiet focus beats frantic multitasking."
                    )
                )
            ),
            isTemplate = true
        )
    )

    fun getInitialStarterWidgets(): List<WidgetDesign> {
        return listOf(
            templates[0].copy(
                id = "custom_starter_focus",
                name = "Morning Focus Bento",
                isTemplate = false,
                updatedAtMillis = now
            ),
            templates[2].copy(
                id = "custom_starter_weather",
                name = "Skyline Weather",
                isTemplate = false,
                updatedAtMillis = now - 60_000L
            ),
            templates[5].copy(
                id = "custom_starter_postcard",
                name = "Coastal Postcard",
                isTemplate = false,
                updatedAtMillis = now - 120_000L
            )
        )
    }
}
