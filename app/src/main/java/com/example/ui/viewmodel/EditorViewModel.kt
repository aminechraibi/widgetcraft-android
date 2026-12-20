package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.WidgetCraftApp
import com.example.domain.model.WidgetActionType
import com.example.domain.model.WidgetBlock
import com.example.domain.model.WidgetBlockType
import com.example.domain.model.WidgetCategory
import com.example.domain.model.WidgetDesign
import com.example.domain.model.WidgetFontFamily
import com.example.domain.model.WidgetLayoutType
import com.example.domain.model.WidgetSizePreset
import com.example.domain.model.WidgetStyleConfig
import com.example.widget.WidgetPinHelper
import com.example.widget.WidgetUpdateCoordinator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class EditorUiState(
    val design: WidgetDesign? = null,
    val selectedBlockId: String? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val hasUnsavedChanges: Boolean = false,
    val feedbackMessage: String? = null
)

class EditorViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as WidgetCraftApp
    private val repo = app.container.repository

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private val undoStack = ArrayDeque<WidgetDesign>()
    private val redoStack = ArrayDeque<WidgetDesign>()

    fun loadDesign(designId: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            undoStack.clear()
            redoStack.clear()

            val defaultRefresh = app.container.preferencesRepository.settings
                .firstOrNull()?.defaultRefreshMinutes ?: 30

            val loaded = if (designId.isNullOrBlank() || designId == "new") {
                WidgetDesign(
                    id = "w_${UUID.randomUUID().toString().take(8)}",
                    name = "Untitled Widget",
                    category = WidgetCategory.PRODUCTIVITY,
                    sizePreset = WidgetSizePreset.WIDE_4X2,
                    layoutType = WidgetLayoutType.GRID,
                    refreshIntervalMinutes = defaultRefresh,
                    autoRotateMinutes = 0,
                    style = WidgetStyleConfig(),
                    blocks = listOf(
                        WidgetBlock(
                            id = "blk_${UUID.randomUUID().toString().take(6)}",
                            type = WidgetBlockType.CLOCK,
                            title = "Today",
                            actionType = WidgetActionType.OPEN_CLOCK
                        ),
                        WidgetBlock(
                            id = "blk_${UUID.randomUUID().toString().take(6)}",
                            type = WidgetBlockType.TASK_LIST,
                            title = "Top Tasks",
                            maxItems = 3,
                            actionType = WidgetActionType.TOGGLE_TASK
                        )
                    )
                )
            } else {
                repo.getDesignById(designId) ?: WidgetDesign(
                    id = "w_${UUID.randomUUID().toString().take(8)}",
                    name = "Custom Widget",
                    category = WidgetCategory.PRODUCTIVITY,
                    sizePreset = WidgetSizePreset.WIDE_4X2,
                    layoutType = WidgetLayoutType.GRID,
                    refreshIntervalMinutes = 30,
                    autoRotateMinutes = 0,
                    style = WidgetStyleConfig(),
                    blocks = emptyList()
                )
            }

            _uiState.value = EditorUiState(
                design = loaded,
                selectedBlockId = loaded.blocks.firstOrNull()?.id,
                isLoading = false
            )
        }
    }

    private fun mutate(recordHistory: Boolean = true, transform: (WidgetDesign) -> WidgetDesign) {
        val current = _uiState.value.design ?: return
        val next = transform(current)
        if (next == current) return
        if (recordHistory) {
            undoStack.addLast(current)
            if (undoStack.size > 30) undoStack.removeFirst()
            redoStack.clear()
        }
        _uiState.update {
            it.copy(
                design = next,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                hasUnsavedChanges = true
            )
        }
    }

    fun undo() {
        val current = _uiState.value.design ?: return
        val previous = undoStack.removeLastOrNull() ?: return
        redoStack.addLast(current)
        _uiState.update {
            it.copy(
                design = previous,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                hasUnsavedChanges = true
            )
        }
    }

    fun redo() {
        val current = _uiState.value.design ?: return
        val next = redoStack.removeLastOrNull() ?: return
        undoStack.addLast(current)
        _uiState.update {
            it.copy(
                design = next,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                hasUnsavedChanges = true
            )
        }
    }

    fun updateName(name: String) = mutate(recordHistory = false) { it.copy(name = name) }

    fun updateCategory(category: WidgetCategory) = mutate { it.copy(category = category) }

    fun updateSizePreset(preset: WidgetSizePreset) = mutate { it.copy(sizePreset = preset) }

    fun updateLayoutType(layoutType: WidgetLayoutType) = mutate { it.copy(layoutType = layoutType) }

    fun updateRefreshInterval(minutes: Int) = mutate {
        it.copy(refreshIntervalMinutes = if (minutes <= 0) 0 else minutes.coerceAtLeast(15))
    }

    fun updateAutoRotateMinutes(minutes: Int) = mutate {
        it.copy(autoRotateMinutes = if (minutes <= 0) 0 else minutes.coerceAtLeast(15))
    }

    fun updateStyle(transform: (WidgetStyleConfig) -> WidgetStyleConfig) = mutate {
        it.copy(style = transform(it.style))
    }

    fun updateFontFamily(fontFamily: WidgetFontFamily) = updateStyle { it.copy(fontFamily = fontFamily) }

    fun selectBlock(blockId: String?) {
        _uiState.update { it.copy(selectedBlockId = blockId) }
    }

    fun addBlock(type: WidgetBlockType) {
        val newBlock = WidgetBlock(
            id = "blk_${UUID.randomUUID().toString().take(6)}",
            type = type,
            title = type.displayName,
            iconKey = type.defaultIconKey,
            actionType = when (type) {
                WidgetBlockType.CLOCK -> WidgetActionType.OPEN_CLOCK
                WidgetBlockType.CALENDAR, WidgetBlockType.UPCOMING_EVENTS -> WidgetActionType.OPEN_CALENDAR
                WidgetBlockType.TASK_LIST -> WidgetActionType.TOGGLE_TASK
                WidgetBlockType.SLIDER_ITEM -> WidgetActionType.NEXT_SLIDE
                WidgetBlockType.WEATHER, WidgetBlockType.BATTERY -> WidgetActionType.REFRESH_WIDGET
                else -> WidgetActionType.OPEN_APP
            }
        )
        mutate { current -> current.copy(blocks = current.blocks + newBlock) }
        selectBlock(newBlock.id)
    }

    fun removeBlock(blockId: String) {
        mutate { current ->
            val updated = current.blocks.filterNot { it.id == blockId }
            current.copy(blocks = updated)
        }
        val remaining = _uiState.value.design?.blocks?.firstOrNull()?.id
        if (_uiState.value.selectedBlockId == blockId) {
            selectBlock(remaining)
        }
    }

    fun moveBlock(fromIndex: Int, toIndex: Int) {
        mutate { current ->
            if (fromIndex !in current.blocks.indices || toIndex !in current.blocks.indices || fromIndex == toIndex) {
                return@mutate current
            }
            val list = current.blocks.toMutableList()
            val item = list.removeAt(fromIndex)
            list.add(toIndex, item)
            current.copy(blocks = list)
        }
    }

    fun updateBlock(blockId: String, transform: (WidgetBlock) -> WidgetBlock) {
        mutate { current ->
            current.copy(blocks = current.blocks.map { if (it.id == blockId) transform(it) else it })
        }
    }

    fun stepPreviewSlide() {
        val design = _uiState.value.design ?: return
        val sliderCount = design.blocks.firstOrNull { it.sliderItems.isNotEmpty() }?.sliderItems?.size ?: 1
        mutate(recordHistory = false) {
            it.copy(currentSlideIndex = (it.currentSlideIndex + 1) % sliderCount.coerceAtLeast(1))
        }
    }

    fun saveAndPush(pinAfterSave: Boolean = false, onSaved: ((WidgetDesign) -> Unit)? = null) {
        val design = _uiState.value.design ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val saved = repo.saveDesign(design)
            WidgetUpdateCoordinator.refreshAllPlacedWidgets(getApplication())
            WidgetUpdateCoordinator.reconcilePeriodicSchedule(getApplication(), forceReplace = true)
            _uiState.update {
                it.copy(
                    design = saved,
                    isSaving = false,
                    hasUnsavedChanges = false,
                    feedbackMessage = if (pinAfterSave) {
                        val res = WidgetPinHelper.requestPin(getApplication(), saved.id, saved.sizePreset)
                        when (res) {
                            com.example.widget.PinRequestResult.REQUESTED -> "Saved! Confirm widget placement on launcher"
                            com.example.widget.PinRequestResult.UNSUPPORTED_LAUNCHER -> "Saved! Long-press home screen to add it"
                            com.example.widget.PinRequestResult.FAILED -> "Saved! Could not launch pin prompt"
                        }
                    } else {
                        "Widget saved & synced to home screen"
                    }
                )
            }
            onSaved?.invoke(saved)
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
