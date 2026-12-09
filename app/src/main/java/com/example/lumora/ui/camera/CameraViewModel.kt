package com.example.lumora.ui.camera

import android.content.Context
import android.graphics.Bitmap
import android.util.Range
import androidx.camera.core.CameraSelector
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lumora.core.camera.CameraManager
import com.example.lumora.core.camera.CameraMode
import com.example.lumora.core.filter.DateStampRenderer
import com.example.lumora.core.filter.FilterEngine
import com.example.lumora.data.model.AspectRatioOption
import com.example.lumora.data.model.DateStampConfig
import com.example.lumora.data.model.FilterCatalog
import com.example.lumora.data.model.FilterPreset
import com.example.lumora.data.model.FlashMode
import com.example.lumora.data.model.GridOverlayType
import com.example.lumora.data.model.TimerOption
import com.example.lumora.data.repository.FilterRepository
import com.example.lumora.data.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

data class CameraUiState(
    val cameraMode: CameraMode = CameraMode.PHOTO,
    val isRecordingVideo: Boolean = false,
    val recordingDurationSeconds: Int = 0,
    val recentVideoPath: String? = null,
    val activeFilter: FilterPreset = FilterCatalog.filters.first(),
    val filterIntensity: Float = 1.0f,
    val lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    val flashMode: FlashMode = FlashMode.OFF,
    val timerOption: TimerOption = TimerOption.OFF,
    val timerCountdown: Int? = null,
    val gridOverlayType: GridOverlayType = GridOverlayType.NONE,
    val aspectRatio: AspectRatioOption = AspectRatioOption.RATIO_4_3,
    val dateStampConfig: DateStampConfig = DateStampConfig(),
    val exposureIndex: Int = 0,
    val exposureEV: Float = 0.0f,
    val exposureRange: Range<Int>? = null,
    val focusPoint: Offset? = null,
    val focusAlpha: Float = 0.0f,
    val isFocusing: Boolean = false,
    val isCapturing: Boolean = false,
    val recentCapturedPhoto: Bitmap? = null,
    val recentPhotoPath: String? = null,
    val availableFilters: List<FilterPreset> = FilterCatalog.filters,
    val isFilterIntensitySliderVisible: Boolean = false,
    val showExposureSlider: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class CameraViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val filterRepository: FilterRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val filterEngine: FilterEngine,
    private val dateStampRenderer: DateStampRenderer
) : ViewModel() {

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var recordingTimerJob: Job? = null

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val filters = filterRepository.getFilters()
            userPreferencesRepository.userPreferences.collect { prefs ->
                _uiState.update { current ->
                    current.copy(
                        availableFilters = filters.ifEmpty { FilterCatalog.filters },
                        flashMode = prefs.flashMode,
                        aspectRatio = prefs.aspectRatio,
                        timerOption = prefs.timer,
                        gridOverlayType = prefs.gridOverlayType,
                        filterIntensity = prefs.defaultFilterIntensity
                    )
                }
            }
        }
    }

    fun setCameraMode(mode: CameraMode) {
        if (_uiState.value.isRecordingVideo) return
        _uiState.update { it.copy(cameraMode = mode) }
    }

    fun selectFilter(filter: FilterPreset) {
        _uiState.update { current ->
            if (current.activeFilter.id == filter.id) {
                current.copy(isFilterIntensitySliderVisible = !current.isFilterIntensitySliderVisible)
            } else {
                current.copy(activeFilter = filter)
            }
        }
    }

    fun setFilterIntensity(intensity: Float) {
        val clamped = intensity.coerceIn(0f, 1f)
        _uiState.update { it.copy(filterIntensity = clamped) }
    }

    fun toggleFilterIntensitySlider() {
        _uiState.update { it.copy(isFilterIntensitySliderVisible = !it.isFilterIntensitySliderVisible) }
    }

    fun toggleLens() {
        _uiState.update { current ->
            val newLens = if (current.lensFacing == CameraSelector.LENS_FACING_BACK) {
                CameraSelector.LENS_FACING_FRONT
            } else {
                CameraSelector.LENS_FACING_BACK
            }
            current.copy(lensFacing = newLens, focusPoint = null)
        }
    }

    fun cycleFlashMode() {
        _uiState.update { current ->
            val nextMode = when (current.flashMode) {
                FlashMode.OFF -> FlashMode.ON
                FlashMode.ON -> FlashMode.AUTO
                FlashMode.AUTO -> FlashMode.TORCH
                FlashMode.TORCH -> FlashMode.OFF
            }
            viewModelScope.launch { userPreferencesRepository.setFlashMode(nextMode) }
            current.copy(flashMode = nextMode)
        }
    }

    fun cycleTimer() {
        _uiState.update { current ->
            val nextTimer = when (current.timerOption) {
                TimerOption.OFF -> TimerOption.SEC_3
                TimerOption.SEC_3 -> TimerOption.SEC_10
                TimerOption.SEC_10 -> TimerOption.OFF
            }
            viewModelScope.launch { userPreferencesRepository.setTimer(nextTimer) }
            current.copy(timerOption = nextTimer)
        }
    }

    fun cycleGridOverlay() {
        _uiState.update { current ->
            val nextGrid = when (current.gridOverlayType) {
                GridOverlayType.NONE -> GridOverlayType.RULE_OF_THIRDS
                GridOverlayType.RULE_OF_THIRDS -> GridOverlayType.GOLDEN_RATIO
                GridOverlayType.GOLDEN_RATIO -> GridOverlayType.SQUARE
                GridOverlayType.SQUARE -> GridOverlayType.NONE
            }
            viewModelScope.launch { userPreferencesRepository.setGridOverlayType(nextGrid) }
            current.copy(gridOverlayType = nextGrid)
        }
    }

    fun cycleAspectRatio() {
        _uiState.update { current ->
            val nextRatio = when (current.aspectRatio) {
                AspectRatioOption.RATIO_4_3 -> AspectRatioOption.RATIO_16_9
                AspectRatioOption.RATIO_16_9 -> AspectRatioOption.RATIO_1_1
                AspectRatioOption.RATIO_1_1 -> AspectRatioOption.RATIO_FULL
                AspectRatioOption.RATIO_FULL -> AspectRatioOption.RATIO_4_3
            }
            viewModelScope.launch { userPreferencesRepository.setAspectRatio(nextRatio) }
            current.copy(aspectRatio = nextRatio)
        }
    }

    fun toggleExposureSlider() {
        _uiState.update { it.copy(showExposureSlider = !it.showExposureSlider) }
    }

    fun setExposureIndex(index: Int) {
        _uiState.update { it.copy(exposureIndex = index) }
    }

    fun updateExposureRange(range: Range<Int>?) {
        _uiState.update { it.copy(exposureRange = range) }
    }

    fun setDateStampConfig(config: DateStampConfig) {
        _uiState.update { it.copy(dateStampConfig = config) }
    }

    private var focusInactivityJob: Job? = null

    fun onFocusTap(offset: Offset, surfaceWidth: Int, surfaceHeight: Int, cameraManager: CameraManager) {
        _uiState.update {
            it.copy(
                focusPoint = offset,
                isFocusing = true,
                focusAlpha = 1.0f
            )
        }
        cameraManager.focusAndMetering(offset.x, offset.y, surfaceWidth, surfaceHeight) { success ->
            _uiState.update { it.copy(isFocusing = false) }
        }
        resetFocusInactivityTimer()
    }

    fun onExposureDrag(deltaY: Float, cameraManager: CameraManager) {
        val currentEV = _uiState.value.exposureEV
        val newEV = (currentEV - deltaY * 0.015f).coerceIn(-2.0f, 2.0f)

        val range = _uiState.value.exposureRange
        val newIndex = if (range != null && range.lower < range.upper) {
            val fraction = (newEV - (-2.0f)) / 4.0f
            (range.lower + fraction * (range.upper - range.lower)).toInt().coerceIn(range.lower, range.upper)
        } else {
            (newEV * 3f).toInt()
        }

        _uiState.update {
            it.copy(
                exposureEV = newEV,
                exposureIndex = newIndex,
                focusAlpha = 1.0f
            )
        }
        cameraManager.setExposureCompensation(newIndex)
        resetFocusInactivityTimer()
    }

    fun resetFocusInactivityTimer() {
        focusInactivityJob?.cancel()
        focusInactivityJob = viewModelScope.launch {
            delay(3500L)
            _uiState.update { it.copy(focusAlpha = 0.0f) }
        }
    }

    fun triggerPhotoCapture(
        cameraManager: CameraManager,
        onPhotoSaved: (File) -> Unit = {}
    ) {
        if (_uiState.value.isCapturing || timerJob?.isActive == true) return

        val seconds = _uiState.value.timerOption.seconds
        if (seconds > 0) {
            timerJob = viewModelScope.launch {
                for (i in seconds downTo 1) {
                    _uiState.update { it.copy(timerCountdown = i) }
                    delay(1000L)
                }
                _uiState.update { it.copy(timerCountdown = null) }
                performCapture(cameraManager, onPhotoSaved)
            }
        } else {
            performCapture(cameraManager, onPhotoSaved)
        }
    }

    fun toggleVideoRecording(
        cameraManager: CameraManager,
        onVideoSaved: (File) -> Unit = {}
    ) {
        if (_uiState.value.isRecordingVideo) {
            recordingTimerJob?.cancel()
            cameraManager.stopRecording()
            _uiState.update { it.copy(isRecordingVideo = false) }
        } else {
            val dir = File(context.cacheDir, "lumora_videos")
            if (!dir.exists()) dir.mkdirs()
            val videoFile = File(dir, "LUMORA_${System.currentTimeMillis()}.mp4")

            _uiState.update { it.copy(isRecordingVideo = true, recordingDurationSeconds = 0) }

            recordingTimerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    _uiState.update { it.copy(recordingDurationSeconds = it.recordingDurationSeconds + 1) }
                }
            }

            cameraManager.startRecording(
                outputFile = videoFile,
                onVideoSaved = { savedFile ->
                    recordingTimerJob?.cancel()
                    _uiState.update { current ->
                        current.copy(
                            isRecordingVideo = false,
                            recentVideoPath = savedFile.absolutePath
                        )
                    }
                    onVideoSaved(savedFile)
                },
                onError = { exception ->
                    recordingTimerJob?.cancel()
                    _uiState.update {
                        it.copy(
                            isRecordingVideo = false,
                            errorMessage = exception.message
                        )
                    }
                }
            )
        }
    }

    private fun performCapture(
        cameraManager: CameraManager,
        onPhotoSaved: (File) -> Unit
    ) {
        _uiState.update { it.copy(isCapturing = true, errorMessage = null) }

        cameraManager.takePhoto(
            onPhotoCaptured = { rawBitmap ->
                viewModelScope.launch {
                    try {
                        val state = _uiState.value
                        val filtered = filterEngine.applyFilter(rawBitmap, state.activeFilter, state.filterIntensity)
                        val finalBitmap = dateStampRenderer.applyDateStamp(filtered, state.dateStampConfig)
                        val savedFile = saveBitmapToCache(finalBitmap)

                        _uiState.update { current ->
                            current.copy(
                                isCapturing = false,
                                recentCapturedPhoto = finalBitmap,
                                recentPhotoPath = savedFile.absolutePath
                            )
                        }

                        onPhotoSaved(savedFile)

                    } catch (e: Exception) {
                        e.printStackTrace()
                        _uiState.update { it.copy(isCapturing = false, errorMessage = e.message) }
                    }
                }
            },
            onError = { exception ->
                _uiState.update { it.copy(isCapturing = false, errorMessage = exception.message) }
            }
        )
    }

    private fun saveBitmapToCache(bitmap: Bitmap): File {
        val dir = File(context.cacheDir, "lumora_captures")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, "lumora_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
        }
        return file
    }
}
