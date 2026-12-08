package com.example.lumora.ui.profile

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lumora.data.local.preferences.UserPreferences
import com.example.lumora.data.model.AspectRatioOption
import com.example.lumora.data.model.ExportQuality
import com.example.lumora.data.model.FlashMode
import com.example.lumora.data.model.GridOverlayType
import com.example.lumora.data.model.ThemePreference
import com.example.lumora.data.repository.EditProjectRepository
import com.example.lumora.data.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

data class ProfileUiState(
    val userPreferences: UserPreferences = UserPreferences(),
    val defaultCameraLens: Int = CameraSelector.LENS_FACING_BACK,
    val totalPhotosCaptured: Int = 0,
    val totalSavedProjects: Int = 0,
    val cacheSizeBytes: Long = 0L,
    val isClearingCache: Boolean = false,
    val showAboutDialog: Boolean = false,
    val toastMessage: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val editProjectRepository: EditProjectRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        observeUserPreferences()
        loadAppStats()
    }

    private fun observeUserPreferences() {
        viewModelScope.launch {
            userPreferencesRepository.userPreferences.collect { prefs ->
                _uiState.update { it.copy(userPreferences = prefs) }
            }
        }
    }

    fun loadAppStats() {
        viewModelScope.launch {
            val cacheDir = File(context.cacheDir, "lumora_captures")
            val photoCount = if (cacheDir.exists()) cacheDir.listFiles()?.size ?: 0 else 0

            var projectCount = 0
            editProjectRepository.getAllProjects().collect { projects ->
                projectCount = projects.size
                val cacheBytes = calculateCacheSize()
                _uiState.update {
                    it.copy(
                        totalPhotosCaptured = photoCount,
                        totalSavedProjects = projectCount,
                        cacheSizeBytes = cacheBytes
                    )
                }
            }
        }
    }

    fun setDefaultCameraLens(lens: Int) {
        _uiState.update { it.copy(defaultCameraLens = lens) }
    }

    fun setAspectRatio(ratio: AspectRatioOption) {
        viewModelScope.launch { userPreferencesRepository.setAspectRatio(ratio) }
    }

    fun setGridOverlayType(grid: GridOverlayType) {
        viewModelScope.launch { userPreferencesRepository.setGridOverlayType(grid) }
    }

    fun setFlashMode(flashMode: FlashMode) {
        viewModelScope.launch { userPreferencesRepository.setFlashMode(flashMode) }
    }

    fun setDefaultFilterIntensity(intensity: Float) {
        viewModelScope.launch { userPreferencesRepository.setDefaultFilterIntensity(intensity) }
    }

    fun setExportQuality(quality: ExportQuality) {
        viewModelScope.launch { userPreferencesRepository.setExportQuality(quality) }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch { userPreferencesRepository.setThemePreference(theme) }
    }

    fun clearCache() {
        viewModelScope.launch {
            _uiState.update { it.copy(isClearingCache = true) }
            withContext(Dispatchers.IO) {
                runCatching {
                    context.cacheDir.deleteRecursively()
                }
            }
            val newCacheBytes = calculateCacheSize()
            _uiState.update {
                it.copy(
                    isClearingCache = false,
                    cacheSizeBytes = newCacheBytes,
                    toastMessage = "Cache cleared successfully"
                )
            }
        }
    }

    fun toggleAboutDialog(show: Boolean) {
        _uiState.update { it.copy(showAboutDialog = show) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun calculateCacheSize(): Long {
        return try {
            getDirSize(context.cacheDir)
        } catch (e: Exception) {
            0L
        }
    }

    private fun getDirSize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var size = 0L
        dir.listFiles()?.forEach { file ->
            size += if (file.isDirectory) getDirSize(file) else file.length()
        }
        return size
    }
}
