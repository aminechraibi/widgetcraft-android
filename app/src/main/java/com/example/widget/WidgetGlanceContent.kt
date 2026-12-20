package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.Action
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.data.repository.WidgetSnapshotBundle
import com.example.domain.model.WidgetActionType
import com.example.domain.model.WidgetBlock
import com.example.domain.model.WidgetBlockType
import com.example.domain.model.WidgetDesign
import com.example.domain.model.WidgetFontFamily
import com.example.domain.model.WidgetLayoutType
import com.example.domain.model.applyAlpha
import com.example.domain.model.parseColorSafe
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max

@Composable
fun GlanceWidgetRoot(
    design: WidgetDesign,
    snapshot: WidgetSnapshotBundle,
    backgroundBitmap: Bitmap?
) {
    val context = LocalContext.current
    val style = design.style
    val bgColor = applyAlpha(parseColorSafe(style.backgroundColorHex, Color.White), style.opacity)
    val textColor = parseColorSafe(style.textColorHex, Color(0xFF0F172A))
    val mutedColor = parseColorSafe(style.mutedTextColorHex, Color(0xFF64748B))
    val accentColor = parseColorSafe(style.accentColorHex, Color(0xFF2563EB))
    val borderColor = parseColorSafe(style.borderColorHex, Color(0xFFE2E8F0))
    val glanceFont = when (style.fontFamily) {
        WidgetFontFamily.MONO -> FontFamily.Monospace
        WidgetFontFamily.SERIF -> FontFamily.Serif
        else -> FontFamily.SansSerif
    }

    val radius = style.cornerRadiusDp.coerceIn(0, 32).dp
    val pad = style.paddingDp.coerceIn(6, 24).dp
    val spacing = style.itemSpacingDp.coerceIn(4, 18).dp
    val rootClick = resolveGlanceAction(design, design.blocks.firstOrNull()?.actionType ?: WidgetActionType.OPEN_APP, null)

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(radius)
            .background(if (style.borderWidthDp > 0.2f && backgroundBitmap == null) borderColor else bgColor)
            .clickable(rootClick)
    ) {
        if (backgroundBitmap != null) {
            Image(
                provider = ImageProvider(backgroundBitmap),
                contentDescription = design.name,
                modifier = GlanceModifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Subtle dim scrim for text readability over photo backgrounds
            if (style.overlayDim > 0.02f) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = style.overlayDim.coerceIn(0f, 0.75f)))
                ) {}
            }
        } else {
            val inset = style.borderWidthDp.coerceIn(0f, 3f).dp
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(inset)
                    .cornerRadius((style.cornerRadiusDp - 1).coerceAtLeast(0).dp)
                    .background(bgColor)
            ) {}
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .padding(pad)
        ) {
            val blocks = design.blocks
            if (blocks.isEmpty()) {
                Text(
                    text = design.name,
                    style = TextStyle(
                        color = ColorProvider(textColor),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = glanceFont
                    )
                )
            } else {
                when (design.layoutType) {
                    WidgetLayoutType.ROW -> {
                        Row(
                            modifier = GlanceModifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            blocks.take(3).forEachIndexed { index, block ->
                                if (index > 0) Spacer(modifier = GlanceModifier.width(spacing))
                                Box(modifier = GlanceModifier.defaultWeight().fillMaxHeight()) {
                                    GlanceBlockCard(
                                        design = design,
                                        block = block,
                                        snapshot = snapshot,
                                        textColor = textColor,
                                        mutedColor = mutedColor,
                                        accentColor = accentColor,
                                        fontFamily = glanceFont,
                                        scale = style.fontScale,
                                        isOverlayPhoto = backgroundBitmap != null
                                    )
                                }
                            }
                        }
                    }

                    WidgetLayoutType.GRID -> {
                        val rows = blocks.take(4).chunked(2)
                        rows.forEachIndexed { rowIdx, rowBlocks ->
                            if (rowIdx > 0) Spacer(modifier = GlanceModifier.height(spacing))
                            Row(
                                modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                                verticalAlignment = Alignment.Top
                            ) {
                                rowBlocks.forEachIndexed { colIdx, block ->
                                    if (colIdx > 0) Spacer(modifier = GlanceModifier.width(spacing))
                                    Box(modifier = GlanceModifier.defaultWeight().fillMaxHeight()) {
                                        GlanceBlockCard(
                                            design = design,
                                            block = block,
                                            snapshot = snapshot,
                                            textColor = textColor,
                                            mutedColor = mutedColor,
                                            accentColor = accentColor,
                                            fontFamily = glanceFont,
                                            scale = style.fontScale,
                                            isOverlayPhoto = backgroundBitmap != null
                                        )
                                    }
                                }
                                if (rowBlocks.size == 1) {
                                    Spacer(modifier = GlanceModifier.defaultWeight())
                                }
                            }
                        }
                    }

                    WidgetLayoutType.ROTATING -> {
                        val activeBlock = blocks.firstOrNull { it.type == WidgetBlockType.SLIDER_ITEM } ?: blocks.first()
                        val items = activeBlock.sliderItems.ifEmpty { listOf(activeBlock.noteBody) }
                        val idx = design.currentSlideIndex % items.size
                        Column(
                            modifier = GlanceModifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeBlock.title.uppercase(Locale.getDefault()),
                                style = TextStyle(
                                    color = ColorProvider(accentColor),
                                    fontSize = (10f * style.fontScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = glanceFont
                                ),
                                maxLines = 1
                            )
                            Spacer(modifier = GlanceModifier.height(6.dp))
                            Text(
                                text = items[idx],
                                style = TextStyle(
                                    color = ColorProvider(textColor),
                                    fontSize = (16f * style.fontScale).sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = glanceFont
                                ),
                                maxLines = 3
                            )
                            Spacer(modifier = GlanceModifier.defaultWeight())
                            Row(
                                modifier = GlanceModifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${idx + 1} / ${items.size}",
                                    style = TextStyle(
                                        color = ColorProvider(mutedColor),
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                )
                                Spacer(modifier = GlanceModifier.defaultWeight())
                                Text(
                                    text = "Next →",
                                    style = TextStyle(
                                        color = ColorProvider(accentColor),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = GlanceModifier
                                        .clickable(
                                            actionRunCallback<NextSlideWidgetAction>(
                                                actionParametersOf(ActionParamDesignId to design.id)
                                            )
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    else -> {
                        blocks.take(4).forEachIndexed { idx, block ->
                            if (idx > 0) Spacer(modifier = GlanceModifier.height(spacing))
                            GlanceBlockCard(
                                design = design,
                                block = block,
                                snapshot = snapshot,
                                textColor = textColor,
                                mutedColor = mutedColor,
                                accentColor = accentColor,
                                fontFamily = glanceFont,
                                scale = style.fontScale,
                                isOverlayPhoto = backgroundBitmap != null
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlanceBlockCard(
    design: WidgetDesign,
    block: WidgetBlock,
    snapshot: WidgetSnapshotBundle,
    textColor: Color,
    mutedColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    scale: Float,
    isOverlayPhoto: Boolean
) {
    val blockAccent = block.accentOverrideHex?.let { parseColorSafe(it, accentColor) } ?: accentColor
    val surfaceTint = if (isOverlayPhoto) {
        Color.Black.copy(alpha = 0.22f)
    } else {
        blockAccent.copy(alpha = 0.06f)
    }

    val clickAction = resolveGlanceAction(design, block.actionType, snapshot.tasks.firstOrNull { !it.isDone }?.id)

    Column(
        modifier = GlanceModifier
            .fillMaxWidth()
            .cornerRadius(12.dp)
            .background(surfaceTint)
            .padding(8.dp)
            .clickable(clickAction)
    ) {
        when (block.type) {
            WidgetBlockType.CLOCK -> {
                val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                val dateStr = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
                Text(
                    text = block.title.uppercase(Locale.getDefault()),
                    style = TextStyle(
                        color = ColorProvider(blockAccent),
                        fontSize = (9f * scale).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Text(
                    text = timeStr,
                    style = TextStyle(
                        color = ColorProvider(textColor),
                        fontSize = (28f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily
                    ),
                    maxLines = 1
                )
                Text(
                    text = dateStr,
                    style = TextStyle(
                        color = ColorProvider(mutedColor),
                        fontSize = (11f * scale).sp
                    ),
                    maxLines = 1
                )
            }

            WidgetBlockType.WEATHER -> {
                val w = snapshot.weather
                Text(
                    text = w?.cityName ?: block.title,
                    style = TextStyle(
                        color = ColorProvider(mutedColor),
                        fontSize = (10f * scale).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Text(
                    text = w?.displayTemp() ?: "—°",
                    style = TextStyle(
                        color = ColorProvider(textColor),
                        fontSize = (26f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily
                    ),
                    maxLines = 1
                )
                Text(
                    text = w?.let { "${it.conditionLabel} · H:${it.displayTemp(it.highC)}" } ?: "Tap to refresh",
                    style = TextStyle(
                        color = ColorProvider(blockAccent),
                        fontSize = (10f * scale).sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1
                )
            }

            WidgetBlockType.TASK_LIST -> {
                Text(
                    text = block.title,
                    style = TextStyle(
                        color = ColorProvider(blockAccent),
                        fontSize = (10f * scale).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                val items = snapshot.tasks.take(block.maxItems.coerceIn(1, 4))
                if (items.isEmpty()) {
                    Text(
                        text = "All clear!",
                        style = TextStyle(color = ColorProvider(mutedColor), fontSize = (11f * scale).sp)
                    )
                } else {
                    items.forEach { task ->
                        val mark = if (task.isDone) "✓" else "○"
                        Text(
                            text = "$mark ${task.title}",
                            style = TextStyle(
                                color = ColorProvider(if (task.isDone) mutedColor else textColor),
                                fontSize = (11f * scale).sp
                            ),
                            maxLines = 1,
                            modifier = GlanceModifier
                                .padding(vertical = 1.dp)
                                .clickable(
                                    actionRunCallback<ToggleTaskWidgetAction>(
                                        actionParametersOf(ActionParamTaskId to task.id)
                                    )
                                )
                        )
                    }
                }
            }

            WidgetBlockType.UPCOMING_EVENTS -> {
                Text(
                    text = block.title,
                    style = TextStyle(
                        color = ColorProvider(blockAccent),
                        fontSize = (10f * scale).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.height(3.dp))
                snapshot.events.take(block.maxItems.coerceIn(1, 3)).forEach { ev ->
                    Text(
                        text = "${ev.timeLabel} · ${ev.title}",
                        style = TextStyle(
                            color = ColorProvider(textColor),
                            fontSize = (11f * scale).sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                }
            }

            WidgetBlockType.REMINDER -> {
                Text(
                    text = block.title,
                    style = TextStyle(
                        color = ColorProvider(blockAccent),
                        fontSize = (10f * scale).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                snapshot.reminders.take(block.maxItems.coerceIn(1, 3)).forEach { rem ->
                    Text(
                        text = "• ${rem.title}",
                        style = TextStyle(color = ColorProvider(textColor), fontSize = (11f * scale).sp),
                        maxLines = 1
                    )
                }
            }

            WidgetBlockType.CALENDAR -> {
                val cal = Calendar.getInstance()
                val month = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
                val dayNum = cal.get(Calendar.DAY_OF_MONTH)
                val dayName = SimpleDateFormat("EEEE", Locale.getDefault()).format(cal.time)
                Text(
                    text = month.uppercase(Locale.getDefault()),
                    style = TextStyle(
                        color = ColorProvider(blockAccent),
                        fontSize = (9f * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "$dayNum",
                    style = TextStyle(
                        color = ColorProvider(textColor),
                        fontSize = (28f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily
                    )
                )
                Text(
                    text = dayName,
                    style = TextStyle(color = ColorProvider(mutedColor), fontSize = (11f * scale).sp)
                )
            }

            WidgetBlockType.NOTE -> {
                val body = snapshot.notes.firstOrNull()?.body ?: block.noteBody
                Text(
                    text = block.title,
                    style = TextStyle(
                        color = ColorProvider(blockAccent),
                        fontSize = (10f * scale).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.height(3.dp))
                Text(
                    text = body,
                    style = TextStyle(
                        color = ColorProvider(textColor),
                        fontSize = (12f * scale).sp,
                        fontFamily = fontFamily
                    ),
                    maxLines = 4
                )
            }

            WidgetBlockType.COUNTDOWN -> {
                val cd = snapshot.countdowns.firstOrNull()
                val target = cd?.targetEpochMillis ?: block.targetEpochMillis
                val title = cd?.title ?: block.title
                val days = max(0L, TimeUnit.MILLISECONDS.toDays(target - System.currentTimeMillis()))
                Text(
                    text = title.uppercase(Locale.getDefault()),
                    style = TextStyle(
                        color = ColorProvider(blockAccent),
                        fontSize = (9f * scale).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Text(
                    text = "$days d",
                    style = TextStyle(
                        color = ColorProvider(textColor),
                        fontSize = (28f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                )
                Text(
                    text = if (days == 0L) "Today!" else "remaining",
                    style = TextStyle(color = ColorProvider(mutedColor), fontSize = (10f * scale).sp)
                )
            }

            WidgetBlockType.BATTERY -> {
                val bat = snapshot.battery
                Text(
                    text = block.title.uppercase(Locale.getDefault()),
                    style = TextStyle(
                        color = ColorProvider(blockAccent),
                        fontSize = (9f * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "${bat.percent}%",
                    style = TextStyle(
                        color = ColorProvider(textColor),
                        fontSize = (24f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                LinearProgressIndicator(
                    progress = (bat.percent / 100f).coerceIn(0f, 1f),
                    modifier = GlanceModifier.fillMaxWidth().height(6.dp),
                    color = ColorProvider(blockAccent),
                    backgroundColor = ColorProvider(blockAccent.copy(alpha = 0.2f))
                )
                Spacer(modifier = GlanceModifier.height(3.dp))
                Text(
                    text = bat.statusLabel,
                    style = TextStyle(color = ColorProvider(mutedColor), fontSize = (10f * scale).sp)
                )
            }

            WidgetBlockType.PROGRESS -> {
                val pct = block.progressPercent.coerceIn(0, 100)
                Text(
                    text = block.title,
                    style = TextStyle(
                        color = ColorProvider(blockAccent),
                        fontSize = (10f * scale).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Text(
                    text = "$pct%",
                    style = TextStyle(
                        color = ColorProvider(textColor),
                        fontSize = (22f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                )
                LinearProgressIndicator(
                    progress = pct / 100f,
                    modifier = GlanceModifier.fillMaxWidth().height(6.dp),
                    color = ColorProvider(blockAccent),
                    backgroundColor = ColorProvider(blockAccent.copy(alpha = 0.2f))
                )
                if (block.subtitle.isNotBlank()) {
                    Text(
                        text = block.subtitle,
                        style = TextStyle(color = ColorProvider(mutedColor), fontSize = (10f * scale).sp),
                        maxLines = 1
                    )
                }
            }

            WidgetBlockType.SLIDER_ITEM -> {
                val items = block.sliderItems.ifEmpty { listOf(block.noteBody) }
                val idx = design.currentSlideIndex % items.size
                Text(
                    text = block.title,
                    style = TextStyle(
                        color = ColorProvider(blockAccent),
                        fontSize = (10f * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = items[idx],
                    style = TextStyle(
                        color = ColorProvider(textColor),
                        fontSize = (12f * scale).sp,
                        fontFamily = fontFamily
                    ),
                    maxLines = 3
                )
            }

            WidgetBlockType.IMAGE -> {
                if (!isOverlayPhoto) {
                    Text(
                        text = block.title,
                        style = TextStyle(
                            color = ColorProvider(textColor),
                            fontSize = (12f * scale).sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private fun resolveGlanceAction(
    design: WidgetDesign,
    actionType: WidgetActionType,
    firstTaskId: String?
): Action {
    return when (actionType) {
        WidgetActionType.OPEN_APP -> actionStartActivity<MainActivity>()
        WidgetActionType.OPEN_EDITOR -> actionStartActivity<MainActivity>(
            actionParametersOf(ActionParamDesignId to design.id)
        )
        WidgetActionType.REFRESH_WIDGET -> actionRunCallback<RefreshWidgetDataAction>()
        WidgetActionType.NEXT_SLIDE -> actionRunCallback<NextSlideWidgetAction>(
            actionParametersOf(ActionParamDesignId to design.id)
        )
        WidgetActionType.TOGGLE_TASK -> actionRunCallback<ToggleTaskWidgetAction>(
            if (firstTaskId != null) actionParametersOf(ActionParamTaskId to firstTaskId) else actionParametersOf()
        )
        WidgetActionType.OPEN_CLOCK -> actionRunCallback<OpenClockWidgetAction>()
        WidgetActionType.OPEN_CALENDAR -> actionRunCallback<OpenCalendarWidgetAction>()
    }
}
