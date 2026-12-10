package com.example.lumora.ui.gallery

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lumora.data.model.FilterCatalog
import com.example.lumora.data.repository.EditProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

data class GalleryUiState(
    val categoryTab: GalleryCategoryTab = GalleryCategoryTab.ALL,
    val searchQuery: String = "",
    val sortOption: GallerySortOption = GallerySortOption.DATE_DESC,
    val selectedPhotoUris: Set<String> = emptySet(),
    val selectedPhotoForDetail: GalleryPhoto? = null,
    val favoritesSet: Set<String> = emptySet(),
    val isMultiSelecting: Boolean = false,
    val isLoading: Boolean = false
)

@HiltViewModel
class GalleryViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val editProjectRepository: EditProjectRepository
) : ViewModel() {

    internal var ioDispatcher: CoroutineDispatcher = Dispatchers.IO

    internal constructor(
        context: Context,
        editProjectRepository: EditProjectRepository,
        ioDispatcher: CoroutineDispatcher
    ) : this(context, editProjectRepository) {
        this.ioDispatcher = ioDispatcher
    }

    private val _uiState = MutableStateFlow(GalleryUiState())
    val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()

    private val _rawPhotos = MutableStateFlow<List<GalleryPhoto>>(emptyList())

    val filteredPhotos: StateFlow<List<GalleryPhoto>> = combine(
        _rawPhotos,
        _uiState
    ) { rawList, state ->
        var list = rawList.map { photo ->
            photo.copy(isFavorite = state.favoritesSet.contains(photo.uri))
        }

        // Category Filter
        list = when (state.categoryTab) {
            GalleryCategoryTab.ALL -> list
            GalleryCategoryTab.LUMORA_CAPTURES -> list.filter { it.isLumoraCapture }
            GalleryCategoryTab.EDITED -> list.filter { it.isEdited }
            GalleryCategoryTab.FAVORITES -> list.filter { state.favoritesSet.contains(it.uri) }
        }

        // Search Filter
        if (state.searchQuery.isNotBlank()) {
            val query = state.searchQuery.trim().lowercase()
            list = list.filter {
                it.title.lowercase().contains(query) ||
                        (it.filterName?.lowercase()?.contains(query) == true)
            }
        }

        // Sorting
        when (state.sortOption) {
            GallerySortOption.DATE_DESC -> list.sortedByDescending { it.dateTaken }
            GallerySortOption.DATE_ASC -> list.sortedBy { it.dateTaken }
            GallerySortOption.NAME_ASC -> list.sortedBy { it.title.lowercase() }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    init {
        loadPhotos()
    }

    fun loadPhotos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val photosList = mutableListOf<GalleryPhoto>()

            withContext(ioDispatcher) {
                // 1. Load captured photos from cache dir
                val captureDir = File(context.cacheDir, "lumora_captures")
                if (captureDir.exists()) {
                    captureDir.listFiles()?.filter { it.extension in listOf("jpg", "png", "jpeg") }?.forEach { file ->
                        photosList.add(
                            GalleryPhoto(
                                uri = file.absolutePath,
                                title = file.nameWithoutExtension,
                                dateTaken = file.lastModified(),
                                resolution = "2048x1536",
                                filterName = "Kodak Gold 200",
                                isLumoraCapture = true,
                                isEdited = false
                            )
                        )
                    }
                }

                // 2. Load device photos from MediaStore if storage permission is granted
                try {
                    val storagePermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Manifest.permission.READ_MEDIA_IMAGES
                    } else {
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    }
                    if (ContextCompat.checkSelfPermission(context, storagePermission) == PackageManager.PERMISSION_GRANTED) {
                        val projection = arrayOf(
                            MediaStore.Images.Media._ID,
                            MediaStore.Images.Media.DISPLAY_NAME,
                            MediaStore.Images.Media.DATE_TAKEN,
                            MediaStore.Images.Media.WIDTH,
                            MediaStore.Images.Media.HEIGHT
                        )
                        val sortOrder = "${MediaStore.Images.Media.DATE_TAKEN} DESC"
                        context.contentResolver?.query(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            projection,
                            null,
                            null,
                            sortOrder
                        )?.use { cursor ->
                            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                            val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
                            val widthColumn = cursor.getColumnIndex(MediaStore.Images.Media.WIDTH)
                            val heightColumn = cursor.getColumnIndex(MediaStore.Images.Media.HEIGHT)

                            while (cursor.moveToNext()) {
                                val id = cursor.getLong(idColumn)
                                val name = cursor.getString(nameColumn) ?: "Device Photo"
                                val dateTaken = cursor.getLong(dateColumn)
                                val width = if (widthColumn >= 0) cursor.getInt(widthColumn) else 1920
                                val height = if (heightColumn >= 0) cursor.getInt(heightColumn) else 1080
                                val contentUri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)

                                photosList.add(
                                    GalleryPhoto(
                                        uri = contentUri.toString(),
                                        title = name,
                                        dateTaken = if (dateTaken > 0) dateTaken else System.currentTimeMillis(),
                                        resolution = "${width}x${height}",
                                        filterName = null,
                                        isLumoraCapture = name.contains("LUMORA", ignoreCase = true),
                                        isEdited = false
                                    )
                                )
                            }
                        }
                    }
                } catch (e: Throwable) {
                    // Ignore exception in unit test or non-Android environment
                }

                // Load device videos from MediaStore if storage / media video permission is granted
                try {
                    val videoPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Manifest.permission.READ_MEDIA_VIDEO
                    } else {
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    }
                    if (ContextCompat.checkSelfPermission(context, videoPermission) == PackageManager.PERMISSION_GRANTED) {
                        val videoProjection = arrayOf(
                            MediaStore.Video.Media._ID,
                            MediaStore.Video.Media.DISPLAY_NAME,
                            MediaStore.Video.Media.DATE_TAKEN,
                            MediaStore.Video.Media.WIDTH,
                            MediaStore.Video.Media.HEIGHT
                        )
                        val videoSortOrder = "${MediaStore.Video.Media.DATE_TAKEN} DESC"
                        context.contentResolver?.query(
                            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                            videoProjection,
                            null,
                            null,
                            videoSortOrder
                        )?.use { cursor ->
                            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                            val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_TAKEN)
                            val widthColumn = cursor.getColumnIndex(MediaStore.Video.Media.WIDTH)
                            val heightColumn = cursor.getColumnIndex(MediaStore.Video.Media.HEIGHT)

                            while (cursor.moveToNext()) {
                                val id = cursor.getLong(idColumn)
                                val name = cursor.getString(nameColumn) ?: "Device Video"
                                val dateTaken = cursor.getLong(dateColumn)
                                val width = if (widthColumn >= 0) cursor.getInt(widthColumn) else 1920
                                val height = if (heightColumn >= 0) cursor.getInt(heightColumn) else 1080
                                val contentUri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)

                                photosList.add(
                                    GalleryPhoto(
                                        uri = contentUri.toString(),
                                        title = name,
                                        dateTaken = if (dateTaken > 0) dateTaken else System.currentTimeMillis(),
                                        resolution = "${width}x${height}",
                                        filterName = null,
                                        isLumoraCapture = name.contains("LUMORA", ignoreCase = true),
                                        isEdited = false
                                    )
                                )
                            }
                        }
                    }
                } catch (e: Throwable) {
                    // Ignore exception in unit test or non-Android environment
                }
            }

            // 3. Load edited projects from repository
            editProjectRepository.getAllProjects().collect { projects ->
                val projectPhotos = projects.map { doc ->
                    val filterName = FilterCatalog.getFilterById(doc.filterId)?.name ?: "Preset #${doc.filterId}"
                    GalleryPhoto(
                        uri = doc.originalImagePath,
                        title = "Edited Project ${doc.id.take(8)}",
                        dateTaken = doc.timestamp,
                        resolution = "2048x1536",
                        filterName = filterName,
                        isLumoraCapture = true,
                        isEdited = true,
                        editDocument = doc
                    )
                }

                val combined = (photosList + projectPhotos).distinctBy { it.uri }
                _rawPhotos.value = combined
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun setCategoryTab(tab: GalleryCategoryTab) {
        _uiState.update { it.copy(categoryTab = tab) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setSortOption(option: GallerySortOption) {
        _uiState.update { it.copy(sortOption = option) }
    }

    fun toggleSelection(uri: String) {
        _uiState.update { current ->
            val updated = current.selectedPhotoUris.toMutableSet()
            if (updated.contains(uri)) {
                updated.remove(uri)
            } else {
                updated.add(uri)
            }
            current.copy(
                selectedPhotoUris = updated,
                isMultiSelecting = updated.isNotEmpty()
            )
        }
    }

    fun selectAll() {
        val allUris = filteredPhotos.value.map { it.uri }.toSet()
        _uiState.update {
            it.copy(
                selectedPhotoUris = allUris,
                isMultiSelecting = allUris.isNotEmpty()
            )
        }
    }

    fun clearSelection() {
        _uiState.update {
            it.copy(
                selectedPhotoUris = emptySet(),
                isMultiSelecting = false
            )
        }
    }

    fun deleteSelectedPhotos() {
        val toDelete = _uiState.value.selectedPhotoUris
        if (toDelete.isEmpty()) return

        viewModelScope.launch {
            toDelete.forEach { uri ->
                val file = File(uri)
                if (file.exists()) {
                    file.delete()
                }
            }
            _rawPhotos.update { current ->
                current.filterNot { toDelete.contains(it.uri) }
            }
            clearSelection()
        }
    }

    fun toggleFavorite(uri: String) {
        _uiState.update { current ->
            val updated = current.favoritesSet.toMutableSet()
            if (updated.contains(uri)) {
                updated.remove(uri)
            } else {
                updated.add(uri)
            }
            current.copy(favoritesSet = updated)
        }
    }

    fun addPhotosFromPicker(uris: List<String>) {
        if (uris.isEmpty()) return
        val newPhotos = uris.mapIndexed { index, uriStr ->
            GalleryPhoto(
                uri = uriStr,
                title = "Imported Photo #${index + 1}",
                dateTaken = System.currentTimeMillis() - (index * 1000L),
                resolution = "1920x1080",
                filterName = null,
                isLumoraCapture = false,
                isEdited = false
            )
        }
        _rawPhotos.update { current ->
            (newPhotos + current).distinctBy { it.uri }
        }
    }

    fun showDetailDialog(photo: GalleryPhoto) {
        _uiState.update { it.copy(selectedPhotoForDetail = photo) }
    }

    fun dismissDetailDialog() {
        _uiState.update { it.copy(selectedPhotoForDetail = null) }
    }

    fun shareSelectedPhotos(context: Context) {
        val selectedUris = _uiState.value.selectedPhotoUris
        if (selectedUris.isEmpty()) return

        val intentUris = ArrayList<Uri>()
        selectedUris.forEach { uriStr ->
            if (uriStr.startsWith("content://") || uriStr.startsWith("file://")) {
                intentUris.add(Uri.parse(uriStr))
            } else {
                intentUris.add(Uri.fromFile(File(uriStr)))
            }
        }

        val shareIntent = Intent().apply {
            action = if (intentUris.size == 1) Intent.ACTION_SEND else Intent.ACTION_SEND_MULTIPLE
            type = "image/*"
            if (intentUris.size == 1) {
                putExtra(Intent.EXTRA_STREAM, intentUris[0])
            } else {
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, intentUris)
            }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(shareIntent, "Share LUMORA Photos"))
    }
}
