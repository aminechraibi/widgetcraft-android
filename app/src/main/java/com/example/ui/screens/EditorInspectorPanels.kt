package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.domain.model.WidgetActionType
import com.example.domain.model.WidgetBlock
import com.example.domain.model.WidgetBlockType
import com.example.domain.model.WidgetDesign
import com.example.domain.model.WidgetFontFamily
import com.example.domain.model.WidgetLayoutType
import com.example.domain.model.WidgetSizePreset
import com.example.domain.model.WidgetStyleConfig
import com.example.ui.components.AvailableIconKeys
import com.example.ui.components.ColorSwatchStrip
import com.example.ui.components.StudioColorSwatches
import com.example.ui.components.iconForBlockType
import com.example.ui.components.iconForKey
import kotlin.math.roundToInt

@Composable
fun BlocksInspectorTab(
    design: WidgetDesign,
    selectedBlockId: String?,
    onSelectBlock: (String) -> Unit,
    onAddBlock: (WidgetBlockType) -> Unit,
    onRemoveBlock: (String) -> Unit,
    onMoveBlock: (Int, Int) -> Unit,
    onUpdateBlock: (String, (WidgetBlock) -> WidgetBlock) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Drag handle to reorder blocks (or use arrows)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        var draggingIndex by remember { mutableStateOf<Int?>(null) }
        var dragOffsetY by remember { mutableFloatStateOf(0f) }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            design.blocks.forEachIndexed { index, block ->
                val isSelected = block.id == selectedBlockId
                val isDragging = draggingIndex == index

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        if (isSelected || isDragging) 1.5.dp else 1.dp,
                        if (isSelected || isDragging) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(if (isDragging) 10f else 0f)
                        .offset { IntOffset(0, if (isDragging) dragOffsetY.roundToInt() else 0) }
                        .then(if (isDragging) Modifier.shadow(8.dp, RoundedCornerShape(16.dp)) else Modifier)
                        .clickable { onSelectBlock(block.id) }
                        .testTag("editor_block_row_${block.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Touch drag handle with generous 48dp touch area
                        Icon(
                            imageVector = Icons.Rounded.DragHandle,
                            contentDescription = "Drag to reorder ${block.title}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(44.dp)
                                .padding(10.dp)
                                .pointerInput(design.blocks.size, index) {
                                    detectDragGestures(
                                        onDragStart = {
                                            draggingIndex = index
                                            dragOffsetY = 0f
                                        },
                                        onDragEnd = {
                                            draggingIndex = null
                                            dragOffsetY = 0f
                                        },
                                        onDragCancel = {
                                            draggingIndex = null
                                            dragOffsetY = 0f
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            dragOffsetY += dragAmount.y
                                            val swapThreshold = 130f
                                            val currentIdx = draggingIndex ?: index
                                            if (dragOffsetY > swapThreshold && currentIdx < design.blocks.lastIndex) {
                                                onMoveBlock(currentIdx, currentIdx + 1)
                                                draggingIndex = currentIdx + 1
                                                dragOffsetY = 0f
                                            } else if (dragOffsetY < -swapThreshold && currentIdx > 0) {
                                                onMoveBlock(currentIdx, currentIdx - 1)
                                                draggingIndex = currentIdx - 1
                                                dragOffsetY = 0f
                                            }
                                        }
                                    )
                                }
                        )

                        Icon(
                            imageVector = iconForKey(block.iconKey),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(block.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            Text(
                                text = "${block.type.displayName} · ${block.actionType.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        IconButton(
                            onClick = { onMoveBlock(index, index - 1) },
                            enabled = index > 0
                        ) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { onMoveBlock(index, index + 1) },
                            enabled = index < design.blocks.lastIndex
                        ) {
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onRemoveBlock(block.id) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove block",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }

        // Selected block inspector
        val selected = design.blocks.firstOrNull { it.id == selectedBlockId }
        if (selected != null) {
            SelectedBlockEditorCard(block = selected, onUpdate = { onUpdateBlock(selected.id, it) })
        }

        Text("Add Content Block", style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(WidgetBlockType.entries) { type ->
                OutlinedButton(
                    onClick = { onAddBlock(type) },
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier.height(48.dp).testTag("add_block_${type.name.lowercase()}")
                ) {
                    Icon(iconForBlockType(type), contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(type.shortLabel)
                }
            }
        }
    }
}

@Composable
private fun SelectedBlockEditorCard(
    block: WidgetBlock,
    onUpdate: ((WidgetBlock) -> WidgetBlock) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Edit Selected Block", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = block.title,
                onValueChange = { txt -> onUpdate { it.copy(title = txt) } },
                label = { Text("Block title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Tap Action", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(WidgetActionType.entries) { action ->
                    FilterChip(
                        selected = block.actionType == action,
                        onClick = { onUpdate { it.copy(actionType = action) } },
                        label = { Text(action.displayName) }
                    )
                }
            }

            Text("Icon", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(AvailableIconKeys) { key ->
                    val chosen = block.iconKey == key
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (chosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { onUpdate { it.copy(iconKey = key) } }
                    ) {
                        Icon(
                            imageVector = iconForKey(key),
                            contentDescription = key,
                            tint = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            if (block.type == WidgetBlockType.PROGRESS) {
                LabeledSlider(
                    label = "Progress: ${block.progressPercent}%",
                    value = block.progressPercent.toFloat(),
                    range = 0f..100f,
                    onValueChange = { v -> onUpdate { it.copy(progressPercent = v.roundToInt()) } }
                )
            }

            if (block.type == WidgetBlockType.NOTE) {
                OutlinedTextField(
                    value = block.noteBody,
                    onValueChange = { body -> onUpdate { it.copy(noteBody = body) } },
                    label = { Text("Default note text") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (block.type == WidgetBlockType.SLIDER_ITEM) {
                Text("Rotating Slides (comma or newline separated)", style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(
                    value = block.sliderItems.joinToString("\n"),
                    onValueChange = { raw ->
                        val parsed = raw.lines().map { it.trim() }.filter { it.isNotEmpty() }
                        onUpdate { it.copy(sliderItems = parsed.ifEmpty { listOf("Add your first slide") }) }
                    },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (block.type == WidgetBlockType.TASK_LIST || block.type == WidgetBlockType.UPCOMING_EVENTS || block.type == WidgetBlockType.REMINDER) {
                LabeledSlider(
                    label = "Max visible items: ${block.maxItems}",
                    value = block.maxItems.toFloat(),
                    range = 1f..4f,
                    steps = 2,
                    onValueChange = { v -> onUpdate { it.copy(maxItems = v.roundToInt()) } }
                )
            }
        }
    }
}

@Composable
fun LayoutInspectorTab(
    design: WidgetDesign,
    onUpdateSize: (WidgetSizePreset) -> Unit,
    onUpdateLayout: (WidgetLayoutType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Widget Size Preset", style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(WidgetSizePreset.entries) { preset ->
                FilterChip(
                    selected = design.sizePreset == preset,
                    onClick = { onUpdateSize(preset) },
                    label = { Text("${preset.displayName} (${preset.gridLabel})") },
                    modifier = Modifier.testTag("size_chip_${preset.name.lowercase()}")
                )
            }
        }

        Text("Layout Structure", style = MaterialTheme.typography.titleSmall)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            WidgetLayoutType.entries.forEach { layout ->
                val selected = design.layoutType == layout
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        if (selected) 1.5.dp else 1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUpdateLayout(layout) }
                        .testTag("layout_option_${layout.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(layout.displayName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = layout.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selected) {
                            Text("Active", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StyleInspectorTab(
    style: WidgetStyleConfig,
    onUpdateStyle: ((WidgetStyleConfig) -> WidgetStyleConfig) -> Unit,
    onPickPhoto: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Background Color", style = MaterialTheme.typography.titleSmall)
        LazyRow {
            item {
                ColorSwatchStrip(
                    selectedHex = style.backgroundColorHex,
                    onSelect = { hex -> onUpdateStyle { it.copy(backgroundColorHex = hex, bundledImageKey = null, customImageUri = null) } }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Use Subtle Gradient", style = MaterialTheme.typography.titleSmall)
            Switch(
                checked = style.useGradient,
                onCheckedChange = { checked -> onUpdateStyle { it.copy(useGradient = checked) } }
            )
        }

        if (style.useGradient) {
            Text("Gradient Second Color", style = MaterialTheme.typography.labelLarge)
            LazyRow {
                item {
                    ColorSwatchStrip(
                        selectedHex = style.secondaryColorHex,
                        onSelect = { hex -> onUpdateStyle { it.copy(secondaryColorHex = hex) } }
                    )
                }
            }
        }

        Text("Photo Background (Optional)", style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = style.bundledImageKey == null && style.customImageUri == null,
                    onClick = { onUpdateStyle { it.copy(bundledImageKey = null, customImageUri = null) } },
                    label = { Text("None") }
                )
            }
            item {
                FilterChip(
                    selected = style.bundledImageKey == "coastal",
                    onClick = { onUpdateStyle { it.copy(bundledImageKey = "coastal", customImageUri = null, textColorHex = "#FFFFFF", mutedTextColorHex = "#E2E8F0") } },
                    label = { Text("Coastal") }
                )
            }
            item {
                FilterChip(
                    selected = style.bundledImageKey == "warm",
                    onClick = { onUpdateStyle { it.copy(bundledImageKey = "warm", customImageUri = null, textColorHex = "#FFFFFF", mutedTextColorHex = "#FEF3C7") } },
                    label = { Text("Desert Sun") }
                )
            }
            item {
                Button(
                    onClick = onPickPhoto,
                    modifier = Modifier.height(48.dp).testTag("pick_photo_button"),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pick Photo")
                }
            }
        }

        if (style.bundledImageKey != null || style.customImageUri != null) {
            LabeledSlider(
                label = "Photo Dim Scrim: ${(style.overlayDim * 100).roundToInt()}%",
                value = style.overlayDim,
                range = 0f..0.75f,
                onValueChange = { v -> onUpdateStyle { it.copy(overlayDim = v) } }
            )
        }

        Text("Accent Color", style = MaterialTheme.typography.titleSmall)
        LazyRow {
            item {
                ColorSwatchStrip(
                    selectedHex = style.accentColorHex,
                    onSelect = { hex -> onUpdateStyle { it.copy(accentColorHex = hex) } },
                    swatches = StudioColorSwatches.drop(8)
                )
            }
        }

        Text("Text Color", style = MaterialTheme.typography.titleSmall)
        LazyRow {
            item {
                ColorSwatchStrip(
                    selectedHex = style.textColorHex,
                    onSelect = { hex -> onUpdateStyle { it.copy(textColorHex = hex) } }
                )
            }
        }

        Text("Typography", style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(WidgetFontFamily.entries) { ff ->
                FilterChip(
                    selected = style.fontFamily == ff,
                    onClick = { onUpdateStyle { it.copy(fontFamily = ff) } },
                    label = { Text(ff.displayName) }
                )
            }
        }

        LabeledSlider(
            label = "Transparency / Opacity: ${(style.opacity * 100).roundToInt()}%",
            value = style.opacity,
            range = 0.25f..1.0f,
            onValueChange = { v -> onUpdateStyle { it.copy(opacity = v) } }
        )
        LabeledSlider(
            label = "Corner Radius: ${style.cornerRadiusDp}dp",
            value = style.cornerRadiusDp.toFloat(),
            range = 0f..32f,
            onValueChange = { v -> onUpdateStyle { it.copy(cornerRadiusDp = v.roundToInt()) } }
        )
        LabeledSlider(
            label = "Border Width: ${"%.1f".format(style.borderWidthDp)}dp",
            value = style.borderWidthDp,
            range = 0f..3f,
            onValueChange = { v -> onUpdateStyle { it.copy(borderWidthDp = v) } }
        )
        LabeledSlider(
            label = "Inner Padding: ${style.paddingDp}dp",
            value = style.paddingDp.toFloat(),
            range = 6f..24f,
            onValueChange = { v -> onUpdateStyle { it.copy(paddingDp = v.roundToInt()) } }
        )
        LabeledSlider(
            label = "Block Spacing: ${style.itemSpacingDp}dp",
            value = style.itemSpacingDp.toFloat(),
            range = 4f..18f,
            onValueChange = { v -> onUpdateStyle { it.copy(itemSpacingDp = v.roundToInt()) } }
        )
        LabeledSlider(
            label = "Font Scale: ${(style.fontScale * 100).roundToInt()}%",
            value = style.fontScale,
            range = 0.8f..1.3f,
            onValueChange = { v -> onUpdateStyle { it.copy(fontScale = v) } }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Subtle Elevation Shadow (Preview)", style = MaterialTheme.typography.titleSmall)
            Switch(
                checked = style.showShadow,
                onCheckedChange = { checked -> onUpdateStyle { it.copy(showShadow = checked) } }
            )
        }
    }
}

@Composable
fun RefreshInspectorTab(
    design: WidgetDesign,
    onUpdateRefresh: (Int) -> Unit,
    onUpdateAutoRotate: (Int) -> Unit
) {
    val refreshOptions = listOf(0 to "Manual", 15 to "15m", 30 to "30m", 60 to "1h", 120 to "2h", 360 to "6h")
    val rotateOptions = listOf(0 to "Off", 15 to "15m", 30 to "30m", 60 to "1h")

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Periodic Refresh Interval", style = MaterialTheme.typography.titleSmall)
        Text(
            text = "Android limits periodic background widget sync to 15 minutes or longer to preserve battery life. Manual edits inside WidgetCraft always sync immediately.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(refreshOptions) { (minutes, label) ->
                FilterChip(
                    selected = design.refreshIntervalMinutes == minutes,
                    onClick = { onUpdateRefresh(minutes) },
                    label = { Text(label) },
                    modifier = Modifier.testTag("refresh_chip_$minutes")
                )
            }
        }

        Text("Auto-Rotating Slider Cadence", style = MaterialTheme.typography.titleSmall)
        Text(
            text = "Advances rotating decks automatically during WorkManager windows, or instantly when tapped on the home screen.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(rotateOptions) { (minutes, label) ->
                FilterChip(
                    selected = design.autoRotateMinutes == minutes,
                    onClick = { onUpdateAutoRotate(minutes) },
                    label = { Text(label) }
                )
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onValueChange: (Float) -> Unit
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps
        )
    }
}
