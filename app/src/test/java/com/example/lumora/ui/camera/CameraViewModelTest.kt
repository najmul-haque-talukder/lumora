package com.example.lumora.ui.camera

import android.content.Context
import android.content.ContextWrapper
import androidx.camera.core.CameraSelector
import com.example.lumora.core.filter.DateStampRenderer
import com.example.lumora.core.filter.FilterEngine
import com.example.lumora.data.local.preferences.UserPreferences
import com.example.lumora.data.model.AspectRatioOption
import com.example.lumora.data.model.FilterCatalog
import com.example.lumora.data.model.FlashMode
import com.example.lumora.data.model.GridOverlayType
import com.example.lumora.data.model.TimerOption
import com.example.lumora.data.repository.FilterRepository
import com.example.lumora.data.repository.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import com.example.lumora.core.export.ImageExporter
import com.example.lumora.core.filmframe.FilmBorderRenderer
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class CameraViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeContext: Context
    private lateinit var fakeFilterRepository: FakeFilterRepository
    private lateinit var fakeUserPreferencesRepository: FakeUserPreferencesRepository
    private lateinit var filterEngine: FilterEngine
    private lateinit var dateStampRenderer: DateStampRenderer
    private lateinit var imageExporter: ImageExporter
    private lateinit var viewModel: CameraViewModel

    private class TestContext : ContextWrapper(null) {
        override fun getCacheDir(): File {
            val dir = File(System.getProperty("java.io.tmpdir"), "lumora_test_cache")
            if (!dir.exists()) dir.mkdirs()
            return dir
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeContext = TestContext()
        fakeFilterRepository = FakeFilterRepository()
        fakeUserPreferencesRepository = FakeUserPreferencesRepository()
        filterEngine = FilterEngine()
        dateStampRenderer = DateStampRenderer()
        imageExporter = ImageExporter(fakeContext, filterEngine, FilmBorderRenderer(), dateStampRenderer)

        viewModel = CameraViewModel(
            context = fakeContext,
            filterRepository = fakeFilterRepository,
            userPreferencesRepository = fakeUserPreferencesRepository,
            filterEngine = filterEngine,
            dateStampRenderer = dateStampRenderer,
            imageExporter = imageExporter
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_hasDefaultValues() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.value

        assertEquals(FilterCatalog.filters.first(), state.activeFilter)
        assertEquals(1.0f, state.filterIntensity, 0.001f)
        assertEquals(CameraSelector.LENS_FACING_BACK, state.lensFacing)
        assertEquals(FlashMode.OFF, state.flashMode)
        assertEquals(TimerOption.OFF, state.timerOption)
        assertEquals(GridOverlayType.NONE, state.gridOverlayType)
        assertEquals(AspectRatioOption.RATIO_4_3, state.aspectRatio)
    }

    @Test
    fun selectFilter_differentFilter_updatesActiveFilter() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        val targetFilter = FilterCatalog.filters[3] // 80s Synthwave

        viewModel.selectFilter(targetFilter)
        assertEquals(targetFilter, viewModel.uiState.value.activeFilter)
    }

    @Test
    fun selectFilter_sameFilter_togglesIntensitySlider() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        val active = viewModel.uiState.value.activeFilter

        assertFalse(viewModel.uiState.value.isFilterIntensitySliderVisible)
        viewModel.selectFilter(active)
        assertTrue(viewModel.uiState.value.isFilterIntensitySliderVisible)

        viewModel.selectFilter(active)
        assertFalse(viewModel.uiState.value.isFilterIntensitySliderVisible)
    }

    @Test
    fun setFilterIntensity_clampsValueBetweenZeroAndOne() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.setFilterIntensity(0.75f)
        assertEquals(0.75f, viewModel.uiState.value.filterIntensity, 0.001f)

        viewModel.setFilterIntensity(-0.2f)
        assertEquals(0.0f, viewModel.uiState.value.filterIntensity, 0.001f)

        viewModel.setFilterIntensity(1.5f)
        assertEquals(1.0f, viewModel.uiState.value.filterIntensity, 0.001f)
    }

    @Test
    fun toggleLens_switchesBackAndFrontLens() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(CameraSelector.LENS_FACING_BACK, viewModel.uiState.value.lensFacing)
        viewModel.toggleLens()
        assertEquals(CameraSelector.LENS_FACING_FRONT, viewModel.uiState.value.lensFacing)

        viewModel.toggleLens()
        assertEquals(CameraSelector.LENS_FACING_BACK, viewModel.uiState.value.lensFacing)
    }

    @Test
    fun cycleFlashMode_cyclesAllFlashModesSequentially() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(FlashMode.OFF, viewModel.uiState.value.flashMode)
        viewModel.cycleFlashMode()
        assertEquals(FlashMode.ON, viewModel.uiState.value.flashMode)
        viewModel.cycleFlashMode()
        assertEquals(FlashMode.AUTO, viewModel.uiState.value.flashMode)
        viewModel.cycleFlashMode()
        assertEquals(FlashMode.TORCH, viewModel.uiState.value.flashMode)
        viewModel.cycleFlashMode()
        assertEquals(FlashMode.OFF, viewModel.uiState.value.flashMode)
    }

    @Test
    fun cycleTimer_cyclesTimerOptionsSequentially() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(TimerOption.OFF, viewModel.uiState.value.timerOption)
        viewModel.cycleTimer()
        assertEquals(TimerOption.SEC_3, viewModel.uiState.value.timerOption)
        viewModel.cycleTimer()
        assertEquals(TimerOption.SEC_10, viewModel.uiState.value.timerOption)
        viewModel.cycleTimer()
        assertEquals(TimerOption.OFF, viewModel.uiState.value.timerOption)
    }

    @Test
    fun cycleGridOverlay_cyclesGridOverlayTypesSequentially() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(GridOverlayType.NONE, viewModel.uiState.value.gridOverlayType)
        viewModel.cycleGridOverlay()
        assertEquals(GridOverlayType.RULE_OF_THIRDS, viewModel.uiState.value.gridOverlayType)
        viewModel.cycleGridOverlay()
        assertEquals(GridOverlayType.GOLDEN_RATIO, viewModel.uiState.value.gridOverlayType)
        viewModel.cycleGridOverlay()
        assertEquals(GridOverlayType.SQUARE, viewModel.uiState.value.gridOverlayType)
        viewModel.cycleGridOverlay()
        assertEquals(GridOverlayType.NONE, viewModel.uiState.value.gridOverlayType)
    }

    @Test
    fun cycleAspectRatio_cyclesAspectRatioOptionsSequentially() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(AspectRatioOption.RATIO_4_3, viewModel.uiState.value.aspectRatio)
        viewModel.cycleAspectRatio()
        assertEquals(AspectRatioOption.RATIO_16_9, viewModel.uiState.value.aspectRatio)
        viewModel.cycleAspectRatio()
        assertEquals(AspectRatioOption.RATIO_2_39_1, viewModel.uiState.value.aspectRatio)
        viewModel.cycleAspectRatio()
        assertEquals(AspectRatioOption.RATIO_1_1, viewModel.uiState.value.aspectRatio)
        viewModel.cycleAspectRatio()
        assertEquals(AspectRatioOption.RATIO_FULL, viewModel.uiState.value.aspectRatio)
        viewModel.cycleAspectRatio()
        assertEquals(AspectRatioOption.RATIO_4_3, viewModel.uiState.value.aspectRatio)
    }

    @Test
    fun cycleVideoFrameRate_cyclesFrameRatesSequentially() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(com.example.lumora.data.model.VideoFrameRate.FPS_24, viewModel.uiState.value.videoFrameRate)
        viewModel.cycleVideoFrameRate()
        assertEquals(com.example.lumora.data.model.VideoFrameRate.FPS_30, viewModel.uiState.value.videoFrameRate)
        viewModel.cycleVideoFrameRate()
        assertEquals(com.example.lumora.data.model.VideoFrameRate.FPS_60, viewModel.uiState.value.videoFrameRate)
        viewModel.cycleVideoFrameRate()
        assertEquals(com.example.lumora.data.model.VideoFrameRate.FPS_24, viewModel.uiState.value.videoFrameRate)
    }

    @Test
    fun focusInactivityTimer_resetsAndFadesFocusAlphaAfterDelay() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.resetFocusInactivityTimer()
        assertEquals(0.0f, viewModel.uiState.value.focusAlpha, 0.001f)

        testDispatcher.scheduler.advanceTimeBy(3600L)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(0.0f, viewModel.uiState.value.focusAlpha, 0.001f)
    }

    private class FakeFilterRepository : FilterRepository {
        override fun getFilters() = FilterCatalog.filters
        override fun getFilterById(id: Int) = FilterCatalog.getFilterById(id)
        override fun getFiltersByCategory(category: com.example.lumora.data.model.FilterCategory) =
            FilterCatalog.getFiltersByCategory(category)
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
        override suspend fun setExportQuality(quality: com.example.lumora.data.model.ExportQuality) {}
        override suspend fun setThemePreference(theme: com.example.lumora.data.model.ThemePreference) {}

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
