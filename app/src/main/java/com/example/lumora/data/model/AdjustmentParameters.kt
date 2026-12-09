package com.example.lumora.data.model

import kotlinx.serialization.Serializable

@Serializable
data class AdjustmentParameters(
    val exposure: Float = 0f,            // -1.0 to 1.0
    val brightness: Float = 0f,          // -1.0 to 1.0
    val contrast: Float = 0f,            // -1.0 to 1.0
    val saturation: Float = 0f,          // -1.0 to 1.0
    val vibrance: Float = 0f,            // -1.0 to 1.0
    val temperature: Float = 0f,         // -1.0 to 1.0 (warm / cool)
    val tint: Float = 0f,                // -1.0 to 1.0 (green / magenta)
    val highlights: Float = 0f,          // -1.0 to 1.0
    val shadows: Float = 0f,             // -1.0 to 1.0
    val whites: Float = 0f,              // -1.0 to 1.0
    val blacks: Float = 0f,              // -1.0 to 1.0
    val grain: Float = 0f,               // 0.0 to 1.0
    val fade: Float = 0f,                // 0.0 to 1.0
    val vignette: Float = 0f,            // 0.0 to 1.0
    val glow: Float = 0f,                // 0.0 to 1.0
    val bloom: Float = 0f,               // 0.0 to 1.0
    val halation: Float = 0f,            // 0.0 to 1.0
    val lightLeak: Float = 0f,           // 0.0 to 1.0
    val chromaticAberration: Float = 0f, // 0.0 to 1.0
    val softFocus: Float = 0f,           // 0.0 to 1.0
    val anamorphicFlare: Float = 0f,     // 0.0 to 1.0 (horizontal blue/amber streak flare)
    val lutName: String? = null
)
