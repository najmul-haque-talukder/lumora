package com.example.lumora.data.model

import kotlinx.serialization.Serializable

@Serializable
data class EditDocument(
    val id: String,
    val originalImagePath: String,
    val filterId: Int = 1,
    val filterIntensity: Float = 1.0f,
    val adjustments: AdjustmentParameters = AdjustmentParameters(),
    val borderId: Int? = null,
    val borderConfig: FilmBorderConfig = FilmBorderConfig(),
    val dateStampConfig: DateStampConfig = DateStampConfig(),
    val cropAspectRatio: Float? = null,
    val rotateDegrees: Float = 0f,
    val timestamp: Long = System.currentTimeMillis()
)
