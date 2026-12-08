package com.example.lumora.data.model

object FilmBorderCatalog {
    val borders: List<FilmBorder> = listOf(
        FilmBorder(
            id = 1,
            name = "Classic 35mm Frame",
            description = "Standard 35mm black film frame border with subtle rebate line.",
            borderType = BorderType.CLASSIC_35MM,
            defaultThickness = 0.04f,
            defaultColor = 0xFF121212,
            defaultCornerRadius = 0f,
            hasSprockets = false,
            defaultOpacity = 1.0f
        ),
        FilmBorder(
            id = 2,
            name = "Negative Strip",
            description = "Inverted film negative border with frame numbers and code markings.",
            borderType = BorderType.FILM_NEGATIVE,
            defaultThickness = 0.06f,
            defaultColor = 0xFF1A1A1A,
            defaultCornerRadius = 2f,
            hasSprockets = false,
            defaultOpacity = 1.0f
        ),
        FilmBorder(
            id = 3,
            name = "Sprocket Hole 35",
            description = "Authentic analog film strip with side perforation sprocket holes.",
            borderType = BorderType.SPROCKET_HOLE,
            defaultThickness = 0.08f,
            defaultColor = 0xFF0D0D0D,
            defaultCornerRadius = 0f,
            hasSprockets = true,
            defaultOpacity = 1.0f
        ),
        FilmBorder(
            id = 4,
            name = "Vintage Roll 120",
            description = "Medium format roll film style with weathered edge texture.",
            borderType = BorderType.VINTAGE_FILM_ROLL,
            defaultThickness = 0.07f,
            defaultColor = 0xFF1C1A17,
            defaultCornerRadius = 0f,
            hasSprockets = false,
            defaultOpacity = 0.95f
        ),
        FilmBorder(
            id = 5,
            name = "Kodak Style Yellow",
            description = "Classic analog film border with yellow accent rebate and frame markings.",
            borderType = BorderType.KODAK_INSPIRED,
            defaultThickness = 0.06f,
            defaultColor = 0xFF202020,
            defaultCornerRadius = 0f,
            hasSprockets = false,
            defaultOpacity = 1.0f
        ),
        FilmBorder(
            id = 6,
            name = "Classic Polaroid 600",
            description = "Iconic white instant print frame with extended bottom chin.",
            borderType = BorderType.POLAROID,
            defaultThickness = 0.08f,
            defaultColor = 0xFFF5F4F0,
            defaultCornerRadius = 4f,
            hasSprockets = false,
            defaultOpacity = 1.0f
        ),
        FilmBorder(
            id = 7,
            name = "Instax Mini Border",
            description = "Modern mini instant photo border with rounded inner photo window.",
            borderType = BorderType.INSTAX,
            defaultThickness = 0.07f,
            defaultColor = 0xFFFAFAFA,
            defaultCornerRadius = 8f,
            hasSprockets = false,
            defaultOpacity = 1.0f
        ),
        FilmBorder(
            id = 8,
            name = "Cinema Widescreen 2.39",
            description = "Anamorphic theatrical widescreen black letterbox bars.",
            borderType = BorderType.CINEMA_WIDESCREEN,
            defaultThickness = 0.12f,
            defaultColor = 0xFF000000,
            defaultCornerRadius = 0f,
            hasSprockets = false,
            defaultOpacity = 1.0f
        ),
        FilmBorder(
            id = 9,
            name = "Lab Contact Sheet",
            description = "Darkroom proof sheet frame with grid lines and frame indexing.",
            borderType = BorderType.CONTACT_SHEET,
            defaultThickness = 0.05f,
            defaultColor = 0xFF111111,
            defaultCornerRadius = 0f,
            hasSprockets = true,
            defaultOpacity = 1.0f
        ),
        FilmBorder(
            id = 10,
            name = "Vintage Paper Deckle",
            description = "Aged textured paper card frame with soft deckled edges.",
            borderType = BorderType.VINTAGE_PAPER,
            defaultThickness = 0.06f,
            defaultColor = 0xFFEDE7D9,
            defaultCornerRadius = 6f,
            hasSprockets = false,
            defaultOpacity = 0.98f
        ),
        FilmBorder(
            id = 11,
            name = "Minimalist White Mat",
            description = "Clean modern gallery style crisp white matting border.",
            borderType = BorderType.MINIMAL_WHITE,
            defaultThickness = 0.05f,
            defaultColor = 0xFFFFFFFF,
            defaultCornerRadius = 0f,
            hasSprockets = false,
            defaultOpacity = 1.0f
        ),
        FilmBorder(
            id = 12,
            name = "Midnight Black Mat",
            description = "Deep dark jet black matting border for dramatic focus.",
            borderType = BorderType.MIDNIGHT_BLACK,
            defaultThickness = 0.05f,
            defaultColor = 0xFF000000,
            defaultCornerRadius = 0f,
            hasSprockets = false,
            defaultOpacity = 1.0f
        ),
        FilmBorder(
            id = 13,
            name = "Retro Digital OSD",
            description = "Early 2000s digital camera onscreen display frame overlay.",
            borderType = BorderType.RETRO_DIGITAL,
            defaultThickness = 0.03f,
            defaultColor = 0xAA000000,
            defaultCornerRadius = 0f,
            hasSprockets = false,
            defaultOpacity = 0.85f
        ),
        FilmBorder(
            id = 14,
            name = "Classic Glossy Print",
            description = "Traditional photo lab print with thin white border margin.",
            borderType = BorderType.CLASSIC_PRINT,
            defaultThickness = 0.03f,
            defaultColor = 0xFFFDFDFD,
            defaultCornerRadius = 2f,
            hasSprockets = false,
            defaultOpacity = 1.0f
        ),
        FilmBorder(
            id = 15,
            name = "Editorial Magazine Layout",
            description = "High fashion magazine white margin with elegant proportions.",
            borderType = BorderType.EDITORIAL_MAGAZINE,
            defaultThickness = 0.09f,
            defaultColor = 0xFFF7F7F7,
            defaultCornerRadius = 0f,
            hasSprockets = false,
            defaultOpacity = 1.0f
        )
    )

    fun getBorderById(id: Int): FilmBorder? = borders.find { it.id == id }
}
