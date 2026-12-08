package com.example.lumora.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class FilterCategory(val displayName: String, val description: String) {
    RETRO_NOSTALGIA("Retro & Nostalgia", "Classic vintage color shifts and nostalgic analog warm tones"),
    WARM_GOLDEN("Warm & Golden", "Sun-drenched golden hour tones, rich ambers and warm highlights"),
    GLOW_DREAMY("Glow & Dreamy", "Soft ethereal diffusion, dreamy bloom and romantic hazes"),
    CINEMATIC("Cinematic", "High contrast film grades, moody teal & orange and blockbuster color profiles"),
    ANALOG_FILM("Analog Film", "Faithful emulations of legendary 35mm, 120 film stocks and monochrome classics"),
    MODERN_EDITORIAL("Modern Editorial", "Sleek magazine aesthetic, clean whites, high fidelity and minimalist palettes"),
    CREATIVE_EXPERIMENTAL("Creative & Experimental", "Bold artistic color shifts, prism refraction, infrared and neon vibes")
}
