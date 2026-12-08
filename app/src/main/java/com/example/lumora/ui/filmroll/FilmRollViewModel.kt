package com.example.lumora.ui.filmroll

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lumora.data.model.FilterCatalog
import com.example.lumora.data.model.FilterPreset
import com.example.lumora.data.repository.FilterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject

data class FilmRollUiState(
    val rollNumber: Int = 1,
    val rollCapacity: Int = 24, // 24 or 36
    val selectedFilter: FilterPreset = FilterCatalog.filters.first(),
    val availableFilters: List<FilterPreset> = FilterCatalog.filters,
    val capturedFrames: List<FilmRollFrame> = emptyList(),
    val isRollComplete: Boolean = false,
    val selectedFrameForReview: FilmRollFrame? = null,
    val isCapturingFrame: Boolean = false,
    val toastMessage: String? = null
)

@HiltViewModel
class FilmRollViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val filterRepository: FilterRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FilmRollUiState())
    val uiState: StateFlow<FilmRollUiState> = _uiState.asStateFlow()

    init {
        val filters = filterRepository.getFilters()
        if (filters.isNotEmpty()) {
            _uiState.update { it.copy(availableFilters = filters, selectedFilter = filters.first()) }
        }
    }

    fun setRollCapacity(capacity: Int) {
        if (capacity in listOf(24, 36) && _uiState.value.capturedFrames.isEmpty()) {
            _uiState.update { it.copy(rollCapacity = capacity) }
        }
    }

    fun setFilter(filter: FilterPreset) {
        if (_uiState.value.capturedFrames.isEmpty()) {
            _uiState.update { it.copy(selectedFilter = filter) }
        }
    }

    fun captureFrame(imageUri: String? = null) {
        val state = _uiState.value
        if (state.isRollComplete || state.capturedFrames.size >= state.rollCapacity) return

        viewModelScope.launch {
            _uiState.update { it.copy(isCapturingFrame = true) }

            val nextIndex = state.capturedFrames.size + 1
            val finalUri = imageUri ?: generateMockFilmFrame(nextIndex, state.selectedFilter.name)

            val frame = FilmRollFrame(
                id = UUID.randomUUID().toString(),
                frameIndex = nextIndex,
                imageUri = finalUri,
                filterName = state.selectedFilter.name
            )

            val updatedList = state.capturedFrames + frame
            val isComplete = updatedList.size >= state.rollCapacity

            _uiState.update {
                it.copy(
                    capturedFrames = updatedList,
                    isRollComplete = isComplete,
                    isCapturingFrame = false,
                    toastMessage = if (isComplete) "Film Roll Completed! Contact Sheet ready." else "Frame $nextIndex captured."
                )
            }
        }
    }

    fun completeRollManually() {
        if (_uiState.value.capturedFrames.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    isRollComplete = true,
                    toastMessage = "Roll completed manually!"
                )
            }
        }
    }

    fun startNewRoll() {
        _uiState.update { current ->
            current.copy(
                rollNumber = current.rollNumber + 1,
                capturedFrames = emptyList(),
                isRollComplete = false,
                selectedFrameForReview = null,
                toastMessage = "Started Roll #${current.rollNumber + 1}"
            )
        }
    }

    fun selectFrameForReview(frame: FilmRollFrame?) {
        _uiState.update { it.copy(selectedFrameForReview = frame) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun generateMockFilmFrame(frameIndex: Int, filterName: String): String {
        val dir = File(context.cacheDir, "film_roll_frames")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, "roll_frame_${frameIndex}_${System.currentTimeMillis()}.jpg")

        val bitmap = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#1C1610"))

        val paint = Paint().apply {
            color = Color.parseColor("#D6A15D")
            textSize = 36f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("LUMORA FILM FRAME #$frameIndex", 400f, 280f, paint)

        val subPaint = Paint().apply {
            color = Color.parseColor("#A6A29C")
            textSize = 24f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Filter: $filterName", 400f, 340f, subPaint)

        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        return file.absolutePath
    }
}
