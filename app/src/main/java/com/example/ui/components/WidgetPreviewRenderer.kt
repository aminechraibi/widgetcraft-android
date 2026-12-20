package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.domain.model.BatterySnapshot
import com.example.domain.model.CachedWeather
import com.example.domain.model.CountdownItem
import com.example.domain.model.EventItem
import com.example.domain.model.NoteItem
import com.example.domain.model.ReminderItem
import com.example.domain.model.TaskItem
import com.example.domain.model.WidgetBlock
import com.example.domain.model.WidgetBlockType
import com.example.domain.model.WidgetDesign
import com.example.domain.model.WidgetLayoutType
import com.example.domain.model.applyAlpha
import com.example.domain.model.parseColorSafe
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.widget.WidgetBitmapCache
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max

data class PreviewDataState(
    val tasks: List<TaskItem> = emptyList(),
    val events: List<EventItem> = emptyList(),
    val reminders: List<ReminderItem> = emptyList(),
    val notes: List<NoteItem> = emptyList(),
    val countdowns: List<CountdownItem> = emptyList(),
    val weather: CachedWeather? = null,
    val battery: BatterySnapshot = BatterySnapshot(84, false, 28.5f, "On Battery"),
    val timeFormatPattern: String = "h:mm a",
    val dateFormatPattern: String = "EEE, MMM d"
)

@Composable
fun WidgetPreviewSurface(
    design: WidgetDesign,
    data: PreviewDataState,
    modifier: Modifier = Modifier,
    scaleFactor: Float = 1.0f,
    selectedBlockId: String? = null,
    onBlockClick: ((WidgetBlock) -> Unit)? = null,
    onToggleTask: ((String) -> Unit)? = null,
    onNextSlide: (() -> Unit)? = null
) {
    val style = design.style
    val primaryBg = applyAlpha(parseColorSafe(style.backgroundColorHex, Color.White), style.opacity)
    val secondaryBg = applyAlpha(parseColorSafe(style.secondaryColorHex, primaryBg), style.opacity)
    val borderColor = parseColorSafe(style.borderColorHex, Color(0xFFE2E8F0))
    val textColor = parseColorSafe(style.textColorHex, Color(0xFF0F172A))
    val mutedColor = parseColorSafe(style.mutedTextColorHex, Color(0xFF64748B))
    val accentColor = parseColorSafe(style.accentColorHex, Color(0xFF2563EB))
    val radius = (style.cornerRadiusDp * scaleFactor).dp
    val shape = RoundedCornerShape(radius)
    val padding = (style.paddingDp * scaleFactor).coerceAtLeast(6f).dp
    val spacing = (style.itemSpacingDp * scaleFactor).coerceAtLeast(4f).dp
    val hasPhotoBg = !style.bundledImageKey.isNullOrBlank() || !style.customImageUri.isNullOrBlank()
    val fontFamily = composeFontFor(style.fontFamily)

    val width = (design.sizePreset.previewWidthDp * scaleFactor).dp
    val height = (design.sizePreset.previewHeightDp * scaleFactor).dp

    val shadowModifier = if (style.showShadow) {
        Modifier.shadow(
            elevation = (10 * scaleFactor).dp,
            shape = shape,
            ambientColor = Color(0xFF0F172A).copy(alpha = 0.08f),
            spotColor = Color(0xFF0F172A).copy(alpha = 0.12f)
        )
    } else Modifier

    val borderModifier = if (style.borderWidthDp > 0.1f) {
        Modifier.border(
            BorderStroke((style.borderWidthDp * scaleFactor).dp, borderColor.copy(alpha = if (hasPhotoBg) 0.45f else 1f)),
            shape
        )
    } else Modifier

    val bgBrush = remember(style.useGradient, primaryBg, secondaryBg) {
        if (style.useGradient) {
            Brush.linearGradient(colors = listOf(primaryBg, secondaryBg))
        } else {
            Brush.linearGradient(colors = listOf(primaryBg, primaryBg))
        }
    }

    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .then(shadowModifier)
            .clip(shape)
            .background(bgBrush)
            .then(borderModifier)
    ) {
        if (!style.customImageUri.isNullOrBlank()) {
            AsyncImage(
                model = Uri.parse(style.customImageUri),
                contentDescription = design.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = style.overlayDim.coerceIn(0f, 0.75f)))
            )
        } else {
            val resId = WidgetBitmapCache.bundledDrawableRes(style.bundledImageKey)
            if (resId != null) {
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = design.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = style.overlayDim.coerceIn(0f, 0.75f)))
                )
            }
        }

        val blocks = design.blocks
        if (blocks.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(
                    text = "Add a block to begin",
                    color = mutedColor,
                    fontSize = (12f * scaleFactor).sp,
                    fontFamily = fontFamily
                )
            }
        } else {
            when (design.layoutType) {
                WidgetLayoutType.ROW -> {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        horizontalArrangement = Arrangement.spacedBy(spacing),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        blocks.take(3).forEach { block ->
                            PreviewBlockTile(
                                block = block,
                                design = design,
                                data = data,
                                textColor = textColor,
                                mutedColor = mutedColor,
                                accentColor = accentColor,
                                scale = style.fontScale * scaleFactor,
                                fontFamily = fontFamily,
                                isPhotoOverlay = hasPhotoBg,
                                isSelected = block.id == selectedBlockId,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                onClick = { onBlockClick?.invoke(block) },
                                onToggleTask = onToggleTask,
                                onNextSlide = onNextSlide
                            )
                        }
                    }
                }

                WidgetLayoutType.GRID -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        verticalArrangement = Arrangement.spacedBy(spacing)
                    ) {
                        blocks.take(4).chunked(2).forEach { rowBlocks ->
                            Row(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(spacing)
                            ) {
                                rowBlocks.forEach { block ->
                                    PreviewBlockTile(
                                        block = block,
                                        design = design,
                                        data = data,
                                        textColor = textColor,
                                        mutedColor = mutedColor,
                                        accentColor = accentColor,
                                        scale = style.fontScale * scaleFactor,
                                        fontFamily = fontFamily,
                                        isPhotoOverlay = hasPhotoBg,
                                        isSelected = block.id == selectedBlockId,
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                        onClick = { onBlockClick?.invoke(block) },
                                        onToggleTask = onToggleTask,
                                        onNextSlide = onNextSlide
                                    )
                                }
                                if (rowBlocks.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                WidgetLayoutType.ROTATING -> {
                    val activeBlock = blocks.firstOrNull { it.type == WidgetBlockType.SLIDER_ITEM } ?: blocks.first()
                    val slides = activeBlock.sliderItems.ifEmpty { listOf(activeBlock.noteBody) }
                    val index = design.currentSlideIndex % slides.size
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .clickable(enabled = onNextSlide != null) { onNextSlide?.invoke() },
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeBlock.title.uppercase(Locale.getDefault()),
                                color = accentColor,
                                fontSize = (10f * style.fontScale * scaleFactor).sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                maxLines = 1
                            )
                            Text(
                                text = "${index + 1}/${slides.size}",
                                color = mutedColor,
                                fontSize = (10f * scaleFactor).sp,
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                        Text(
                            text = slides[index],
                            color = textColor,
                            fontSize = (15f * style.fontScale * scaleFactor).sp,
                            lineHeight = (20f * style.fontScale * scaleFactor).sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = fontFamily,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat(slides.size.coerceAtMost(5)) { dot ->
                                    Box(
                                        modifier = Modifier
                                            .height((4f * scaleFactor).dp)
                                            .width(if (dot == index) (14f * scaleFactor).dp else (5f * scaleFactor).dp)
                                            .clip(CircleShape)
                                            .background(if (dot == index) accentColor else mutedColor.copy(alpha = 0.35f))
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Next",
                                    color = accentColor,
                                    fontSize = (11f * scaleFactor).sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Next slide",
                                    tint = accentColor,
                                    modifier = Modifier.size((13f * scaleFactor).dp)
                                )
                            }
                        }
                    }
                }

                WidgetLayoutType.STACK -> {
                    Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                        val primary = blocks.first()
                        PreviewBlockTile(
                            block = primary,
                            design = design,
                            data = data,
                            textColor = textColor,
                            mutedColor = mutedColor,
                            accentColor = accentColor,
                            scale = style.fontScale * scaleFactor,
                            fontFamily = fontFamily,
                            isPhotoOverlay = hasPhotoBg,
                            isSelected = primary.id == selectedBlockId,
                            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth(),
                            onClick = { onBlockClick?.invoke(primary) },
                            onToggleTask = onToggleTask,
                            onNextSlide = onNextSlide
                        )
                        if (blocks.size > 1) {
                            val badge = blocks[1]
                            Surface(
                                color = if (hasPhotoBg) Color.White.copy(alpha = 0.22f) else accentColor.copy(alpha = 0.14f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .clickable(enabled = onBlockClick != null) { onBlockClick?.invoke(badge) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = (8f * scaleFactor).dp, vertical = (4f * scaleFactor).dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = iconForKey(badge.iconKey),
                                        contentDescription = badge.title,
                                        tint = if (hasPhotoBg) Color.White else accentColor,
                                        modifier = Modifier.size((12f * scaleFactor).dp)
                                    )
                                    Text(
                                        text = badge.title,
                                        color = if (hasPhotoBg) Color.White else textColor,
                                        fontSize = (9f * scaleFactor).sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                WidgetLayoutType.CARD -> {
                    val hero = blocks.first()
                    Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                        PreviewBlockTile(
                            block = hero,
                            design = design,
                            data = data,
                            textColor = textColor,
                            mutedColor = mutedColor,
                            accentColor = accentColor,
                            scale = style.fontScale * scaleFactor * 1.05f,
                            fontFamily = fontFamily,
                            isPhotoOverlay = hasPhotoBg,
                            isSelected = hero.id == selectedBlockId,
                            modifier = Modifier.fillMaxSize(),
                            onClick = { onBlockClick?.invoke(hero) },
                            onToggleTask = onToggleTask,
                            onNextSlide = onNextSlide
                        )
                    }
                }

                WidgetLayoutType.COLUMN, WidgetLayoutType.LIST -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        verticalArrangement = Arrangement.spacedBy(spacing)
                    ) {
                        blocks.take(4).forEach { block ->
                            PreviewBlockTile(
                                block = block,
                                design = design,
                                data = data,
                                textColor = textColor,
                                mutedColor = mutedColor,
                                accentColor = accentColor,
                                scale = style.fontScale * scaleFactor,
                                fontFamily = fontFamily,
                                isPhotoOverlay = hasPhotoBg,
                                isSelected = block.id == selectedBlockId,
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                onClick = { onBlockClick?.invoke(block) },
                                onToggleTask = onToggleTask,
                                onNextSlide = onNextSlide
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewBlockTile(
    block: WidgetBlock,
    design: WidgetDesign,
    data: PreviewDataState,
    textColor: Color,
    mutedColor: Color,
    accentColor: Color,
    scale: Float,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    isPhotoOverlay: Boolean,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onToggleTask: ((String) -> Unit)? = null,
    onNextSlide: (() -> Unit)? = null
) {
    val blockAccent = block.accentOverrideHex?.let { parseColorSafe(it, accentColor) } ?: accentColor
    val tileBg = if (isPhotoOverlay) {
        Color.Black.copy(alpha = 0.22f)
    } else if (design.layoutType == WidgetLayoutType.CARD) {
        Color.Transparent
    } else {
        blockAccent.copy(alpha = 0.06f)
    }
    val tileShape = RoundedCornerShape((12f * scale.coerceAtMost(1.2f)).dp)

    val borderMod = if (isSelected) {
        Modifier.border(BorderStroke(2.dp, blockAccent), tileShape)
    } else Modifier

    Column(
        modifier = modifier
            .clip(tileShape)
            .background(tileBg)
            .then(borderMod)
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding((8f * scale.coerceIn(0.6f, 1.2f)).dp),
        verticalArrangement = Arrangement.Center
    ) {
        when (block.type) {
            WidgetBlockType.CLOCK -> {
                val timeStr = SimpleDateFormat(data.timeFormatPattern, Locale.getDefault()).format(Date())
                val dateStr = SimpleDateFormat(data.dateFormatPattern, Locale.getDefault()).format(Date())
                if (block.showBadge) {
                    Text(
                        text = block.title.uppercase(Locale.getDefault()),
                        color = if (isPhotoOverlay) Color.White.copy(alpha = 0.85f) else blockAccent,
                        fontSize = (9f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        maxLines = 1
                    )
                }
                Text(
                    text = timeStr,
                    color = textColor,
                    fontSize = (30f * scale).sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    letterSpacing = (-1f * scale).sp,
                    maxLines = 1
                )
                Text(
                    text = dateStr,
                    color = mutedColor,
                    fontSize = (11f * scale).sp,
                    maxLines = 1
                )
            }

            WidgetBlockType.WEATHER -> {
                val w = data.weather
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (block.showIcon) {
                        Icon(
                            imageVector = iconForWeatherCode(w?.weatherCode ?: 2),
                            contentDescription = "Weather",
                            tint = blockAccent,
                            modifier = Modifier.size((15f * scale).dp)
                        )
                    }
                    Text(
                        text = w?.cityName ?: block.title,
                        color = mutedColor,
                        fontSize = (10f * scale).sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = w?.displayTemp() ?: "18°C",
                    color = textColor,
                    fontSize = (28f * scale).sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    maxLines = 1
                )
                Text(
                    text = w?.let { "${it.conditionLabel} · H:${it.displayTemp(it.highC)}" } ?: "Partly Cloudy",
                    color = blockAccent,
                    fontSize = (10f * scale).sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            WidgetBlockType.TASK_LIST -> {
                Text(
                    text = block.title.uppercase(Locale.getDefault()),
                    color = blockAccent,
                    fontSize = (9f * scale).sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height((4f * scale).dp))
                val items = data.tasks.take(block.maxItems.coerceIn(1, 3))
                if (items.isEmpty()) {
                    Text("No tasks yet", color = mutedColor, fontSize = (10f * scale).sp)
                } else {
                    items.forEach { task ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = onToggleTask != null) { onToggleTask?.invoke(task.id) }
                                .padding(vertical = (1.5f * scale).dp)
                        ) {
                            Icon(
                                imageVector = if (task.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = if (task.isDone) "Completed" else "Pending",
                                tint = if (task.isDone) blockAccent else mutedColor,
                                modifier = Modifier.size((12f * scale).dp)
                            )
                            Text(
                                text = task.title,
                                color = if (task.isDone) mutedColor else textColor,
                                fontSize = (10.5f * scale).sp,
                                textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            WidgetBlockType.UPCOMING_EVENTS -> {
                Text(
                    text = block.title.uppercase(Locale.getDefault()),
                    color = blockAccent,
                    fontSize = (9f * scale).sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height((3f * scale).dp))
                data.events.take(block.maxItems.coerceIn(1, 3)).forEach { ev ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(vertical = (1.5f * scale).dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width((3f * scale).dp)
                                .height((12f * scale).dp)
                                .clip(CircleShape)
                                .background(parseColorSafe(ev.accentHex, blockAccent))
                        )
                        Text(
                            text = "${ev.timeLabel} · ${ev.title}",
                            color = textColor,
                            fontSize = (10.5f * scale).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            WidgetBlockType.REMINDER -> {
                Text(
                    text = block.title.uppercase(Locale.getDefault()),
                    color = blockAccent,
                    fontSize = (9f * scale).sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height((2f * scale).dp))
                data.reminders.take(block.maxItems.coerceIn(1, 2)).forEach { rem ->
                    Text(
                        text = "• ${rem.title}",
                        color = textColor,
                        fontSize = (10.5f * scale).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            WidgetBlockType.CALENDAR -> {
                val cal = Calendar.getInstance()
                val month = SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(cal.time)
                val today = cal.get(Calendar.DAY_OF_MONTH)
                Text(
                    text = month.uppercase(Locale.getDefault()),
                    color = blockAccent,
                    fontSize = (9f * scale).sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height((4f * scale).dp))
                val weekdays = listOf("M", "T", "W", "T", "F", "S", "S")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    weekdays.forEach { d ->
                        Text(
                            text = d,
                            color = mutedColor,
                            fontSize = (8f * scale).sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height((2f * scale).dp))
                val startDay = (today - 3).coerceAtLeast(1)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    for (offset in 0..6) {
                        val num = startDay + offset
                        val isToday = num == today
                        Box(
                            modifier = Modifier
                                .size((15f * scale).dp)
                                .clip(CircleShape)
                                .background(if (isToday) blockAccent else Color.Transparent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$num",
                                color = if (isToday) Color.White else textColor,
                                fontSize = (8.5f * scale).sp,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                    }
                }
            }

            WidgetBlockType.NOTE -> {
                val body = data.notes.firstOrNull()?.body ?: block.noteBody
                Text(
                    text = block.title.uppercase(Locale.getDefault()),
                    color = blockAccent,
                    fontSize = (9f * scale).sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height((4f * scale).dp))
                Text(
                    text = body,
                    color = textColor,
                    fontSize = (12.5f * scale).sp,
                    lineHeight = (17f * scale).sp,
                    fontFamily = fontFamily,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            WidgetBlockType.COUNTDOWN -> {
                val cd = data.countdowns.firstOrNull()
                val target = cd?.targetEpochMillis ?: block.targetEpochMillis
                val title = cd?.title ?: block.title
                val days = max(0L, TimeUnit.MILLISECONDS.toDays(target - System.currentTimeMillis()))
                Text(
                    text = title.uppercase(Locale.getDefault()),
                    color = blockAccent,
                    fontSize = (9f * scale).sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    maxLines = 1
                )
                Text(
                    text = "${days}d",
                    color = textColor,
                    fontSize = (32f * scale).sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMonoFamily
                )
                Text(
                    text = if (days == 0L) "Today!" else "until milestone",
                    color = mutedColor,
                    fontSize = (10f * scale).sp
                )
            }

            WidgetBlockType.BATTERY -> {
                val bat = data.battery
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BatteryChargingFull,
                        contentDescription = "Battery",
                        tint = blockAccent,
                        modifier = Modifier.size((14f * scale).dp)
                    )
                    Text(
                        text = block.title.uppercase(Locale.getDefault()),
                        color = blockAccent,
                        fontSize = (9f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
                Text(
                    text = "${bat.percent}%",
                    color = textColor,
                    fontSize = (24f * scale).sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMonoFamily
                )
                Spacer(modifier = Modifier.height((4f * scale).dp))
                LinearProgressIndicator(
                    progress = { (bat.percent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height((6f * scale).dp).clip(CircleShape),
                    color = blockAccent,
                    trackColor = blockAccent.copy(alpha = 0.18f)
                )
                Spacer(modifier = Modifier.height((3f * scale).dp))
                Text(
                    text = bat.statusLabel,
                    color = mutedColor,
                    fontSize = (10f * scale).sp
                )
            }

            WidgetBlockType.PROGRESS -> {
                val pct = block.progressPercent.coerceIn(0, 100)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((10f * scale).dp)
                ) {
                    Box(modifier = Modifier.size((40f * scale).dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = (5f * scale).dp.toPx()
                            val inset = strokeW / 2f
                            drawArc(
                                color = blockAccent.copy(alpha = 0.18f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - strokeW, size.height - strokeW),
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = blockAccent,
                                startAngle = -90f,
                                sweepAngle = 360f * (pct / 100f),
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - strokeW, size.height - strokeW),
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = "$pct%",
                            color = textColor,
                            fontSize = (10f * scale).sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFamily
                        )
                    }
                    Column {
                        Text(
                            text = block.title,
                            color = textColor,
                            fontSize = (11f * scale).sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        if (block.subtitle.isNotBlank()) {
                            Text(
                                text = block.subtitle,
                                color = mutedColor,
                                fontSize = (9.5f * scale).sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            WidgetBlockType.SLIDER_ITEM -> {
                val items = block.sliderItems.ifEmpty { listOf(block.noteBody) }
                val idx = design.currentSlideIndex % items.size
                Column(modifier = Modifier.clickable(enabled = onNextSlide != null) { onNextSlide?.invoke() }) {
                    Text(
                        text = block.title.uppercase(Locale.getDefault()),
                        color = blockAccent,
                        fontSize = (9f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height((3f * scale).dp))
                    Text(
                        text = items[idx],
                        color = textColor,
                        fontSize = (11.5f * scale).sp,
                        fontFamily = fontFamily,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            WidgetBlockType.IMAGE -> {
                if (!isPhotoOverlay) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = iconForKey(block.iconKey),
                            contentDescription = block.title,
                            tint = blockAccent,
                            modifier = Modifier.size((14f * scale).dp)
                        )
                        Text(
                            text = block.title,
                            color = textColor,
                            fontSize = (11f * scale).sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                } else {
                    Text(
                        text = block.title,
                        color = Color.White,
                        fontSize = (11f * scale).sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
