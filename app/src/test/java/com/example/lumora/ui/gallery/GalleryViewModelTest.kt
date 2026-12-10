package com.example.lumora.ui.gallery

import android.content.Context
import android.content.ContextWrapper
import com.example.lumora.data.model.EditDocument
import com.example.lumora.data.repository.EditProjectRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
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
class GalleryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeContext: Context
    private lateinit var fakeEditProjectRepository: FakeEditProjectRepository
    private lateinit var viewModel: GalleryViewModel

    private class TestContext : ContextWrapper(null) {
        override fun getCacheDir(): File {
            val dir = File(System.getProperty("java.io.tmpdir"), "lumora_gallery_test_cache")
            if (!dir.exists()) dir.mkdirs()
            return dir
        }
    }

    private class FakeEditProjectRepository : EditProjectRepository {
        val projects = listOf(
            EditDocument(id = "proj_1", originalImagePath = "/test/img1.jpg", filterId = 1, timestamp = 1000L),
            EditDocument(id = "proj_2", originalImagePath = "/test/img2.jpg", filterId = 2, timestamp = 2000L)
        )

        override fun getAllProjects(): Flow<List<EditDocument>> = flowOf(projects)
        override fun getProjectById(id: String): Flow<EditDocument?> = flowOf(projects.find { it.id == id })
        override suspend fun getProjectByIdSync(id: String): EditDocument? = projects.find { it.id == id }
        override suspend fun saveProject(document: EditDocument, editedImagePath: String?, thumbnailPath: String?) {}
        override suspend fun updateProject(document: EditDocument, editedImagePath: String?, thumbnailPath: String?) {}
        override suspend fun deleteProject(id: String) {}
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeContext = TestContext()
        fakeEditProjectRepository = FakeEditProjectRepository()
        viewModel = GalleryViewModel(fakeContext, fakeEditProjectRepository, ioDispatcher = testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadPhotos_populatesFromRepository() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        val photos = viewModel.filteredPhotos.value
        assertEquals(2, photos.size)
        assertTrue(photos.any { it.uri == "/test/img1.jpg" })
        assertTrue(photos.any { it.uri == "/test/img2.jpg" })
    }

    @Test
    fun categoryFiltering_works() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.setCategoryTab(GalleryCategoryTab.EDITED)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(2, viewModel.filteredPhotos.value.size)

        viewModel.setCategoryTab(GalleryCategoryTab.FAVORITES)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(0, viewModel.filteredPhotos.value.size)
    }

    @Test
    fun selection_and_toggleFavorite() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.toggleSelection("/test/img1.jpg")
        assertTrue(viewModel.uiState.value.selectedPhotoUris.contains("/test/img1.jpg"))
        assertTrue(viewModel.uiState.value.isMultiSelecting)

        viewModel.selectAll()
        assertEquals(2, viewModel.uiState.value.selectedPhotoUris.size)

        viewModel.clearSelection()
        assertTrue(viewModel.uiState.value.selectedPhotoUris.isEmpty())
        assertFalse(viewModel.uiState.value.isMultiSelecting)

        viewModel.toggleFavorite("/test/img1.jpg")
        assertTrue(viewModel.uiState.value.favoritesSet.contains("/test/img1.jpg"))
    }

    @Test
    fun addPhotosFromPicker_addsNewItems() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.addPhotosFromPicker(listOf("content://media/picker_1"))
        testDispatcher.scheduler.advanceUntilIdle()

        val photos = viewModel.filteredPhotos.value
        assertTrue(photos.any { it.uri == "content://media/picker_1" })
    }
}
