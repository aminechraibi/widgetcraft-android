package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.WidgetBindingEntity
import com.example.domain.model.WidgetDesign
import com.example.ui.components.PreviewDataState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.WidgetPreviewSurface
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MintContainer
import com.example.ui.theme.OnMintContainer

@Composable
fun StudioHomeScreen(
    designs: List<WidgetDesign>,
    bindings: List<WidgetBindingEntity>,
    previewData: PreviewDataState,
    isRefreshing: Boolean,
    onCreateNew: () -> Unit,
    onEditDesign: (String) -> Unit,
    onDuplicateDesign: (String) -> Unit,
    onDeleteDesign: (String) -> Unit,
    onPinDesign: (WidgetDesign) -> Unit,
    onToggleTask: (String) -> Unit,
    onNextSlide: (String) -> Unit,
    onRefreshAll: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenRemovalGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDelete by remember { mutableStateOf<WidgetDesign?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "hero") {
                StudioHeroBanner(
                    savedCount = designs.size,
                    placedCount = bindings.size,
                    isRefreshing = isRefreshing,
                    onCreateNew = onCreateNew,
                    onOpenTemplates = onOpenTemplates,
                    onRefreshAll = onRefreshAll
                )
            }

            item(key = "metrics") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactMetricCard(
                        label = "Saved",
                        value = "${designs.size}",
                        sub = "Designs",
                        modifier = Modifier.weight(1f)
                    )
                    CompactMetricCard(
                        label = "Placed",
                        value = "${bindings.size}",
                        sub = "On Home",
                        modifier = Modifier.weight(1f)
                    )
                    CompactMetricCard(
                        label = "Power",
                        value = "Low",
                        sub = "No Services",
                        accent = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item(key = "section_header") {
                SectionHeader(
                    title = "My Widgets",
                    subtitle = "Tap any widget to edit layout, colors & refresh rules",
                    actionLabel = "Remove Guide",
                    onAction = onOpenRemovalGuide
                )
            }

            if (designs.isEmpty()) {
                item(key = "empty") {
                    EmptyWidgetsCard(
                        onCreateNew = onCreateNew,
                        onOpenTemplates = onOpenTemplates
                    )
                }
            } else {
                items(items = designs, key = { it.id }) { design ->
                    val placedCount = bindings.count { it.designId == design.id }
                    SavedWidgetCard(
                        design = design,
                        placedCount = placedCount,
                        previewData = previewData,
                        onEdit = { onEditDesign(design.id) },
                        onDuplicate = { onDuplicateDesign(design.id) },
                        onDelete = { pendingDelete = design },
                        onPin = { onPinDesign(design) },
                        onToggleTask = onToggleTask,
                        onNextSlide = { onNextSlide(design.id) }
                    )
                }
            }

            item(key = "removal_tip") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenRemovalGuide)
                        .testTag("home_removal_tip_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HelpOutline,
                            contentDescription = "Removal guide",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Need to remove a widget from your home screen?",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Long-press the widget on your launcher and drag to Remove.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item(key = "bottom_spacer") { Spacer(Modifier.height(76.dp)) }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete \"${target.name}\"?") },
            text = {
                Text("This removes the saved design inside WidgetCraft. Any copies already placed on your launcher must be removed by long-pressing them.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDesign(target.id)
                        pendingDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_widget_button")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun StudioHeroBanner(
    savedCount: Int,
    placedCount: Int,
    isRefreshing: Boolean,
    onCreateNew: () -> Unit,
    onOpenTemplates: () -> Unit,
    onRefreshAll: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(176.dp)) {
            Image(
                painter = painterResource(id = R.drawable.img_studio_hero_1797754729080),
                contentDescription = "WidgetCraft Studio",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            val scrimColor = MaterialTheme.colorScheme.surface
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                scrimColor.copy(alpha = 0.96f),
                                scrimColor.copy(alpha = 0.78f),
                                scrimColor.copy(alpha = 0.30f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadgePill(
                        text = if (placedCount > 0) "$placedCount live on home" else "$savedCount ready to pin",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        icon = Icons.Rounded.Bolt
                    )
                    FilledTonalIconButton(
                        onClick = onRefreshAll,
                        enabled = !isRefreshing,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.testTag("home_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh all widgets"
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column {
                        Text(
                            text = "WidgetCraft",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Lightweight native Glance widgets built your way.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onCreateNew,
                            modifier = Modifier.height(48.dp).testTag("hero_create_widget_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("New Widget")
                        }
                        OutlinedButton(
                            onClick = onOpenTemplates,
                            modifier = Modifier.height(48.dp).testTag("hero_templates_button")
                        ) {
                            Text("Templates")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactMetricCard(
    label: String,
    value: String,
    sub: String,
    accent: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (accent) MintContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (accent) OnMintContainer.copy(alpha = 0.15f) else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = if (accent) OnMintContainer else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontFamily = JetBrainsMonoFamily,
                color = if (accent) OnMintContainer else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelMedium,
                color = if (accent) OnMintContainer.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SavedWidgetCard(
    design: WidgetDesign,
    placedCount: Int,
    previewData: PreviewDataState,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onPin: () -> Unit,
    onToggleTask: (String) -> Unit,
    onNextSlide: () -> Unit
) {
    val scale = when {
        design.sizePreset.previewHeightDp > 240 -> 0.54f
        design.sizePreset.previewWidthDp > 240 -> 0.82f
        else -> 0.86f
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .testTag("widget_card_${design.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Wallpaper preview stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_home_wallpaper_light_1797754745506),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                WidgetPreviewSurface(
                    design = design,
                    data = previewData,
                    scaleFactor = scale,
                    onToggleTask = onToggleTask,
                    onNextSlide = onNextSlide
                )
                if (placedCount > 0) {
                    StatusBadgePill(
                        text = "$placedCount placed",
                        containerColor = MintContainer,
                        contentColor = OnMintContainer,
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                    )
                }
            }

            // Metadata & quick actions
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 10.dp, top = 4.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = design.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val refreshLabel = if (design.refreshIntervalMinutes == 0) "Manual sync" else "Every ${design.refreshIntervalMinutes}m"
                        Text(
                            text = "${design.sizePreset.gridLabel} · ${design.layoutType.displayName} · $refreshLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = design.sizePreset.gridLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = onPin,
                            modifier = Modifier.height(48.dp).testTag("pin_button_${design.id}"),
                            contentPadding = PaddingValues(horizontal = 14.dp)
                        ) {
                            Icon(Icons.Rounded.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add to Home")
                        }
                        OutlinedButton(
                            onClick = onEdit,
                            modifier = Modifier.height(48.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Edit")
                        }
                    }

                    Row {
                        IconButton(
                            onClick = onDuplicate,
                            modifier = Modifier.testTag("duplicate_button_${design.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Duplicate widget",
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_button_${design.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete widget",
                                modifier = Modifier.size(21.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyWidgetsCard(
    onCreateNew: () -> Unit,
    onOpenTemplates: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Widgets,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
            Text("Create your first widget", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "Start from a blank canvas or clone one of 10 handcrafted templates.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onCreateNew, modifier = Modifier.height(48.dp)) {
                    Text("Blank Canvas")
                }
                OutlinedButton(onClick = onOpenTemplates, modifier = Modifier.height(48.dp)) {
                    Text("Browse Templates")
                }
            }
        }
    }
}
