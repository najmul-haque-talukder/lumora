package com.example.lumora.data.model

import kotlinx.serialization.Serializable

@Serializable
data class FilmBorder(
    val id: Int,
    val name: String,
    val description: String,
    val borderType: BorderType,
    val defaultThickness: Float = 0.05f,
    val defaultColor: Long = 0xFFFFFFFF,
    val defaultCornerRadius: Float = 0f,
    val hasSprockets: Boolean = false,
    val defaultOpacity: Float = 1.0f
)
