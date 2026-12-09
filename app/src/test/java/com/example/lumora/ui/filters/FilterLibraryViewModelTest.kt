package com.example.lumora.ui.filters

import com.example.lumora.data.local.preferences.UserPreferences
import com.example.lumora.data.model.AspectRatioOption
import com.example.lumora.data.model.ExportQuality
import com.example.lumora.data.model.FilterCatalog
import com.example.lumora.data.model.FilterCategory
import com.example.lumora.data.model.FlashMode
import com.example.lumora.data.model.GridOverlayType
import com.example.lumora.data.model.ThemePreference
import com.example.lumora.data.model.TimerOption
import com.example.lumora.data.repository.CustomPresetRepository
import com.example.lumora.data.repository.FilterRepository
import com.example.lumora.data.repository.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

@OptIn(ExperimentalCoroutinesApi::class)
class FilterLibraryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var filterRepository: FilterRepository
    private lateinit var customPresetRepository: CustomPresetRepository
    private lateinit var userPreferencesRepository: UserPreferencesRepository
    private lateinit var viewModel: FilterLibraryViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        filterRepository = mock(FilterRepository::class.java)
        customPresetRepository = mock(CustomPresetRepository::class.java)
        userPreferencesRepository = FakeUserPreferencesRepository()

        `when`(filterRepository.getFilters()).thenReturn(FilterCatalog.filters)
        `when`(customPresetRepository.getAllPresets()).thenReturn(flowOf(emptyList()))

        viewModel = FilterLibraryViewModel(filterRepository, customPresetRepository, userPreferencesRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialTab_filtersCinematic() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        val activeTab = viewModel.uiState.value.activeTab
        assertEquals(FilterLibraryTab.CINEMATIC, activeTab)

        val displayed = viewModel.displayedFilters.value
        assertTrue(displayed.isNotEmpty())
        assertTrue(displayed.all { it.category == FilterCategory.CINEMATIC })
    }

    @Test
    fun categoryTabSwitching_updatesDisplayedFilters() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.setActiveTab(FilterLibraryTab.WARM_GOLDEN)
        testDispatcher.scheduler.advanceUntilIdle()

        val displayed = viewModel.displayedFilters.value
        assertTrue(displayed.all { it.category == FilterCategory.WARM_GOLDEN })
    }

    @Test
    fun searchFiltering_filtersByName() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.setSearchQuery("Kodachrome")
        testDispatcher.scheduler.advanceUntilIdle()

        val displayed = viewModel.displayedFilters.value
        assertEquals(1, displayed.size)
        assertEquals("Kodachrome 64", displayed.first().name)
    }

    @Test
    fun favoriteToggle_andDetailModal() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        val firstFilter = FilterCatalog.filters.first()
        val isInitiallyFav = viewModel.uiState.value.favoriteFilterIds.contains(firstFilter.id)

        viewModel.toggleFavorite(firstFilter.id)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(!isInitiallyFav, viewModel.uiState.value.favoriteFilterIds.contains(firstFilter.id))

        viewModel.showFilterDetail(firstFilter)
        val detailState = viewModel.uiState.value.selectedFilterDetail
        assertNotNull(detailState)
        assertEquals(firstFilter, detailState?.filter)
        assertEquals(1.0f, detailState?.intensity)

        viewModel.updateDetailIntensity(0.75f)
        assertEquals(0.75f, viewModel.uiState.value.selectedFilterDetail?.intensity)

        viewModel.toggleDetailBeforeAfter(true)
        assertTrue(viewModel.uiState.value.selectedFilterDetail?.showOriginal == true)

        viewModel.dismissDetailModal()
        assertNull(viewModel.uiState.value.selectedFilterDetail)
    }

    private class FakeUserPreferencesRepository : UserPreferencesRepository {
        private val prefsFlow = MutableStateFlow(UserPreferences())
        override val userPreferences: Flow<UserPreferences> = prefsFlow

        override suspend fun setFlashMode(flashMode: FlashMode) {
            prefsFlow.value = prefsFlow.value.copy(flashMode = flashMode)
        }

        override suspend fun setAspectRatio(aspectRatio: AspectRatioOption) {
            prefsFlow.value = prefsFlow.value.copy(aspectRatio = aspectRatio)
        }

        override suspend fun setTimer(timer: TimerOption) {
            prefsFlow.value = prefsFlow.value.copy(timer = timer)
        }

        override suspend fun setGridOverlayType(gridOverlayType: GridOverlayType) {
            prefsFlow.value = prefsFlow.value.copy(gridOverlayType = gridOverlayType)
        }

        override suspend fun setDefaultFilterIntensity(intensity: Float) {
            prefsFlow.value = prefsFlow.value.copy(defaultFilterIntensity = intensity)
        }

        override suspend fun setSaveOriginal(save: Boolean) {}
        override suspend fun setSaveEdited(save: Boolean) {}
        override suspend fun setExportQuality(quality: ExportQuality) {}
        override suspend fun setThemePreference(theme: ThemePreference) {}

        override suspend fun toggleFavoriteFilter(filterId: Int) {
            val updated = prefsFlow.value.favoriteFilterIds.toMutableSet()
            if (updated.contains(filterId)) {
                updated.remove(filterId)
            } else {
                updated.add(filterId)
            }
            prefsFlow.value = prefsFlow.value.copy(favoriteFilterIds = updated)
        }
    }
}
