package com.example.lumora.data.model

import kotlinx.serialization.Serializable

@Serializable
data class FilmBorderConfig(
    val borderId: Int = 1,
    val thickness: Float = 0.05f,
    val colorHex: String = "#121212",
    val opacity: Float = 1.0f,
    val cornerRadius: Float = 0f,
    val customText: String? = null,
    val showSprockets: Boolean = true,
    val showEdgeText: Boolean = true,
    val showFrameNumber: Boolean = true
)

