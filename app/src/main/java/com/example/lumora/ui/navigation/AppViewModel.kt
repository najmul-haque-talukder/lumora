package com.example.lumora.ui.navigation

import androidx.lifecycle.ViewModel
import com.example.lumora.data.model.EditDocument
import com.example.lumora.data.model.FilterPreset
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class AppNavigationState(
    val currentScreen: Screen = Screen.Camera,
    val activeImageUri: String? = null,
    val activeEditDocument: EditDocument? = null,
    val activeFilterForCamera: FilterPreset? = null,
    val activeFilterForEditor: FilterPreset? = null
)

@HiltViewModel
class AppViewModel @Inject constructor() : ViewModel() {

    private val _navState = MutableStateFlow(AppNavigationState())
    val navState: StateFlow<AppNavigationState> = _navState.asStateFlow()

    fun navigateTo(screen: Screen) {
        _navState.update { it.copy(currentScreen = screen) }
    }

    fun openInEditor(imageUri: String, editDocument: EditDocument? = null) {
        _navState.update {
            it.copy(
                currentScreen = Screen.Editor,
                activeImageUri = imageUri,
                activeEditDocument = editDocument
            )
        }
    }

    fun useFilterInCamera(filter: FilterPreset) {
        _navState.update {
            it.copy(
                currentScreen = Screen.Camera,
                activeFilterForCamera = filter
            )
        }
    }

    fun applyFilterInEditor(filter: FilterPreset, imageUri: String? = null) {
        _navState.update {
            it.copy(
                currentScreen = Screen.Editor,
                activeImageUri = imageUri ?: it.activeImageUri,
                activeFilterForEditor = filter
            )
        }
    }

    fun clearActiveFilterForCamera() {
        _navState.update { it.copy(activeFilterForCamera = null) }
    }

    fun clearActiveFilterForEditor() {
        _navState.update { it.copy(activeFilterForEditor = null) }
    }
}
