package com.example.lumora.ui.editor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lumora.core.export.ExportFormat
import com.example.lumora.core.export.ExportQuality
import com.example.lumora.core.export.ImageExporter
import com.example.lumora.core.filmframe.FilmBorderRenderer
import com.example.lumora.core.filter.DateStampRenderer
import com.example.lumora.core.filter.FilterEngine
import com.example.lumora.data.local.db.CustomPresetEntity
import com.example.lumora.data.model.AdjustmentParameters
import com.example.lumora.data.model.DateStampConfig
import com.example.lumora.data.model.EditDocument
import com.example.lumora.data.model.FilmBorder
import com.example.lumora.data.model.FilmBorderCatalog
import com.example.lumora.data.model.FilmBorderConfig
import com.example.lumora.data.model.FilterCatalog
import com.example.lumora.data.model.FilterPreset
import com.example.lumora.data.repository.BorderRepository
import com.example.lumora.data.repository.CustomPresetRepository
import com.example.lumora.data.repository.EditProjectRepository
import com.example.lumora.data.repository.FilterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import kotlin.math.max

import com.example.lumora.data.repository.UserPreferencesRepository

enum class EditorTab {
    FILTERS,
    ADJUST,
    CINEMATIC,
    BORDERS,
    DATE_STAMP,
    CROP
}

data class EditorUiState(
    val document: EditDocument = EditDocument(id = "", originalImagePath = ""),
    val originalPreviewBitmap: Bitmap? = null,
    val editedPreviewBitmap: Bitmap? = null,
    val isCompareMode: Boolean = false,
    val isProcessingPreview: Boolean = false,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val availableFilters: List<FilterPreset> = FilterCatalog.filters,
    val favoriteFilterIds: Set<Int> = setOf(23, 17, 1),
    val customPresets: List<CustomPresetEntity> = emptyList(),
    val availableBorders: List<FilmBorder> = FilmBorderCatalog.borders,
    val selectedTab: EditorTab = EditorTab.FILTERS,
    val showSavePresetDialog: Boolean = false,
    val isExporting: Boolean = false,
    val exportedUri: Uri? = null,
    val toastMessage: String? = null
)

@HiltViewModel
class EditorViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val filterRepository: FilterRepository,
    private val borderRepository: BorderRepository,
    private val customPresetRepository: CustomPresetRepository,
    private val editProjectRepository: EditProjectRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val filterEngine: FilterEngine,
    private val filmBorderRenderer: FilmBorderRenderer,
    private val dateStampRenderer: DateStampRenderer,
    private val imageExporter: ImageExporter,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    internal var defaultDispatcher: CoroutineDispatcher = Dispatchers.Default
    internal var ioDispatcher: CoroutineDispatcher = Dispatchers.IO

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private val historyStack = mutableListOf<EditDocument>()
    private var historyIndex = -1

    private var fullResolutionBitmap: Bitmap? = null
    private var previewBaseBitmap: Bitmap? = null
    private var renderJob: Job? = null

    init {
        // Observe custom presets & preferences
        viewModelScope.launch {
            customPresetRepository.getAllPresets().collect { presets ->
                _uiState.update { it.copy(customPresets = presets) }
            }
        }
        viewModelScope.launch {
            userPreferencesRepository.userPreferences.collect { prefs ->
                _uiState.update { it.copy(favoriteFilterIds = prefs.favoriteFilterIds) }
            }
        }
    }

    fun toggleFavoriteFilter(filterId: Int) {
        viewModelScope.launch {
            userPreferencesRepository.toggleFavoriteFilter(filterId)
        }
    }

    /**
     * Initializes the editor with an image path and optional existing project ID.
     */
    fun initImage(imagePath: String, projectId: String? = null) {
        var initialDoc = EditDocument(
            id = projectId ?: UUID.randomUUID().toString(),
            originalImagePath = imagePath
        )
        historyStack.clear()
        historyStack.add(initialDoc)
        historyIndex = 0

        _uiState.update {
            it.copy(
                document = initialDoc,
                canUndo = false,
                canRedo = false,
                isProcessingPreview = true
            )
        }

        viewModelScope.launch {
            val loadedFull = withContext(ioDispatcher) { loadBitmap(imagePath) }
            fullResolutionBitmap = loadedFull

            if (projectId != null) {
                val savedDoc = editProjectRepository.getProjectByIdSync(projectId)
                if (savedDoc != null) {
                    initialDoc = savedDoc
                    if (historyStack.isNotEmpty()) {
                        historyStack[0] = initialDoc
                    }
                    _uiState.update { current ->
                        current.copy(document = initialDoc)
                    }
                }
            }

            if (loadedFull != null) {
                val scaledPreview = createScaledPreview(loadedFull, maxDimension = 1080)
                previewBaseBitmap = scaledPreview

                _uiState.update {
                    it.copy(
                        originalPreviewBitmap = scaledPreview,
                        isProcessingPreview = false
                    )
                }

                renderPreview(_uiState.value.document)
            } else {
                _uiState.update {
                    it.copy(
                        isProcessingPreview = false
                    )
                }
            }
        }
    }

    private fun pushDocument(newDoc: EditDocument) {
        if (historyIndex < historyStack.lastIndex) {
            historyStack.subList(historyIndex + 1, historyStack.size).clear()
        }
        historyStack.add(newDoc)
        historyIndex = historyStack.lastIndex

        _uiState.update {
            it.copy(
                document = newDoc,
                canUndo = historyIndex > 0,
                canRedo = historyIndex < historyStack.lastIndex
            )
        }

        renderPreview(newDoc)
    }

    fun undo() {
        if (historyIndex > 0) {
            historyIndex--
            val doc = historyStack[historyIndex]
            _uiState.update {
                it.copy(
                    document = doc,
                    canUndo = historyIndex > 0,
                    canRedo = historyIndex < historyStack.lastIndex
                )
            }
            renderPreview(doc)
        }
    }

    fun redo() {
        if (historyIndex < historyStack.lastIndex) {
            historyIndex++
            val doc = historyStack[historyIndex]
            _uiState.update {
                it.copy(
                    document = doc,
                    canUndo = historyIndex > 0,
                    canRedo = historyIndex < historyStack.lastIndex
                )
            }
            renderPreview(doc)
        }
    }

    fun reset() {
        val current = _uiState.value.document
        val resetDoc = EditDocument(
            id = current.id,
            originalImagePath = current.originalImagePath
        )
        pushDocument(resetDoc)
    }

    fun setTab(tab: EditorTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun toggleCompare(isComparing: Boolean) {
        _uiState.update { it.copy(isCompareMode = isComparing) }
    }

    fun selectFilter(filterId: Int) {
        val current = _uiState.value.document
        if (current.filterId != filterId) {
            pushDocument(current.copy(filterId = filterId))
        }
    }

    fun setFilterIntensity(intensity: Float) {
        val current = _uiState.value.document
        val updated = current.copy(filterIntensity = intensity)
        _uiState.update { it.copy(document = updated) }
        renderPreview(updated)
    }

    fun updateAdjustments(adjustments: AdjustmentParameters) {
        val current = _uiState.value.document
        pushDocument(current.copy(adjustments = adjustments))
    }

    fun selectBorder(borderId: Int?) {
        val current = _uiState.value.document
        val newConfig = if (borderId != null) {
            val borderSpec = FilmBorderCatalog.getBorderById(borderId)
            current.borderConfig.copy(
                borderId = borderId,
                thickness = borderSpec?.defaultThickness ?: current.borderConfig.thickness,
                opacity = borderSpec?.defaultOpacity ?: current.borderConfig.opacity,
                cornerRadius = borderSpec?.defaultCornerRadius ?: current.borderConfig.cornerRadius
            )
        } else {
            current.borderConfig
        }
        pushDocument(current.copy(borderId = borderId, borderConfig = newConfig))
    }

    fun updateBorderConfig(borderConfig: FilmBorderConfig) {
        val current = _uiState.value.document
        pushDocument(current.copy(borderConfig = borderConfig))
    }

    fun updateDateStampConfig(dateStampConfig: DateStampConfig) {
        val current = _uiState.value.document
        pushDocument(current.copy(dateStampConfig = dateStampConfig))
    }

    fun setCropAspectRatio(aspectRatio: Float?) {
        val current = _uiState.value.document
        pushDocument(current.copy(cropAspectRatio = aspectRatio))
    }

    fun rotate90Degrees() {
        val current = _uiState.value.document
        val newDeg = (current.rotateDegrees + 90f) % 360f
        pushDocument(current.copy(rotateDegrees = newDeg))
    }

    fun showSavePresetDialog(show: Boolean) {
        _uiState.update { it.copy(showSavePresetDialog = show) }
    }

    fun saveCustomPreset(name: String, category: String = "Custom", description: String = "") {
        viewModelScope.launch {
            val currentAdjustments = _uiState.value.document.adjustments
            customPresetRepository.savePreset(
                name = name,
                category = category,
                description = description,
                adjustments = currentAdjustments
            )
            _uiState.update {
                it.copy(
                    showSavePresetDialog = false,
                    toastMessage = "Saved preset \"$name\""
                )
            }
        }
    }

    fun saveProject() {
        viewModelScope.launch {
            editProjectRepository.saveProject(_uiState.value.document)
            _uiState.update { it.copy(toastMessage = "Project saved to database") }
        }
    }

    fun exportImage(format: ExportFormat = ExportFormat.JPEG, quality: ExportQuality = ExportQuality.HIGH) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            val uri = imageExporter.exportImage(
                document = _uiState.value.document,
                sourceBitmap = fullResolutionBitmap,
                format = format,
                quality = quality
            )
            _uiState.update {
                it.copy(
                    isExporting = false,
                    exportedUri = uri,
                    toastMessage = if (uri != null) "Exported to Pictures/LUMORA" else "Export failed"
                )
            }
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun renderPreview(doc: EditDocument) {
        val base = previewBaseBitmap ?: return
        renderJob?.cancel()
        renderJob = viewModelScope.launch(defaultDispatcher) {
            _uiState.update { it.copy(isProcessingPreview = true) }

            // 1. Rotation & Crop
            var processed = applyTransformations(base, doc.rotateDegrees, doc.cropAspectRatio)

            // 2. Filter & Adjustments
            val preset = FilterCatalog.getFilterById(doc.filterId) ?: FilterCatalog.filters.first()
            processed = filterEngine.applyFilter(processed, preset, doc.filterIntensity)
            processed = filterEngine.applyAdjustments(processed, doc.adjustments, 1.0f)

            // 3. Film Border
            if (doc.borderId != null) {
                processed = filmBorderRenderer.applyBorder(processed, doc.borderConfig)
            }

            // 4. Date Stamp
            if (doc.dateStampConfig.enabled) {
                processed = dateStampRenderer.applyDateStamp(processed, doc.dateStampConfig)
            }

            val finalResult = processed
            _uiState.update {
                it.copy(
                    editedPreviewBitmap = finalResult,
                    isProcessingPreview = false
                )
            }
        }
    }

    private fun loadBitmap(path: String): Bitmap? {
        return try {
            val file = File(path)
            if (file.exists()) {
                BitmapFactory.decodeFile(file.absolutePath)
            } else {
                val uri = Uri.parse(path)
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun createScaledPreview(src: Bitmap, maxDimension: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxDimension && h <= maxDimension) return src

        val scale = maxDimension.toFloat() / max(w, h).toFloat()
        val targetW = (w * scale).toInt().coerceAtLeast(1)
        val targetH = (h * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, targetW, targetH, true)
    }

    private fun applyTransformations(src: Bitmap, rotateDegrees: Float, cropAspectRatio: Float?): Bitmap {
        var result = src

        if (rotateDegrees != 0f) {
            val matrix = Matrix().apply { postRotate(rotateDegrees) }
            result = Bitmap.createBitmap(result, 0, 0, result.width, result.height, matrix, true)
        }

        if (cropAspectRatio != null && cropAspectRatio > 0f) {
            val srcRatio = result.width.toFloat() / result.height.toFloat()
            if (Math.abs(srcRatio - cropAspectRatio) > 0.01f) {
                val targetW: Int
                val targetH: Int
                if (srcRatio > cropAspectRatio) {
                    targetH = result.height
                    targetW = (targetH * cropAspectRatio).toInt().coerceIn(1, result.width)
                } else {
                    targetW = result.width
                    targetH = (targetW / cropAspectRatio).toInt().coerceIn(1, result.height)
                }
                val startX = (result.width - targetW) / 2
                val startY = (result.height - targetH) / 2
                result = Bitmap.createBitmap(result, startX, startY, targetW, targetH)
            }
        }

        return result
    }
}
