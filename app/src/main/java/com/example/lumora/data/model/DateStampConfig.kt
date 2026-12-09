package com.example.lumora.data.model

import kotlinx.serialization.Serializable

@Serializable
data class DateStampConfig(
    val enabled: Boolean = false,
    val format: DateStampFormat = DateStampFormat.YY_MM_DD,
    val style: DateStampStyle = DateStampStyle.VINTAGE_ORANGE,
    val fontSize: Float = 16f,
    val opacity: Float = 0.9f,
    val positionX: Float = 0.85f, // 0.0 to 1.0 (relative to canvas width)
    val positionY: Float = 0.90f, // 0.0 to 1.0 (relative to canvas height)
    val customText: String? = null,
    val metadata: DateStampMetadata = DateStampMetadata()
)
