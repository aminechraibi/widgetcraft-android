package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.domain.model.BatterySnapshot
import com.example.domain.model.CachedWeather
import com.example.domain.model.CitySearchResult
import com.example.domain.model.CountdownItem
import com.example.domain.model.EventItem
import com.example.domain.model.NoteItem
import com.example.domain.model.ReminderItem
import com.example.domain.model.TaskItem
import com.example.ui.components.SectionHeader
import com.example.ui.components.iconForWeatherCode
import com.example.ui.theme.JetBrainsMonoFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max

private enum class ContentTab(val label: String) {
    TASKS("Tasks"),
    EVENTS("Events"),
    REMINDERS("Reminders"),
    NOTES("Notes"),
    COUNTDOWNS("Timers"),
    WEATHER("Weather")
}

@Composable
fun ContentHubScreen(
    tasks: List<TaskItem>,
    events: List<EventItem>,
    reminders: List<ReminderItem>,
    notes: List<NoteItem>,
    countdowns: List<CountdownItem>,
    weather: CachedWeather?,
    battery: BatterySnapshot,
    cityResults: List<CitySearchResult>,
    isRefreshing: Boolean,
    onAddTask: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onAddEvent: (String, String, String) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onAddReminder: (String, String) -> Unit,
    onToggleReminder: (String) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onSaveNote: (String?, String, String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onAddCountdown: (String, Int) -> Unit,
    onDeleteCountdown: (String) -> Unit,
    onSearchCities: (String) -> Unit,
    onSelectCity: (CitySearchResult) -> Unit,
    onToggleWeatherUnit: () -> Unit,
    onRefreshWeather: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(ContentTab.TASKS) }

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
                    title = "Widget Data Hub",
                    subtitle = "Edits immediately push event-driven updates to all placed widgets"
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ContentTab.entries) { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("data_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            when (activeTab) {
                ContentTab.TASKS -> {
                    item {
                        var input by remember { mutableStateOf("") }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = input,
                                onValueChange = { input = it },
                                placeholder = { Text("Add a task for your widgets") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("new_task_input")
                            )
                            Button(
                                onClick = {
                                    onAddTask(input)
                                    input = ""
                                },
                                modifier = Modifier.height(52.dp).testTag("add_task_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add task")
                            }
                        }
                    }
                    items(tasks, key = { it.id }) { task ->
                        SimpleRowCard(
                            leadingIcon = if (task.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            title = task.title,
                            subtitle = "${task.priority} · ${task.dueLabel}",
                            isChecked = task.isDone,
                            onClick = { onToggleTask(task.id) },
                            onDelete = { onDeleteTask(task.id) }
                        )
                    }
                }

                ContentTab.EVENTS -> {
                    item {
                        var title by remember { mutableStateOf("") }
                        var time by remember { mutableStateOf("3:00 PM") }
                        var loc by remember { mutableStateOf("") }
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = { Text("Event title") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = time,
                                        onValueChange = { time = it },
                                        label = { Text("Time") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = loc,
                                        onValueChange = { loc = it },
                                        label = { Text("Location") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Button(
                                    onClick = {
                                        onAddEvent(title, time, loc)
                                        title = ""
                                        loc = ""
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text("Add Upcoming Event")
                                }
                            }
                        }
                    }
                    items(events, key = { it.id }) { ev ->
                        SimpleRowCard(
                            title = ev.title,
                            subtitle = "${ev.timeLabel} · ${ev.location}",
                            onDelete = { onDeleteEvent(ev.id) }
                        )
                    }
                }

                ContentTab.REMINDERS -> {
                    item {
                        var title by remember { mutableStateOf("") }
                        var schedule by remember { mutableStateOf("Daily") }
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = { Text("Reminder") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = schedule,
                                    onValueChange = { schedule = it },
                                    label = { Text("Schedule label") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        onAddReminder(title, schedule)
                                        title = ""
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text("Add Reminder")
                                }
                            }
                        }
                    }
                    items(reminders, key = { it.id }) { rem ->
                        SimpleRowCard(
                            leadingIcon = if (rem.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            title = rem.title,
                            subtitle = rem.scheduleLabel,
                            isChecked = rem.isCompleted,
                            onClick = { onToggleReminder(rem.id) },
                            onDelete = { onDeleteReminder(rem.id) }
                        )
                    }
                }

                ContentTab.NOTES -> {
                    item {
                        var title by remember { mutableStateOf("") }
                        var body by remember { mutableStateOf("") }
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = { Text("Note heading") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = body,
                                    onValueChange = { body = it },
                                    label = { Text("Sticky note text") },
                                    minLines = 2,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        onSaveNote(null, title, body)
                                        title = ""
                                        body = ""
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text("Save Note")
                                }
                            }
                        }
                    }
                    items(notes, key = { it.id }) { note ->
                        SimpleRowCard(
                            title = note.title,
                            subtitle = note.body,
                            onDelete = { onDeleteNote(note.id) }
                        )
                    }
                }

                ContentTab.COUNTDOWNS -> {
                    item {
                        var title by remember { mutableStateOf("") }
                        var daysText by remember { mutableStateOf("30") }
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = title,
                                        onValueChange = { title = it },
                                        label = { Text("Milestone") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1.5f)
                                    )
                                    OutlinedTextField(
                                        value = daysText,
                                        onValueChange = { daysText = it.filter(Char::isDigit) },
                                        label = { Text("Days") },
                                        singleLine = true,
                                        modifier = Modifier.weight(0.7f)
                                    )
                                }
                                Button(
                                    onClick = {
                                        onAddCountdown(title, daysText.toIntOrNull() ?: 14)
                                        title = ""
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text("Add Countdown")
                                }
                            }
                        }
                    }
                    items(countdowns, key = { it.id }) { cd ->
                        val daysLeft = max(0L, TimeUnit.MILLISECONDS.toDays(cd.targetEpochMillis - System.currentTimeMillis()))
                        SimpleRowCard(
                            title = cd.title,
                            subtitle = "$daysLeft days remaining",
                            onDelete = { onDeleteCountdown(cd.id) }
                        )
                    }
                }

                ContentTab.WEATHER -> {
                    item {
                        var query by remember { mutableStateOf("") }
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = iconForWeatherCode(weather?.weatherCode ?: 2),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Column {
                                            Text(weather?.cityName ?: "San Francisco", style = MaterialTheme.typography.titleLarge)
                                            Text(
                                                text = weather?.let {
                                                    "${it.displayTemp()} · ${it.conditionLabel} · Humidity ${it.humidityPercent}%"
                                                } ?: "Cached weather pending",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    IconButton(onClick = onRefreshWeather, enabled = !isRefreshing) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh weather")
                                    }
                                }

                                val cacheInfo = weather?.let {
                                    if (it.fetchedAtMillis == 0L) "Waiting for initial live fetch"
                                    else "Cached at ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it.fetchedAtMillis))}"
                                } ?: "Not cached yet"
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = onToggleWeatherUnit,
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text(if (weather?.isUsingFahrenheit == true) "Unit: °F" else "Unit: °C")
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.align(Alignment.CenterVertically)
                                    ) {
                                        Text(
                                            text = cacheInfo,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = query,
                                    onValueChange = {
                                        query = it
                                        onSearchCities(it)
                                    },
                                    label = { Text("Search city (Open-Meteo, no key)") },
                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("weather_city_search")
                                )

                                cityResults.forEach { result ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onSelectCity(result)
                                                query = result.name
                                            }
                                    ) {
                                        Text(
                                            text = result.displayTitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BatteryChargingFull,
                                    contentDescription = "Battery telemetry",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Live Device Battery", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${battery.statusLabel} · ${"%.1f".format(battery.temperatureC)}°C (sticky broadcast, zero service)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${battery.percent}%",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(76.dp)) }
        }
    }
}

@Composable
private fun SimpleRowCard(
    title: String,
    subtitle: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    isChecked: Boolean = false,
    onClick: (() -> Unit)? = null,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete item",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
