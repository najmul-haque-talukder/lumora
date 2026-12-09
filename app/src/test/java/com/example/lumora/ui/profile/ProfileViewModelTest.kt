package com.example.lumora.ui.profile

import android.content.Context
import android.content.ContextWrapper
import androidx.camera.core.CameraSelector
import com.example.lumora.data.local.preferences.UserPreferences
import com.example.lumora.data.model.AspectRatioOption
import com.example.lumora.data.model.EditDocument
import com.example.lumora.data.model.ExportQuality
import com.example.lumora.data.model.FlashMode
import com.example.lumora.data.model.GridOverlayType
import com.example.lumora.data.model.ThemePreference
import com.example.lumora.data.model.TimerOption
import com.example.lumora.data.repository.EditProjectRepository
import com.example.lumora.data.repository.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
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
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeContext: Context
    private lateinit var fakeUserPreferencesRepository: FakeUserPreferencesRepository
    private lateinit var fakeEditProjectRepository: FakeEditProjectRepository
    private lateinit var viewModel: ProfileViewModel

    private class TestContext : ContextWrapper(null) {
        override fun getCacheDir(): File {
            val dir = File(System.getProperty("java.io.tmpdir"), "lumora_profile_test_cache")
            if (!dir.exists()) dir.mkdirs()
            return dir
        }
    }

    private class FakeUserPreferencesRepository : UserPreferencesRepository {
        private val _prefs = MutableStateFlow(UserPreferences())
        override val userPreferences: Flow<UserPreferences> = _prefs.asStateFlow()

        override suspend fun setFlashMode(flashMode: FlashMode) { _prefs.value = _prefs.value.copy(flashMode = flashMode) }
        override suspend fun setAspectRatio(aspectRatio: AspectRatioOption) { _prefs.value = _prefs.value.copy(aspectRatio = aspectRatio) }
        override suspend fun setTimer(timer: TimerOption) { _prefs.value = _prefs.value.copy(timer = timer) }
        override suspend fun setGridOverlayType(gridOverlayType: GridOverlayType) { _prefs.value = _prefs.value.copy(gridOverlayType = gridOverlayType) }
        override suspend fun setDefaultFilterIntensity(intensity: Float) { _prefs.value = _prefs.value.copy(defaultFilterIntensity = intensity) }
        override suspend fun setSaveOriginal(save: Boolean) { _prefs.value = _prefs.value.copy(saveOriginal = save) }
        override suspend fun setSaveEdited(save: Boolean) { _prefs.value = _prefs.value.copy(saveEdited = save) }
        override suspend fun setExportQuality(quality: ExportQuality) { _prefs.value = _prefs.value.copy(exportQuality = quality) }
        override suspend fun setThemePreference(theme: ThemePreference) { _prefs.value = _prefs.value.copy(themePreference = theme) }
        override suspend fun toggleFavoriteFilter(filterId: Int) {
            val updated = _prefs.value.favoriteFilterIds.toMutableSet()
            if (updated.contains(filterId)) updated.remove(filterId) else updated.add(filterId)
            _prefs.value = _prefs.value.copy(favoriteFilterIds = updated)
        }
    }

    private class FakeEditProjectRepository : EditProjectRepository {
        override fun getAllProjects(): Flow<List<EditDocument>> = flowOf(emptyList())
        override fun getProjectById(id: String): Flow<EditDocument?> = flowOf(null)
        override suspend fun getProjectByIdSync(id: String): EditDocument? = null
        override suspend fun saveProject(document: EditDocument, editedImagePath: String?, thumbnailPath: String?) {}
        override suspend fun updateProject(document: EditDocument, editedImagePath: String?, thumbnailPath: String?) {}
        override suspend fun deleteProject(id: String) {}
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeContext = TestContext()
        fakeUserPreferencesRepository = FakeUserPreferencesRepository()
        fakeEditProjectRepository = FakeEditProjectRepository()

        viewModel = ProfileViewModel(fakeContext, fakeUserPreferencesRepository, fakeEditProjectRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun setDefaultCameraLens_updatesState() {
        viewModel.setDefaultCameraLens(CameraSelector.LENS_FACING_FRONT)
        assertEquals(CameraSelector.LENS_FACING_FRONT, viewModel.uiState.value.defaultCameraLens)
    }

    @Test
    fun preferencesUpdates_delegateToRepository() = runTest {
        viewModel.setAspectRatio(AspectRatioOption.RATIO_16_9)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(AspectRatioOption.RATIO_16_9, viewModel.uiState.value.userPreferences.aspectRatio)

        viewModel.setGridOverlayType(GridOverlayType.RULE_OF_THIRDS)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(GridOverlayType.RULE_OF_THIRDS, viewModel.uiState.value.userPreferences.gridOverlayType)

        viewModel.setFlashMode(FlashMode.ON)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(FlashMode.ON, viewModel.uiState.value.userPreferences.flashMode)

        viewModel.setExportQuality(ExportQuality.MAXIMUM)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(ExportQuality.MAXIMUM, viewModel.uiState.value.userPreferences.exportQuality)

        viewModel.setThemePreference(ThemePreference.DARK)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(ThemePreference.DARK, viewModel.uiState.value.userPreferences.themePreference)
    }

    @Test
    fun aboutDialog_togglesState() {
        viewModel.toggleAboutDialog(true)
        assertTrue(viewModel.uiState.value.showAboutDialog)

        viewModel.toggleAboutDialog(false)
        assertFalse(viewModel.uiState.value.showAboutDialog)
    }
}
