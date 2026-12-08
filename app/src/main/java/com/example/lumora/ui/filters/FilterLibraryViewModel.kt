package com.example.lumora.ui.filters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lumora.data.local.db.CustomPresetEntity
import com.example.lumora.data.model.FilterCatalog
import com.example.lumora.data.model.FilterCategory
import com.example.lumora.data.model.FilterPreset
import com.example.lumora.data.repository.CustomPresetRepository
import com.example.lumora.data.repository.FilterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class FilterLibraryTab(val label: String) {
    RETRO_NOSTALGIA("Retro & Nostalgia"),
    WARM_GOLDEN("Warm & Golden"),
    GLOW_DREAMY("Glow & Dreamy"),
    CINEMATIC("Cinematic"),
    ANALOG_FILM("Analog Film"),
    MODERN_EDITORIAL("Modern Editorial"),
    CREATIVE_EXPERIMENTAL("Creative & Experimental"),
    CUSTOM_PRESETS("Inspired Customs"),
    USER_PRESETS("User Presets"),
    FAVORITES("Favorites")
}

data class FilterDetailState(
    val filter: FilterPreset,
    val intensity: Float = 1.0f,
    val showOriginal: Boolean = false
)

data class FilterLibraryUiState(
    val activeTab: FilterLibraryTab = FilterLibraryTab.RETRO_NOSTALGIA,
    val searchQuery: String = "",
    val favoriteFilterIds: Set<Int> = emptySet(),
    val selectedFilterDetail: FilterDetailState? = null,
    val customPresets: List<CustomPresetEntity> = emptyList()
)

@HiltViewModel
class FilterLibraryViewModel @Inject constructor(
    private val filterRepository: FilterRepository,
    private val customPresetRepository: CustomPresetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FilterLibraryUiState())
    val uiState: StateFlow<FilterLibraryUiState> = _uiState.asStateFlow()

    private val _allFilters = MutableStateFlow<List<FilterPreset>>(FilterCatalog.filters)

    val displayedFilters: StateFlow<List<FilterPreset>> = combine(
        _allFilters,
        _uiState
    ) { filters, state ->
        var list = when (state.activeTab) {
            FilterLibraryTab.RETRO_NOSTALGIA -> filters.filter { it.category == FilterCategory.RETRO_NOSTALGIA }
            FilterLibraryTab.WARM_GOLDEN -> filters.filter { it.category == FilterCategory.WARM_GOLDEN }
            FilterLibraryTab.GLOW_DREAMY -> filters.filter { it.category == FilterCategory.GLOW_DREAMY }
            FilterLibraryTab.CINEMATIC -> filters.filter { it.category == FilterCategory.CINEMATIC }
            FilterLibraryTab.ANALOG_FILM -> filters.filter { it.category == FilterCategory.ANALOG_FILM }
            FilterLibraryTab.MODERN_EDITORIAL -> filters.filter { it.category == FilterCategory.MODERN_EDITORIAL }
            FilterLibraryTab.CREATIVE_EXPERIMENTAL -> filters.filter { it.category == FilterCategory.CREATIVE_EXPERIMENTAL }
            FilterLibraryTab.CUSTOM_PRESETS -> filters.takeLast(5)
            FilterLibraryTab.USER_PRESETS -> filters
            FilterLibraryTab.FAVORITES -> filters.filter { state.favoriteFilterIds.contains(it.id) }
        }

        if (state.searchQuery.isNotBlank()) {
            val query = state.searchQuery.trim().lowercase()
            list = list.filter {
                it.name.lowercase().contains(query) ||
                        it.description.lowercase().contains(query)
            }
        }

        list
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = FilterCatalog.filters
    )

    init {
        loadFilters()
        observeCustomPresets()
    }

    private fun loadFilters() {
        val loaded = filterRepository.getFilters()
        if (loaded.isNotEmpty()) {
            _allFilters.value = loaded
        }
    }

    private fun observeCustomPresets() {
        viewModelScope.launch {
            customPresetRepository.getAllPresets().collect { presets ->
                _uiState.update { it.copy(customPresets = presets) }
            }
        }
    }

    fun setActiveTab(tab: FilterLibraryTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleFavorite(filterId: Int) {
        _uiState.update { current ->
            val updated = current.favoriteFilterIds.toMutableSet()
            if (updated.contains(filterId)) {
                updated.remove(filterId)
            } else {
                updated.add(filterId)
            }
            current.copy(favoriteFilterIds = updated)
        }
    }

    fun showFilterDetail(filter: FilterPreset) {
        _uiState.update {
            it.copy(
                selectedFilterDetail = FilterDetailState(
                    filter = filter,
                    intensity = 1.0f,
                    showOriginal = false
                )
            )
        }
    }

    fun updateDetailIntensity(intensity: Float) {
        _uiState.update { current ->
            current.selectedFilterDetail?.let { detail ->
                current.copy(selectedFilterDetail = detail.copy(intensity = intensity.coerceIn(0f, 1f)))
            } ?: current
        }
    }

    fun toggleDetailBeforeAfter(showOriginal: Boolean) {
        _uiState.update { current ->
            current.selectedFilterDetail?.let { detail ->
                current.copy(selectedFilterDetail = detail.copy(showOriginal = showOriginal))
            } ?: current
        }
    }

    fun dismissDetailModal() {
        _uiState.update { it.copy(selectedFilterDetail = null) }
    }
}
