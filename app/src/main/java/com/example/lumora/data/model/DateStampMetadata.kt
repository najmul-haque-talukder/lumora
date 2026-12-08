package com.example.lumora.data.model

import kotlinx.serialization.Serializable

@Serializable
data class DateStampMetadata(
    val iso: String? = "ISO 400",
    val shutter: String? = "1/250s",
    val aperture: String? = "f/2.0",
    val lens: String? = "35mm",
    val model: String? = "LUMORA F-50",
    val showIso: Boolean = true,
    val showShutter: Boolean = true,
    val showAperture: Boolean = true,
    val showLens: Boolean = true,
    val showModel: Boolean = true
)

