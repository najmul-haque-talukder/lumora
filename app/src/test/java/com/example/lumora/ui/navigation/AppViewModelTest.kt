package com.example.lumora.ui.navigation

import com.example.lumora.data.model.EditDocument
import com.example.lumora.data.model.FilterCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class AppViewModelTest {

    private lateinit var viewModel: AppViewModel

    @Before
    fun setUp() {
        viewModel = AppViewModel()
    }

    @Test
    fun initialScreen_isCamera() {
        val state = viewModel.navState.value
        assertEquals(Screen.Camera, state.currentScreen)
        assertNull(state.activeImageUri)
        assertNull(state.activeEditDocument)
        assertNull(state.activeFilterForCamera)
        assertNull(state.activeFilterForEditor)
    }

    @Test
    fun navigateTo_changesCurrentScreen() {
        viewModel.navigateTo(Screen.Gallery)
        assertEquals(Screen.Gallery, viewModel.navState.value.currentScreen)

        viewModel.navigateTo(Screen.Profile)
        assertEquals(Screen.Profile, viewModel.navState.value.currentScreen)
    }

    @Test
    fun openInEditor_setsScreenImageUriAndDocument() {
        val testDoc = EditDocument(id = "doc_123", originalImagePath = "/path/to/img.jpg")
        viewModel.openInEditor("/path/to/img.jpg", testDoc)

        val state = viewModel.navState.value
        assertEquals(Screen.Editor, state.currentScreen)
        assertEquals("/path/to/img.jpg", state.activeImageUri)
        assertEquals(testDoc, state.activeEditDocument)
    }

    @Test
    fun useFilterInCamera_setsScreenAndFilter() {
        val filter = FilterCatalog.filters.first()
        viewModel.useFilterInCamera(filter)

        val state = viewModel.navState.value
        assertEquals(Screen.Camera, state.currentScreen)
        assertEquals(filter, state.activeFilterForCamera)

        viewModel.clearActiveFilterForCamera()
        assertNull(viewModel.navState.value.activeFilterForCamera)
    }

    @Test
    fun applyFilterInEditor_setsScreenAndFilter() {
        val filter = FilterCatalog.filters.last()
        viewModel.applyFilterInEditor(filter, "/path/to/photo.jpg")

        val state = viewModel.navState.value
        assertEquals(Screen.Editor, state.currentScreen)
        assertEquals("/path/to/photo.jpg", state.activeImageUri)
        assertEquals(filter, state.activeFilterForEditor)

        viewModel.clearActiveFilterForEditor()
        assertNull(viewModel.navState.value.activeFilterForEditor)
    }
}
