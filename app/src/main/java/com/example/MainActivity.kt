package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesomeMosaic
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.domain.model.WidgetDesign
import com.example.ui.components.ManualAddWidgetGuideSheet
import com.example.ui.components.PreviewDataState
import com.example.ui.components.WidgetRemovalGuideSheet
import com.example.ui.screens.ContentHubScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudioHomeScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.theme.WidgetCraftTheme
import com.example.ui.viewmodel.EditorViewModel
import com.example.ui.viewmodel.StudioViewModel
import com.example.widget.PinRequestResult
import com.example.widget.WidgetPinHelper

private const val ROUTE_HOME = "home"
private const val ROUTE_TEMPLATES = "templates"
private const val ROUTE_DATA = "data"
private const val ROUTE_GUIDE = "guide"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_EDITOR = "editor/{designId}"

private data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val studioTabs = listOf(
    NavTabItem(ROUTE_HOME, "Widgets", Icons.Rounded.Widgets, Icons.Outlined.Widgets, "nav_home"),
    NavTabItem(ROUTE_TEMPLATES, "Templates", Icons.Rounded.AutoAwesomeMosaic, Icons.Outlined.AutoAwesomeMosaic, "nav_templates"),
    NavTabItem(ROUTE_DATA, "Data", Icons.Rounded.Checklist, Icons.Outlined.Checklist, "nav_data"),
    NavTabItem(ROUTE_GUIDE, "Guide", Icons.Rounded.HelpOutline, Icons.Outlined.HelpOutline, "nav_guide"),
    NavTabItem(ROUTE_SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val studioVm: StudioViewModel = viewModel()
            val settings by studioVm.settings.collectAsStateWithLifecycle()
            WidgetCraftTheme(themeMode = settings.themeMode) {
                WidgetCraftAppRoot(studioViewModel = studioVm)
            }
        }
    }
}

@Composable
private fun WidgetCraftAppRoot(
    studioViewModel: StudioViewModel,
    editorViewModel: EditorViewModel = viewModel()
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isInEditor = currentRoute?.startsWith("editor/") == true

    val settings by studioViewModel.settings.collectAsStateWithLifecycle()
    val designs by studioViewModel.customDesigns.collectAsStateWithLifecycle()
    val bindings by studioViewModel.bindings.collectAsStateWithLifecycle()
    val tasks by studioViewModel.tasks.collectAsStateWithLifecycle()
    val events by studioViewModel.events.collectAsStateWithLifecycle()
    val reminders by studioViewModel.reminders.collectAsStateWithLifecycle()
    val notes by studioViewModel.notes.collectAsStateWithLifecycle()
    val countdowns by studioViewModel.countdowns.collectAsStateWithLifecycle()
    val weather by studioViewModel.weather.collectAsStateWithLifecycle()
    val battery by studioViewModel.battery.collectAsStateWithLifecycle()
    val cityResults by studioViewModel.cityResults.collectAsStateWithLifecycle()
    val isRefreshing by studioViewModel.isRefreshing.collectAsStateWithLifecycle()
    val statusMessage by studioViewModel.statusMessage.collectAsStateWithLifecycle()
    val lastPinResult by studioViewModel.lastPinResult.collectAsStateWithLifecycle()

    val previewData = remember(tasks, events, reminders, notes, countdowns, weather, battery, settings) {
        PreviewDataState(
            tasks = tasks,
            events = events,
            reminders = reminders,
            notes = notes,
            countdowns = countdowns,
            weather = weather,
            battery = battery,
            timeFormatPattern = settings.timeFormat.pattern,
            dateFormatPattern = settings.dateFormat.pattern
        )
    }

    val snackbarHostState = remember { SnackbarHostState() }
    var showRemovalGuide by remember { mutableStateOf(false) }
    var manualPinTarget by remember { mutableStateOf<WidgetDesign?>(null) }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        studioViewModel.clearStatusMessage()
    }

    LaunchedEffect(lastPinResult) {
        if (lastPinResult == PinRequestResult.UNSUPPORTED_LAUNCHER) {
            manualPinTarget = designs.firstOrNull()
            studioViewModel.clearPinResult()
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp && !isInEditor

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!isInEditor && !useNavRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        studioTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (currentRoute == ROUTE_HOME) {
                    FloatingActionButton(
                        onClick = { navController.navigate("editor/new") },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_create_widget")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Create new widget")
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (useNavRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        studioTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier.weight(1f).fillMaxSize()
                ) {
                    composable(ROUTE_HOME) {
                        StudioHomeScreen(
                            designs = designs,
                            bindings = bindings,
                            previewData = previewData,
                            isRefreshing = isRefreshing,
                            onCreateNew = { navController.navigate("editor/new") },
                            onEditDesign = { id -> navController.navigate("editor/$id") },
                            onDuplicateDesign = studioViewModel::duplicateWidget,
                            onDeleteDesign = studioViewModel::deleteWidget,
                            onPinDesign = { design ->
                                val supported = WidgetPinHelper.isPinSupported(context)
                                if (supported) {
                                    studioViewModel.requestPinToHomeScreen(design)
                                } else {
                                    manualPinTarget = design
                                }
                            },
                            onToggleTask = studioViewModel::toggleTask,
                            onNextSlide = studioViewModel::advanceSlide,
                            onRefreshAll = { studioViewModel.refreshAllDataAndWidgets(forceWeather = true) },
                            onOpenTemplates = { navigateToTab(ROUTE_TEMPLATES) },
                            onOpenRemovalGuide = { showRemovalGuide = true }
                        )
                    }

                    composable(ROUTE_TEMPLATES) {
                        TemplatesScreen(
                            templates = studioViewModel.templates,
                            previewData = previewData,
                            onUseTemplate = { tpl ->
                                studioViewModel.createFromTemplate(tpl.id) { createdId ->
                                    navController.navigate("editor/$createdId")
                                }
                            }
                        )
                    }

                    composable(ROUTE_DATA) {
                        ContentHubScreen(
                            tasks = tasks,
                            events = events,
                            reminders = reminders,
                            notes = notes,
                            countdowns = countdowns,
                            weather = weather,
                            battery = battery,
                            cityResults = cityResults,
                            isRefreshing = isRefreshing,
                            onAddTask = { studioViewModel.addTask(it) },
                            onToggleTask = studioViewModel::toggleTask,
                            onDeleteTask = studioViewModel::deleteTask,
                            onAddEvent = studioViewModel::addEvent,
                            onDeleteEvent = studioViewModel::deleteEvent,
                            onAddReminder = studioViewModel::addReminder,
                            onToggleReminder = studioViewModel::toggleReminder,
                            onDeleteReminder = studioViewModel::deleteReminder,
                            onSaveNote = studioViewModel::saveNote,
                            onDeleteNote = studioViewModel::deleteNote,
                            onAddCountdown = studioViewModel::addCountdown,
                            onDeleteCountdown = studioViewModel::deleteCountdown,
                            onSearchCities = studioViewModel::searchCities,
                            onSelectCity = studioViewModel::selectCity,
                            onToggleWeatherUnit = studioViewModel::toggleWeatherUnit,
                            onRefreshWeather = { studioViewModel.refreshAllDataAndWidgets(forceWeather = true) }
                        )
                    }

                    composable(ROUTE_GUIDE) {
                        GuideScreen(
                            placedWidgetCount = bindings.size,
                            savedDesignCount = designs.size,
                            pinSupported = WidgetPinHelper.isPinSupported(context),
                            isRefreshing = isRefreshing,
                            onRefreshAll = { studioViewModel.refreshAllDataAndWidgets(forceWeather = true) },
                            onClearCache = studioViewModel::clearBitmapCache
                        )
                    }

                    composable(ROUTE_SETTINGS) {
                        SettingsScreen(
                            settings = settings,
                            isUsingFahrenheit = weather?.isUsingFahrenheit == true,
                            savedWidgetCount = designs.size,
                            placedWidgetCount = bindings.size,
                            onThemeModeChange = studioViewModel::setThemeMode,
                            onTimeFormatChange = studioViewModel::setTimeFormat,
                            onDateFormatChange = studioViewModel::setDateFormat,
                            onDefaultRefreshChange = studioViewModel::setDefaultRefreshMinutes,
                            onToggleTemperatureUnit = studioViewModel::toggleWeatherUnit,
                            onExportBackupJson = studioViewModel::exportBackupJson,
                            onImportBackupJson = studioViewModel::importBackupJson,
                            onClearImageCache = studioViewModel::clearBitmapCache,
                            onClearAllData = studioViewModel::clearAllLocalData,
                            onFeedback = studioViewModel::showFeedback
                        )
                    }

                    composable(
                        route = ROUTE_EDITOR,
                        arguments = listOf(navArgument("designId") { type = NavType.StringType })
                    ) { entry ->
                        val designId = entry.arguments?.getString("designId") ?: "new"
                        EditorScreen(
                            designId = designId,
                            viewModel = editorViewModel,
                            previewData = previewData,
                            onToggleTask = studioViewModel::toggleTask,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    if (showRemovalGuide) {
        WidgetRemovalGuideSheet(onDismiss = { showRemovalGuide = false })
    }

    manualPinTarget?.let { design ->
        ManualAddWidgetGuideSheet(
            sizeLabel = "${design.sizePreset.displayName} (${design.sizePreset.gridLabel})",
            onDismiss = { manualPinTarget = null },
            onTryPinAgain = { studioViewModel.requestPinToHomeScreen(design) }
        )
    }
}
