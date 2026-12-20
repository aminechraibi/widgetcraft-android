package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.GuideStepRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.MintContainer
import com.example.ui.theme.OnMintContainer

@Composable
fun GuideScreen(
    placedWidgetCount: Int,
    savedDesignCount: Int,
    pinSupported: Boolean,
    isRefreshing: Boolean,
    onRefreshAll: () -> Unit,
    onClearCache: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionHeader(
                    title = "Guide & Efficiency",
                    subtitle = "Launcher placement rules, removal steps, and battery profile"
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("System Efficiency", style = MaterialTheme.typography.titleMedium)
                            StatusBadgePill(
                                text = "Zero Services",
                                containerColor = MintContainer,
                                contentColor = OnMintContainer,
                                icon = Icons.Rounded.BatterySaver
                            )
                        }

                        EfficiencyInfoRow(
                            icon = Icons.Rounded.Timer,
                            title = "Periodic Sync via WorkManager",
                            detail = "Respects Android's 15-minute minimum interval and only runs when battery is not low. Paused automatically when 0 widgets are placed."
                        )
                        EfficiencyInfoRow(
                            icon = Icons.Rounded.Memory,
                            title = "RemoteViews Bitmap Budgeting",
                            detail = "Photo backgrounds are downsampled with RGB_565 decoding, rounded once, and cached in a 4 MB LRU cache to prevent launcher OOM crashes."
                        )
                        EfficiencyInfoRow(
                            icon = Icons.Rounded.BatterySaver,
                            title = "Event-Driven Updates",
                            detail = "Editing a widget, toggling a task, or reading battery level triggers immediate targeted Glance updates with zero background polling."
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onRefreshAll,
                                enabled = !isRefreshing,
                                modifier = Modifier.weight(1f).height(48.dp).testTag("guide_refresh_all_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sync Now")
                            }
                            OutlinedButton(
                                onClick = onClearCache,
                                modifier = Modifier.weight(1f).height(48.dp).testTag("guide_clear_cache_button")
                            ) {
                                Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Clear Cache")
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Android Launcher Restrictions", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "Pinning API supported on this launcher: ${if (pinSupported) "Yes" else "Manual placement only"} · Saved designs: $savedDesignCount · Placed widgets: $placedWidgetCount",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "• Refresh floor: Android WorkManager enforces at least 15 minutes between periodic background refreshes to preserve battery.\n• Animations: Home screen RemoteViews do not support arbitrary 60fps Compose animations; rotating sliders step cleanly via tap or periodic updates.\n• Independent configs: Each placed widget instance binds its own appWidgetId so you can run different layouts simultaneously.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text("Removing Widgets From Home Screen", style = MaterialTheme.typography.titleMedium)
                        }
                        GuideStepRow(
                            step = "1",
                            title = "Touch & hold the widget",
                            detail = "Apps cannot silently remove widgets from your launcher for security reasons."
                        )
                        GuideStepRow(
                            step = "2",
                            title = "Drag to Remove or tap Remove",
                            detail = "Drop it on the Remove target at the top of your screen or tap Remove in the pop-up menu."
                        )
                        GuideStepRow(
                            step = "3",
                            title = "Automatic cleanup",
                            detail = "WidgetCraft removes the stored appWidgetId binding immediately upon launcher deletion."
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(76.dp)) }
        }
    }
}

@Composable
private fun EfficiencyInfoRow(
    icon: ImageVector,
    title: String,
    detail: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp).padding(top = 2.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
