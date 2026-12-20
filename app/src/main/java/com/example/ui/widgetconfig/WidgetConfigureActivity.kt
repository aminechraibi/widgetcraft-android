package com.example.ui.widgetconfig

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.WidgetCraftApp
import com.example.domain.model.WidgetDesign
import com.example.ui.components.PreviewDataState
import com.example.ui.components.WidgetPreviewSurface
import com.example.ui.theme.WidgetCraftTheme
import com.example.widget.WidgetUpdateCoordinator
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.preferences.AppSettings
import kotlinx.coroutines.launch

class WidgetConfigureActivity : ComponentActivity() {
    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setResult(RESULT_CANCELED)
        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val app = application as WidgetCraftApp
        val repo = app.container.repository

        setContent {
            val appSettings by app.container.preferencesRepository.settings
                .collectAsStateWithLifecycle(initialValue = AppSettings())
            WidgetCraftTheme(themeMode = appSettings.themeMode) {
                var designs by remember { mutableStateOf<List<WidgetDesign>>(emptyList()) }
                var previewData by remember { mutableStateOf(PreviewDataState()) }
                val scope = rememberCoroutineScope()

                LaunchedEffect(appSettings) {
                    repo.ensureSeeded()
                    designs = repo.getAllCustomDesigns()
                    val bundle = repo.getSnapshotBundle()
                    previewData = PreviewDataState(
                        tasks = bundle.tasks,
                        events = bundle.events,
                        reminders = bundle.reminders,
                        notes = bundle.notes,
                        countdowns = bundle.countdowns,
                        weather = bundle.weather,
                        battery = bundle.battery,
                        timeFormatPattern = appSettings.timeFormat.pattern,
                        dateFormatPattern = appSettings.dateFormat.pattern
                    )
                }

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = {
                        TopAppBar(
                            title = { Text("Select Widget Design") }
                        )
                    }
                ) { innerPadding ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(innerPadding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "Each placed widget keeps its own independent configuration.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(designs, key = { it.id }) { design ->
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        scope.launch {
                                            bindAndFinish(design)
                                        }
                                    }
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(152.dp)
                                            .padding(10.dp)
                                            .clip(RoundedCornerShape(14.dp)),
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
                                            scaleFactor = if (design.sizePreset.previewHeightDp > 240) 0.45f else 0.72f
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(design.name, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                text = "${design.sizePreset.gridLabel} · ${design.layoutType.displayName}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Button(
                                            onClick = { scope.launch { bindAndFinish(design) } },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text("Place")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun bindAndFinish(design: WidgetDesign) {
        val app = application as WidgetCraftApp
        app.container.repository.bindAppWidget(appWidgetId, design.id, design.sizePreset)
        WidgetUpdateCoordinator.refreshAllPlacedWidgets(this)
        WidgetUpdateCoordinator.reconcilePeriodicSchedule(this)

        val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        setResult(RESULT_OK, resultValue)
        finish()
    }
}
