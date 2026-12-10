package com.example.lumora.ui.editor

import android.content.Context
import android.content.ContextWrapper
import androidx.lifecycle.SavedStateHandle
import com.example.lumora.core.export.ImageExporter
import com.example.lumora.core.filmframe.FilmBorderRenderer
import com.example.lumora.core.filter.DateStampRenderer
import com.example.lumora.core.filter.FilterEngine
import com.example.lumora.data.local.db.CustomPresetEntity
import com.example.lumora.data.local.preferences.UserPreferences
import com.example.lumora.data.model.AdjustmentParameters
import com.example.lumora.data.model.AspectRatioOption
import com.example.lumora.data.model.EditDocument
import com.example.lumora.data.model.ExportQuality
import com.example.lumora.data.model.FilmBorderCatalog
import com.example.lumora.data.model.FilterCategory
import com.example.lumora.data.model.FilterCatalog
import com.example.lumora.data.model.FlashMode
import com.example.lumora.data.model.GridOverlayType
import com.example.lumora.data.model.ThemePreference
import com.example.lumora.data.model.TimerOption
import com.example.lumora.data.repository.BorderRepository
import com.example.lumora.data.repository.CustomPresetRepository
import com.example.lumora.data.repository.EditProjectRepository
import com.example.lumora.data.repository.FilterRepository
import com.example.lumora.data.repository.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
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
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class EditorViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var fakeContext: Context
    private lateinit var fakeFilterRepo: FakeFilterRepository
    private lateinit var fakeBorderRepo: FakeBorderRepository
    private lateinit var fakeCustomPresetRepo: FakeCustomPresetRepository
    private lateinit var fakeEditProjectRepo: FakeEditProjectRepository
    private lateinit var fakeUserPreferencesRepo: FakeUserPreferencesRepository
    private lateinit var filterEngine: FilterEngine
    private lateinit var filmBorderRenderer: FilmBorderRenderer
    private lateinit var dateStampRenderer: DateStampRenderer
    private lateinit var imageExporter: ImageExporter

    private lateinit var viewModel: EditorViewModel

    private class TestContext : ContextWrapper(null) {
        override fun getCacheDir(): File {
            val dir = File(System.getProperty("java.io.tmpdir"), "lumora_editor_test_cache")
            if (!dir.exists()) dir.mkdirs()
            return dir
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        fakeContext = TestContext()
        fakeFilterRepo = FakeFilterRepository()
        fakeBorderRepo = FakeBorderRepository()
        fakeCustomPresetRepo = FakeCustomPresetRepository()
        fakeEditProjectRepo = FakeEditProjectRepository()
        fakeUserPreferencesRepo = FakeUserPreferencesRepository()
        filterEngine = FilterEngine()
        filmBorderRenderer = FilmBorderRenderer()
        dateStampRenderer = DateStampRenderer()
        imageExporter = ImageExporter(fakeContext, filterEngine, filmBorderRenderer, dateStampRenderer)

        viewModel = EditorViewModel(
            context = fakeContext,
            filterRepository = fakeFilterRepo,
            borderRepository = fakeBorderRepo,
            customPresetRepository = fakeCustomPresetRepo,
            editProjectRepository = fakeEditProjectRepo,
            userPreferencesRepository = fakeUserPreferencesRepo,
            filterEngine = filterEngine,
            filmBorderRenderer = filmBorderRenderer,
            dateStampRenderer = dateStampRenderer,
            imageExporter = imageExporter,
            savedStateHandle = SavedStateHandle()
        ).apply {
            defaultDispatcher = testDispatcher
            ioDispatcher = testDispatcher
        }

        // Initialize with a dummy image path to seed historyIndex = 0
        viewModel.initImage("test_image.jpg")
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialUndoRedoState_isBothFalse() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse("canUndo should initially be false", viewModel.uiState.value.canUndo)
        assertFalse("canRedo should initially be false", viewModel.uiState.value.canRedo)
    }

    @Test
    fun selectFilter_updatesStateAndEnablesUndo() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.selectFilter(5)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(5, viewModel.uiState.value.document.filterId)
        assertTrue("canUndo should be true after edit", viewModel.uiState.value.canUndo)
        assertFalse("canRedo should be false after new edit", viewModel.uiState.value.canRedo)
    }

    @Test
    fun undoAndRedoStackHistory_worksCorrectly() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.selectFilter(3)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(3, viewModel.uiState.value.document.filterId)

        viewModel.selectFilter(10)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(10, viewModel.uiState.value.document.filterId)

        viewModel.undo()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(3, viewModel.uiState.value.document.filterId)
        assertTrue("canRedo should be true after undo", viewModel.uiState.value.canRedo)

        viewModel.redo()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(10, viewModel.uiState.value.document.filterId)
        assertFalse("canRedo should be false after full redo", viewModel.uiState.value.canRedo)
    }

    @Test
    fun reset_resetsDocumentToDefault() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.selectFilter(7)
        viewModel.updateAdjustments(AdjustmentParameters(exposure = 0.5f, contrast = 0.3f))
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.reset()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.document.filterId)
        assertEquals(0f, viewModel.uiState.value.document.adjustments.exposure, 0.001f)
        assertTrue(viewModel.uiState.value.canUndo)
    }

    @Test
    fun saveCustomPreset_callsRepositoryAndSavesPreset() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        val presetName = "Golden Sunset"
        viewModel.updateAdjustments(AdjustmentParameters(exposure = 0.4f, temperature = 0.3f))
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.saveCustomPreset(presetName, "Warm", "Golden hour simulation")
        testDispatcher.scheduler.advanceUntilIdle()

        val savedPresets = fakeCustomPresetRepo.presetsFlow.value
        assertEquals(1, savedPresets.size)
        assertEquals(presetName, savedPresets[0].name)
        assertEquals("Warm", savedPresets[0].category)
    }

    private class FakeFilterRepository : FilterRepository {
        override fun getFilters() = FilterCatalog.filters
        override fun getFilterById(id: Int) = FilterCatalog.getFilterById(id)
        override fun getFiltersByCategory(category: FilterCategory) = FilterCatalog.getFiltersByCategory(category)
    }

    private class FakeBorderRepository : BorderRepository {
        override fun getBorders() = FilmBorderCatalog.borders
        override fun getBorderById(id: Int) = FilmBorderCatalog.getBorderById(id)
    }

    private class FakeCustomPresetRepository : CustomPresetRepository {
        val presetsFlow = MutableStateFlow<List<CustomPresetEntity>>(emptyList())

        override fun getAllPresets(): Flow<List<CustomPresetEntity>> = presetsFlow

        override suspend fun getPresetById(id: String): CustomPresetEntity? {
            return presetsFlow.value.find { it.id == id }
        }

        override suspend fun savePreset(
            name: String,
            category: String,
            description: String,
            adjustments: AdjustmentParameters
        ): CustomPresetEntity {
            val preset = CustomPresetEntity(
                id = UUID.randomUUID().toString(),
                name = name,
                category = category,
                description = description,
                adjustmentsJson = ""
            )
            presetsFlow.value = presetsFlow.value + preset
            return preset
        }

        override suspend fun deletePreset(id: String) {
            presetsFlow.value = presetsFlow.value.filter { it.id != id }
        }
    }

    private class FakeEditProjectRepository : EditProjectRepository {
        private val projects = mutableMapOf<String, EditDocument>()

        override fun getAllProjects(): Flow<List<EditDocument>> = MutableStateFlow(projects.values.toList())
        override fun getProjectById(id: String): Flow<EditDocument?> = MutableStateFlow(projects[id])
        override suspend fun getProjectByIdSync(id: String): EditDocument? = projects[id]

        override suspend fun saveProject(document: EditDocument, editedImagePath: String?, thumbnailPath: String?) {
            projects[document.id] = document
        }

        override suspend fun updateProject(document: EditDocument, editedImagePath: String?, thumbnailPath: String?) {
            projects[document.id] = document
        }

        override suspend fun deleteProject(id: String) {
            projects.remove(id)
        }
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
