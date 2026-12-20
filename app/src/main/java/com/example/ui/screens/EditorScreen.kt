package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.PreviewDataState
import com.example.ui.components.WidgetPreviewSurface
import com.example.ui.viewmodel.EditorViewModel

private enum class EditorTab(val label: String) {
    BLOCKS("Blocks"),
    LAYOUT("Layout"),
    STYLE("Style"),
    REFRESH("Refresh")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    designId: String,
    viewModel: EditorViewModel,
    previewData: PreviewDataState,
    onToggleTask: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var activeTab by remember { mutableStateOf(EditorTab.BLOCKS) }
    var showFullscreenPreview by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.updateStyle {
                it.copy(
                    customImageUri = uri.toString(),
                    bundledImageKey = null,
                    textColorHex = "#FFFFFF",
                    mutedTextColorHex = "#E2E8F0"
                )
            }
        }
    }

    LaunchedEffect(designId) {
        viewModel.loadDesign(designId)
    }

    LaunchedEffect(state.feedbackMessage) {
        val msg = state.feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearFeedback()
    }

    BackHandler { onBack() }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Text(
                        text = "Widget Editor",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    IconButton(
                        onClick = viewModel::undo,
                        enabled = state.canUndo,
                        modifier = Modifier.testTag("editor_undo_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo")
                    }
                    IconButton(
                        onClick = viewModel::redo,
                        enabled = state.canRedo,
                        modifier = Modifier.testTag("editor_redo_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "Redo")
                    }
                    IconButton(
                        onClick = { showFullscreenPreview = true },
                        modifier = Modifier.testTag("editor_fullscreen_preview_button")
                    ) {
                        Icon(Icons.Rounded.Fullscreen, contentDescription = "Fullscreen preview")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.saveAndPush(pinAfterSave = false) },
                        enabled = !state.isSaving,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("editor_save_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save & Sync")
                    }
                    Button(
                        onClick = { viewModel.saveAndPush(pinAfterSave = true) },
                        enabled = !state.isSaving,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("editor_pin_button")
                    ) {
                        Icon(Icons.Rounded.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add to Home")
                    }
                }
            }
        }
    ) { innerPadding ->
        val design = state.design
        if (state.isLoading || design == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Interactive Preview Stage
            val stageScale = when {
                design.sizePreset.previewHeightDp > 260 -> 0.66f
                design.sizePreset.previewWidthDp > 260 -> 0.90f
                else -> 1.0f
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(228.dp)
                    .clip(RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_home_wallpaper_light_1797754745506),
                    contentDescription = "Home screen preview backdrop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                WidgetPreviewSurface(
                    design = design,
                    data = previewData,
                    scaleFactor = stageScale,
                    selectedBlockId = state.selectedBlockId,
                    onBlockClick = { viewModel.selectBlock(it.id) },
                    onToggleTask = onToggleTask,
                    onNextSlide = viewModel::stepPreviewSlide
                )
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${design.sizePreset.gridLabel} Live",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Widget name field
            OutlinedTextField(
                value = design.name,
                onValueChange = viewModel::updateName,
                label = { Text("Widget Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("editor_name_input")
            )

            // Inspector Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EditorTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.label) },
                        modifier = Modifier.weight(1f).testTag("editor_tab_${tab.name.lowercase()}")
                    )
                }
            }

            when (activeTab) {
                EditorTab.BLOCKS -> BlocksInspectorTab(
                    design = design,
                    selectedBlockId = state.selectedBlockId,
                    onSelectBlock = viewModel::selectBlock,
                    onAddBlock = viewModel::addBlock,
                    onRemoveBlock = viewModel::removeBlock,
                    onMoveBlock = viewModel::moveBlock,
                    onUpdateBlock = viewModel::updateBlock
                )

                EditorTab.LAYOUT -> LayoutInspectorTab(
                    design = design,
                    onUpdateSize = viewModel::updateSizePreset,
                    onUpdateLayout = viewModel::updateLayoutType
                )

                EditorTab.STYLE -> StyleInspectorTab(
                    style = design.style,
                    onUpdateStyle = viewModel::updateStyle,
                    onPickPhoto = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                )

                EditorTab.REFRESH -> RefreshInspectorTab(
                    design = design,
                    onUpdateRefresh = viewModel::updateRefreshInterval,
                    onUpdateAutoRotate = viewModel::updateAutoRotateMinutes
                )
            }

            Spacer(Modifier.height(24.dp))
        }

        if (showFullscreenPreview) {
            Dialog(
                onDismissRequest = { showFullscreenPreview = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { showFullscreenPreview = false }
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
                        scaleFactor = if (design.sizePreset.previewWidthDp > 250) 1.0f else 1.15f,
                        onToggleTask = onToggleTask,
                        onNextSlide = viewModel::stepPreviewSlide,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(24.dp)
                            .clickable { showFullscreenPreview = false }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close preview",
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}
