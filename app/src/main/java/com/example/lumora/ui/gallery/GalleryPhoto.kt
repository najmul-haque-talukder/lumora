package com.example.lumora.ui.gallery

import com.example.lumora.data.model.EditDocument

enum class GalleryCategoryTab(val label: String) {
    ALL("All Photos"),
    LUMORA_CAPTURES("LUMORA Captures"),
    EDITED("Edited"),
    FAVORITES("Favorites")
}

enum class GallerySortOption(val label: String) {
    DATE_DESC("Newest First"),
    DATE_ASC("Oldest First"),
    NAME_ASC("Name (A-Z)")
}

data class GalleryPhoto(
    val uri: String,
    val title: String,
    val dateTaken: Long,
    val resolution: String = "1920x1080",
    val filterName: String? = null,
    val isLumoraCapture: Boolean = false,
    val isEdited: Boolean = false,
    val isFavorite: Boolean = false,
    val exifCameraModel: String = "LUMORA Camera",
    val exifIso: String = "ISO 200",
    val exifAperture: String = "f/1.8",
    val exifShutterSpeed: String = "1/125s",
    val editDocument: EditDocument? = null
)
