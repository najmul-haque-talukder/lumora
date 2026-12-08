package com.example.lumora.ui.filmroll

import android.content.Context
import android.content.ContextWrapper
import com.example.lumora.data.model.FilterCatalog
import com.example.lumora.data.model.FilterCategory
import com.example.lumora.data.model.FilterPreset
import com.example.lumora.data.repository.FilterRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class FilmRollViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeContext: Context
    private lateinit var fakeFilterRepository: FakeFilterRepository
    private lateinit var viewModel: FilmRollViewModel

    private class TestContext : ContextWrapper(null) {
        override fun getCacheDir(): File {
            val dir = File(System.getProperty("java.io.tmpdir"), "lumora_filmroll_test_cache")
            if (!dir.exists()) dir.mkdirs()
            return dir
        }
    }

    private class FakeFilterRepository : FilterRepository {
        override fun getFilters(): List<FilterPreset> = FilterCatalog.filters
        override fun getFilterById(id: Int): FilterPreset? = FilterCatalog.getFilterById(id)
        override fun getFiltersByCategory(category: FilterCategory): List<FilterPreset> =
            FilterCatalog.getFiltersByCategory(category)
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeContext = TestContext()
        fakeFilterRepository = FakeFilterRepository()
        viewModel = FilmRollViewModel(fakeContext, fakeFilterRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialCapacity_is24() {
        assertEquals(24, viewModel.uiState.value.rollCapacity)
        assertEquals(1, viewModel.uiState.value.rollNumber)
        assertEquals(0, viewModel.uiState.value.capturedFrames.size)
        assertFalse(viewModel.uiState.value.isRollComplete)
    }

    @Test
    fun setRollCapacity_beforeShooting_updatesCapacity() {
        viewModel.setRollCapacity(36)
        assertEquals(36, viewModel.uiState.value.rollCapacity)
    }

    @Test
    fun captureFrame_addsSequentialFrames() = runTest {
        viewModel.captureFrame("/mock/path1.jpg")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.capturedFrames.size)
        assertEquals(1, state.capturedFrames.first().frameIndex)
        assertEquals("/mock/path1.jpg", state.capturedFrames.first().imageUri)
        assertFalse(state.isRollComplete)
    }

    @Test
    fun completeRollManually_completesRoll() = runTest {
        viewModel.captureFrame("/mock/path1.jpg")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.completeRollManually()
        assertTrue(viewModel.uiState.value.isRollComplete)
    }

    @Test
    fun startNewRoll_incrementsRollNumberAndResetsFrames() = runTest {
        viewModel.captureFrame("/mock/path1.jpg")
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.completeRollManually()

        viewModel.startNewRoll()
        val state = viewModel.uiState.value
        assertEquals(2, state.rollNumber)
        assertEquals(0, state.capturedFrames.size)
        assertFalse(state.isRollComplete)
    }
}
