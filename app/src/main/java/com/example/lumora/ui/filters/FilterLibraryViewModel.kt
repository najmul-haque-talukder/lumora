package com.example.lumora.ui.filters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lumora.data.local.db.CustomPresetEntity
import com.example.lumora.data.model.FilterCatalog
import com.example.lumora.data.model.FilterCategory
import com.example.lumora.data.model.FilterPreset
import com.example.lumora.data.repository.CustomPresetRepository
import com.example.lumora.data.repository.FilterRepository
import com.example.lumora.data.repository.UserPreferencesRepository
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
    CINEMATIC("Cinematic"),
    GLOW_DREAMY("Glow & Dreamy"),
    RETRO_NOSTALGIA("Retro & Nostalgia"),
    WARM_GOLDEN("Warm & Golden"),
    ANALOG_FILM("Analog Film"),
    MODERN_EDITORIAL("Modern Editorial"),
    CREATIVE_EXPERIMENTAL("Creative & Experimental"),
    CUSTOM_PRESETS("Inspired Customs"),
    USER_PRESETS("User Presets"),
    FAVORITES("Favorites ❤️")
}

data class FilterDetailState(
    val filter: FilterPreset,
    val intensity: Float = 1.0f,
    val showOriginal: Boolean = false
)

data class FilterLibraryUiState(
    val activeTab: FilterLibraryTab = FilterLibraryTab.CINEMATIC,
    val searchQuery: String = "",
    val favoriteFilterIds: Set<Int> = setOf(23, 17, 1),
    val selectedFilterDetail: FilterDetailState? = null,
    val customPresets: List<CustomPresetEntity> = emptyList()
)

@HiltViewModel
class FilterLibraryViewModel @Inject constructor(
    private val filterRepository: FilterRepository,
    private val customPresetRepository: CustomPresetRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FilterLibraryUiState())
    val uiState: StateFlow<FilterLibraryUiState> = _uiState.asStateFlow()

    private val _allFilters = MutableStateFlow<List<FilterPreset>>(FilterCatalog.filters)

    val displayedFilters: StateFlow<List<FilterPreset>> = combine(
        _allFilters,
        _uiState
    ) { filters, state ->
        val baseList = if (state.searchQuery.isNotBlank()) {
            filters
        } else {
            when (state.activeTab) {
                FilterLibraryTab.CINEMATIC -> filters.filter { it.category == FilterCategory.CINEMATIC }
                FilterLibraryTab.GLOW_DREAMY -> filters.filter { it.category == FilterCategory.GLOW_DREAMY }
                FilterLibraryTab.RETRO_NOSTALGIA -> filters.filter { it.category == FilterCategory.RETRO_NOSTALGIA }
                FilterLibraryTab.WARM_GOLDEN -> filters.filter { it.category == FilterCategory.WARM_GOLDEN }
                FilterLibraryTab.ANALOG_FILM -> filters.filter { it.category == FilterCategory.ANALOG_FILM }
                FilterLibraryTab.MODERN_EDITORIAL -> filters.filter { it.category == FilterCategory.MODERN_EDITORIAL }
                FilterLibraryTab.CREATIVE_EXPERIMENTAL -> filters.filter { it.category == FilterCategory.CREATIVE_EXPERIMENTAL }
                FilterLibraryTab.CUSTOM_PRESETS -> filters.takeLast(5)
                FilterLibraryTab.USER_PRESETS -> filters
                FilterLibraryTab.FAVORITES -> filters.filter { state.favoriteFilterIds.contains(it.id) }
            }
        }

        if (state.searchQuery.isNotBlank()) {
            val query = state.searchQuery.trim().lowercase()
            baseList.filter {
                it.name.lowercase().contains(query) ||
                        it.description.lowercase().contains(query)
            }
        } else {
            baseList
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = FilterCatalog.filters
    )

    init {
        loadFilters()
        observeCustomPresets()
        observeUserPreferences()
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

    private fun observeUserPreferences() {
        viewModelScope.launch {
            userPreferencesRepository.userPreferences.collect { prefs ->
                _uiState.update { it.copy(favoriteFilterIds = prefs.favoriteFilterIds) }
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
        viewModelScope.launch {
            userPreferencesRepository.toggleFavoriteFilter(filterId)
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
