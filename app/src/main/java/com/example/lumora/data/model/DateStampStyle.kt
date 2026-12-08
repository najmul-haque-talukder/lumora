package com.example.lumora.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class DateStampStyle(
    val displayName: String,
    val colorHex: String,
    val glowColorHex: String? = null
) {
    VINTAGE_ORANGE("Vintage Orange", "#FF7700", "#FF4400"),
    DIGITAL_YELLOW("Digital Yellow", "#FFD700", "#FFA500"),
    CLASSIC_WHITE("Classic White", "#FFFFFF", "#88FFFFFF"),
    RETRO_RED("Retro Red", "#FF1E1E", "#CC0000"),
    MINIMAL_BLACK("Minimal Black", "#111111", null)
}
