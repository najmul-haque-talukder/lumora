package com.example.lumora.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class BorderType(val displayName: String, val description: String) {
    CLASSIC_35MM("Classic 35mm", "Standard 35mm film frame with black border and subtle frame lines"),
    FILM_NEGATIVE("Film Negative", "Inverted film strip edge with frame numbers and code markings"),
    SPROCKET_HOLE("Sprocket Hole", "Authentic analog film strip featuring visible perforation sprocket holes"),
    VINTAGE_FILM_ROLL("Vintage Film Roll", "Rustic distressed film border with weathered edge textures"),
    KODAK_INSPIRED("Kodak Inspired", "Iconic yellow-accented classic film strip with edge printing"),
    POLAROID("Polaroid", "Classic instant film frame with wide bottom chin for writing text"),
    INSTAX("Instax", "Modern mini instant photo border with rounded inner corners"),
    CINEMA_WIDESCREEN("Cinema Widescreen", "2.39:1 letterbox anamorphic widescreen cinema bars"),
    CONTACT_SHEET("Contact Sheet", "Grid contact sheet frame with frame numbers and grid lines"),
    VINTAGE_PAPER("Vintage Paper", "Deckled edge aged paper card border with texture"),
    MINIMAL_WHITE("Minimal White", "Clean modern gallery white mat border"),
    MIDNIGHT_BLACK("Midnight Black", "Deep jet black framing border for dramatic contrast"),
    RETRO_DIGITAL("Retro Digital", "Pixelated digital camera display border with info overlays"),
    CLASSIC_PRINT("Classic Print", "Traditional lab photo print border with thin white margin"),
    EDITORIAL_MAGAZINE("Editorial Magazine", "Full-page fashion magazine layout border with clean margins")
}
