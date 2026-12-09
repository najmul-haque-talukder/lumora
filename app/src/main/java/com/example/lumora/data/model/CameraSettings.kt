package com.example.lumora.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class FlashMode {
    OFF, ON, AUTO, TORCH
}

@Serializable
enum class AspectRatioOption(val ratio: Float, val label: String) {
    RATIO_4_3(4f / 3f, "4:3"),
    RATIO_16_9(16f / 9f, "16:9"),
    RATIO_2_39_1(2.39f, "2.39:1 Widescreen"),
    RATIO_1_1(1f, "1:1"),
    RATIO_FULL(0f, "Full") // 0f indicates screen ratio
}

@Serializable
enum class VideoFrameRate(val fps: Int, val label: String) {
    FPS_24(24, "24 FPS"),
    FPS_30(30, "30 FPS"),
    FPS_60(60, "60 FPS")
}

@Serializable
enum class TimerOption(val seconds: Int, val label: String) {
    OFF(0, "Off"),
    SEC_3(3, "3s"),
    SEC_10(10, "10s")
}

@Serializable
enum class GridOverlayType(val label: String) {
    NONE("None"),
    RULE_OF_THIRDS("3x3 Grid"),
    GOLDEN_RATIO("Golden Ratio"),
    SQUARE("Square")
}

@Serializable
enum class ExportQuality(val qualityInt: Int, val label: String) {
    HIGH(85, "High (85%)"),
    VERY_HIGH(95, "Very High (95%)"),
    MAXIMUM(100, "Maximum (100%)")
}

@Serializable
enum class ThemePreference(val label: String) {
    SYSTEM("System Default"),
    LIGHT("Light"),
    DARK("Dark")
}
