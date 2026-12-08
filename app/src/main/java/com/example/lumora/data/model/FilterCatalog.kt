package com.example.lumora.data.model

object FilterCatalog {
    val filters: List<FilterPreset> = listOf(
        // RETRO & NOSTALGIA (1 - 8)
        FilterPreset(
            id = 1,
            name = "Kodachrome 64",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Warm, vivid reds and classic 1970s slide film look with subtle grain.",
            parameters = AdjustmentParameters(
                exposure = 0.05f, contrast = 0.15f, saturation = 0.10f, vibrance = 0.15f,
                temperature = 0.20f, tint = 0.05f, highlights = -0.10f, shadows = 0.05f,
                grain = 0.25f, fade = 0.08f, vignette = 0.15f
            )
        ),
        FilterPreset(
            id = 2,
            name = "Super 8 Retro",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Soft retro grain, faded blacks, warm highlights reminiscent of 8mm home movies.",
            parameters = AdjustmentParameters(
                contrast = -0.05f, saturation = -0.10f, temperature = 0.25f, tint = 0.10f,
                shadows = 0.15f, grain = 0.45f, fade = 0.20f, vignette = 0.25f, lightLeak = 0.15f
            )
        ),
        FilterPreset(
            id = 3,
            name = "Polaroid 600",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Instant film aesthetic with elevated shadows, soft magenta tint, and organic fade.",
            parameters = AdjustmentParameters(
                exposure = 0.08f, contrast = -0.10f, saturation = -0.05f, temperature = 0.10f,
                tint = 0.15f, shadows = 0.20f, fade = 0.25f, vignette = 0.10f, grain = 0.30f
            )
        ),
        FilterPreset(
            id = 4,
            name = "80s Synthwave",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Vibrant retro vibes with deep shadows, neon magenta tint, and punchy contrast.",
            parameters = AdjustmentParameters(
                contrast = 0.25f, saturation = 0.30f, vibrance = 0.25f, temperature = -0.15f,
                tint = 0.35f, blacks = -0.15f, grain = 0.20f, vignette = 0.20f
            )
        ),
        FilterPreset(
            id = 5,
            name = "Disposable 90s",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Flash snapshot style with high saturation, slight chromatic aberration, and grain.",
            parameters = AdjustmentParameters(
                brightness = 0.10f, contrast = 0.20f, saturation = 0.25f, temperature = 0.12f,
                highlights = 0.15f, grain = 0.35f, chromaticAberration = 0.20f, vignette = 0.15f
            )
        ),
        FilterPreset(
            id = 6,
            name = "Warm Sepia",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Timeless monochromatic sepia tone with soft contrast and paper warmth.",
            parameters = AdjustmentParameters(
                saturation = -0.85f, temperature = 0.45f, tint = 0.20f, contrast = 0.05f,
                fade = 0.15f, grain = 0.25f, vignette = 0.20f
            )
        ),
        FilterPreset(
            id = 7,
            name = "Old Paper Print",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Aged matte print style with heavy fade, warm cream highlights, and soft contrast.",
            parameters = AdjustmentParameters(
                contrast = -0.20f, saturation = -0.30f, temperature = 0.30f, tint = 0.10f,
                highlights = -0.15f, shadows = 0.25f, fade = 0.35f, grain = 0.20f
            )
        ),
        FilterPreset(
            id = 8,
            name = "VCR Glitch Film",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Analog magnetic video noise effect with chromatic aberration and cool blue tint.",
            parameters = AdjustmentParameters(
                contrast = 0.10f, saturation = -0.15f, temperature = -0.20f, tint = -0.10f,
                grain = 0.50f, chromaticAberration = 0.35f, lightLeak = 0.10f
            )
        ),

        // WARM & GOLDEN (9 - 15)
        FilterPreset(
            id = 9,
            name = "Golden Hour 70s",
            category = FilterCategory.WARM_GOLDEN,
            description = "Intense golden warmth, boosted highlights, and rich amber midtones.",
            parameters = AdjustmentParameters(
                exposure = 0.05f, contrast = 0.10f, saturation = 0.20f, temperature = 0.40f,
                tint = 0.08f, highlights = 0.10f, shadows = 0.05f, glow = 0.15f
            )
        ),
        FilterPreset(
            id = 10,
            name = "Tuscan Sun",
            category = FilterCategory.WARM_GOLDEN,
            description = "Earthy warm tones, vibrant yellows, soft contrast, and radiant warmth.",
            parameters = AdjustmentParameters(
                brightness = 0.05f, contrast = 0.08f, saturation = 0.18f, vibrance = 0.20f,
                temperature = 0.35f, tint = -0.05f, highlights = -0.05f, shadows = 0.10f
            )
        ),
        FilterPreset(
            id = 11,
            name = "Honey Amber",
            category = FilterCategory.WARM_GOLDEN,
            description = "Smooth honey-tinted warmth with soft highlights and deep, cozy shadows.",
            parameters = AdjustmentParameters(
                contrast = 0.05f, saturation = 0.12f, temperature = 0.30f, tint = 0.12f,
                shadows = -0.05f, fade = 0.10f, glow = 0.10f, vignette = 0.10f
            )
        ),
        FilterPreset(
            id = 12,
            name = "Sunset Flare",
            category = FilterCategory.WARM_GOLDEN,
            description = "High vibrance, glowing highlights, warm orange tint, and subtle light leak.",
            parameters = AdjustmentParameters(
                exposure = 0.10f, saturation = 0.25f, vibrance = 0.30f, temperature = 0.45f,
                highlights = 0.20f, glow = 0.25f, lightLeak = 0.25f, bloom = 0.15f
            )
        ),
        FilterPreset(
            id = 13,
            name = "Sahara Dunes",
            category = FilterCategory.WARM_GOLDEN,
            description = "Warm desert aesthetic with lifted shadows, high temperature, and dry contrast.",
            parameters = AdjustmentParameters(
                contrast = 0.15f, saturation = -0.10f, vibrance = 0.10f, temperature = 0.38f,
                highlights = -0.10f, shadows = 0.15f, fade = 0.12f, grain = 0.15f
            )
        ),
        FilterPreset(
            id = 14,
            name = "Warm Breeze",
            category = FilterCategory.WARM_GOLDEN,
            description = "Delicate summer warmth with balanced saturation and gentle highlight roll-off.",
            parameters = AdjustmentParameters(
                brightness = 0.04f, saturation = 0.10f, temperature = 0.22f, tint = 0.04f,
                highlights = -0.08f, shadows = 0.08f, glow = 0.08f
            )
        ),
        FilterPreset(
            id = 15,
            name = "Summer Afternoon",
            category = FilterCategory.WARM_GOLDEN,
            description = "Bright, sunlit tones with glowing highlights and saturated greens and yellows.",
            parameters = AdjustmentParameters(
                exposure = 0.12f, contrast = 0.10f, saturation = 0.22f, vibrance = 0.25f,
                temperature = 0.28f, highlights = 0.15f, bloom = 0.12f
            )
        ),

        // GLOW & DREAMY (16 - 22)
        FilterPreset(
            id = 16,
            name = "Soft Bloom Dream",
            category = FilterCategory.GLOW_DREAMY,
            description = "High bloom and diffusion for a misty, fairytale atmosphere with pastel tones.",
            parameters = AdjustmentParameters(
                contrast = -0.15f, saturation = -0.05f, temperature = 0.10f, highlights = -0.20f,
                shadows = 0.20f, glow = 0.40f, bloom = 0.45f, fade = 0.18f
            )
        ),
        FilterPreset(
            id = 17,
            name = "Angel Glow",
            category = FilterCategory.GLOW_DREAMY,
            description = "Luminous highlights, dreamy halo glow, soft contrast, and ethereal skin tones.",
            parameters = AdjustmentParameters(
                exposure = 0.08f, contrast = -0.10f, saturation = 0.05f, temperature = 0.08f,
                highlights = 0.15f, glow = 0.35f, bloom = 0.30f, halation = 0.15f
            )
        ),
        FilterPreset(
            id = 18,
            name = "Pastel Haze",
            category = FilterCategory.GLOW_DREAMY,
            description = "Soft pastel color palette, reduced contrast, and high fade for a gentle look.",
            parameters = AdjustmentParameters(
                contrast = -0.25f, saturation = -0.15f, vibrance = 0.10f, temperature = 0.05f,
                tint = 0.10f, shadows = 0.25f, fade = 0.30f, glow = 0.20f
            )
        ),
        FilterPreset(
            id = 19,
            name = "Ethereal Mist",
            category = FilterCategory.GLOW_DREAMY,
            description = "Cool pastel mist with high bloom, low saturation, and lifted airy shadows.",
            parameters = AdjustmentParameters(
                brightness = 0.10f, contrast = -0.20f, saturation = -0.20f, temperature = -0.15f,
                tint = -0.05f, shadows = 0.30f, glow = 0.35f, bloom = 0.40f
            )
        ),
        FilterPreset(
            id = 20,
            name = "Fairy Dust",
            category = FilterCategory.GLOW_DREAMY,
            description = "Sparkling highlights, subtle light leak, dreamy glow, and warm pastel tint.",
            parameters = AdjustmentParameters(
                exposure = 0.05f, saturation = 0.10f, temperature = 0.15f, tint = 0.15f,
                highlights = 0.20f, glow = 0.30f, lightLeak = 0.20f, bloom = 0.25f
            )
        ),
        FilterPreset(
            id = 21,
            name = "Cotton Candy",
            category = FilterCategory.GLOW_DREAMY,
            description = "Whimsical pink and cyan pastel color shift with high bloom and low contrast.",
            parameters = AdjustmentParameters(
                contrast = -0.12f, saturation = 0.15f, vibrance = 0.20f, temperature = -0.10f,
                tint = 0.30f, glow = 0.30f, bloom = 0.35f, fade = 0.15f
            )
        ),
        FilterPreset(
            id = 22,
            name = "Silky Romance",
            category = FilterCategory.GLOW_DREAMY,
            description = "Soft romantic glow with warm blush tint, gentle bloom, and silky smooth tones.",
            parameters = AdjustmentParameters(
                brightness = 0.05f, contrast = -0.08f, saturation = 0.08f, temperature = 0.18f,
                tint = 0.12f, shadows = 0.12f, glow = 0.25f, bloom = 0.20f
            )
        ),

        // CINEMATIC (23 - 29)
        FilterPreset(
            id = 23,
            name = "Teal & Orange",
            category = FilterCategory.CINEMATIC,
            description = "Classic Hollywood blockbuster contrast curve, teal shadows and orange skin tones.",
            parameters = AdjustmentParameters(
                contrast = 0.25f, saturation = 0.15f, temperature = -0.10f, tint = -0.15f,
                highlights = 0.15f, shadows = -0.15f, vignette = 0.20f
            )
        ),
        FilterPreset(
            id = 24,
            name = "Noir Mood",
            category = FilterCategory.CINEMATIC,
            description = "Dramatic high-contrast black and white with crushed blacks and bright highlights.",
            parameters = AdjustmentParameters(
                contrast = 0.40f, saturation = -1.0f, highlights = 0.25f, shadows = -0.30f,
                blacks = -0.20f, grain = 0.30f, vignette = 0.30f
            )
        ),
        FilterPreset(
            id = 25,
            name = "Blockbuster 35",
            category = FilterCategory.CINEMATIC,
            description = "Rich cinematic density, deep shadows, subtle halation, and filmic curve.",
            parameters = AdjustmentParameters(
                exposure = -0.04f, contrast = 0.20f, saturation = 0.10f, temperature = 0.08f,
                shadows = -0.12f, halation = 0.20f, grain = 0.20f, vignette = 0.22f
            )
        ),
        FilterPreset(
            id = 26,
            name = "Hollywood Night",
            category = FilterCategory.CINEMATIC,
            description = "Cool midnight blue shadow tones paired with warm tungsten highlight glow.",
            parameters = AdjustmentParameters(
                exposure = -0.08f, contrast = 0.30f, saturation = 0.12f, temperature = -0.25f,
                tint = -0.10f, highlights = 0.20f, shadows = -0.25f, glow = 0.15f
            )
        ),
        FilterPreset(
            id = 27,
            name = "Cyberpunk Neon",
            category = FilterCategory.CINEMATIC,
            description = "Vibrant neon contrast with electric blues, hot pink highlights, and dark shadows.",
            parameters = AdjustmentParameters(
                contrast = 0.35f, saturation = 0.40f, vibrance = 0.35f, temperature = -0.20f,
                tint = 0.30f, blacks = -0.20f, glow = 0.20f, chromaticAberration = 0.15f
            )
        ),
        FilterPreset(
            id = 28,
            name = "Desaturated Drama",
            category = FilterCategory.CINEMATIC,
            description = "Gritty cinematic mood with desaturated colors and strong micro-contrast.",
            parameters = AdjustmentParameters(
                contrast = 0.30f, saturation = -0.45f, vibrance = -0.30f, temperature = -0.05f,
                shadows = -0.15f, grain = 0.25f, vignette = 0.25f
            )
        ),
        FilterPreset(
            id = 29,
            name = "Vintage Cinema",
            category = FilterCategory.CINEMATIC,
            description = "Warm classic movie reel look with soft vignette, subtle grain, and faded blacks.",
            parameters = AdjustmentParameters(
                contrast = 0.12f, saturation = -0.10f, temperature = 0.22f, tint = 0.05f,
                shadows = 0.15f, fade = 0.18f, grain = 0.30f, vignette = 0.28f
            )
        ),

        // ANALOG FILM (30 - 36)
        FilterPreset(
            id = 30,
            name = "Portra 400",
            category = FilterCategory.ANALOG_FILM,
            description = "Renowned portrait film stock with warm, natural skin tones and gentle latitude.",
            parameters = AdjustmentParameters(
                exposure = 0.04f, contrast = 0.05f, saturation = 0.08f, vibrance = 0.12f,
                temperature = 0.15f, tint = 0.05f, highlights = -0.10f, shadows = 0.08f, grain = 0.18f
            )
        ),
        FilterPreset(
            id = 31,
            name = "Tri-X 400 B&W",
            category = FilterCategory.ANALOG_FILM,
            description = "Iconic high-contrast black and white film grain with rich micro-details.",
            parameters = AdjustmentParameters(
                contrast = 0.32f, saturation = -1.0f, highlights = 0.15f, shadows = -0.18f,
                grain = 0.45f, vignette = 0.15f
            )
        ),
        FilterPreset(
            id = 32,
            name = "Fuji Pro 400H",
            category = FilterCategory.ANALOG_FILM,
            description = "Soft pastel cyan and green shadows with smooth skin tones and luminous highlights.",
            parameters = AdjustmentParameters(
                exposure = 0.06f, contrast = -0.04f, saturation = 0.05f, temperature = -0.08f,
                tint = -0.12f, highlights = -0.08f, shadows = 0.12f, grain = 0.15f
            )
        ),
        FilterPreset(
            id = 33,
            name = "Agfa Vista 200",
            category = FilterCategory.ANALOG_FILM,
            description = "Vivid, punchy analog color film look with rich blues and warm reds.",
            parameters = AdjustmentParameters(
                contrast = 0.18f, saturation = 0.25f, vibrance = 0.20f, temperature = 0.10f,
                tint = 0.05f, grain = 0.22f, vignette = 0.12f
            )
        ),
        FilterPreset(
            id = 34,
            name = "Ektar 100",
            category = FilterCategory.ANALOG_FILM,
            description = "Ultra-vivid color saturation, fine grain, and crisp high-definition film aesthetic.",
            parameters = AdjustmentParameters(
                contrast = 0.22f, saturation = 0.35f, vibrance = 0.30f, temperature = 0.05f,
                highlights = 0.10f, shadows = -0.08f, grain = 0.10f
            )
        ),
        FilterPreset(
            id = 35,
            name = "Ilford HP5",
            category = FilterCategory.ANALOG_FILM,
            description = "Smooth medium-contrast B&W film stock with organic grain and rich shadow details.",
            parameters = AdjustmentParameters(
                contrast = 0.15f, saturation = -1.0f, highlights = -0.05f, shadows = 0.10f,
                grain = 0.38f, vignette = 0.10f
            )
        ),
        FilterPreset(
            id = 36,
            name = "CineStill 800T",
            category = FilterCategory.ANALOG_FILM,
            description = "Tungsten-balanced color film with signature red halation around bright highlights.",
            parameters = AdjustmentParameters(
                exposure = 0.02f, contrast = 0.20f, saturation = 0.15f, temperature = -0.30f,
                tint = -0.10f, highlights = 0.20f, halation = 0.40f, grain = 0.25f
            )
        ),

        // MODERN EDITORIAL (37 - 43)
        FilterPreset(
            id = 37,
            name = "Vogue Minimal",
            category = FilterCategory.MODERN_EDITORIAL,
            description = "Clean high-end fashion magazine look with neutral whites and crisp contrast.",
            parameters = AdjustmentParameters(
                exposure = 0.05f, contrast = 0.18f, saturation = -0.10f, vibrance = 0.05f,
                highlights = 0.12f, whites = 0.10f, blacks = -0.08f
            )
        ),
        FilterPreset(
            id = 38,
            name = "High Contrast Urban",
            category = FilterCategory.MODERN_EDITORIAL,
            description = "Sharp urban architectural aesthetic with punchy contrast and deep blacks.",
            parameters = AdjustmentParameters(
                contrast = 0.35f, saturation = 0.10f, highlights = 0.18f, shadows = -0.22f,
                blacks = -0.15f, vignette = 0.15f
            )
        ),
        FilterPreset(
            id = 39,
            name = "Clean Studio",
            category = FilterCategory.MODERN_EDITORIAL,
            description = "Pure neutral color rendition with soft shadow fill and immaculate highlights.",
            parameters = AdjustmentParameters(
                brightness = 0.05f, contrast = 0.05f, saturation = 0.02f, vibrance = 0.05f,
                highlights = -0.05f, shadows = 0.08f
            )
        ),
        FilterPreset(
            id = 40,
            name = "Muted Tones",
            category = FilterCategory.MODERN_EDITORIAL,
            description = "Sophisticated muted palette with desaturated secondary colors and matte finish.",
            parameters = AdjustmentParameters(
                contrast = -0.08f, saturation = -0.35f, vibrance = -0.20f, temperature = 0.05f,
                shadows = 0.10f, fade = 0.15f
            )
        ),
        FilterPreset(
            id = 41,
            name = "Architectural Monochrome",
            category = FilterCategory.MODERN_EDITORIAL,
            description = "Precision black and white with structural contrast and crisp lines.",
            parameters = AdjustmentParameters(
                contrast = 0.28f, saturation = -1.0f, highlights = 0.20f, shadows = -0.15f,
                blacks = -0.10f
            )
        ),
        FilterPreset(
            id = 42,
            name = "Velvet Dusk",
            category = FilterCategory.MODERN_EDITORIAL,
            description = "Elegant evening aesthetic with rich violet shadows and subtle warm highlights.",
            parameters = AdjustmentParameters(
                exposure = -0.05f, contrast = 0.15f, saturation = 0.08f, temperature = -0.12f,
                tint = 0.18f, shadows = -0.10f, vignette = 0.18f
            )
        ),
        FilterPreset(
            id = 43,
            name = "Nordic Frost",
            category = FilterCategory.MODERN_EDITORIAL,
            description = "Clean Scandinavian cool tones with bright whites and crisp blue undertones.",
            parameters = AdjustmentParameters(
                brightness = 0.06f, contrast = 0.12f, saturation = -0.15f, temperature = -0.28f,
                tint = -0.05f, highlights = 0.15f, whites = 0.12f
            )
        ),

        // CREATIVE & EXPERIMENTAL (44 - 50)
        FilterPreset(
            id = 44,
            name = "Infrared Dream",
            category = FilterCategory.CREATIVE_EXPERIMENTAL,
            description = "Surreal foliage color shift turning greens into vivid crimson and magenta.",
            parameters = AdjustmentParameters(
                contrast = 0.20f, saturation = 0.45f, temperature = 0.35f, tint = 0.45f,
                highlights = 0.15f, glow = 0.15f, bloom = 0.15f
            )
        ),
        FilterPreset(
            id = 45,
            name = "Chroma Prism",
            category = FilterCategory.CREATIVE_EXPERIMENTAL,
            description = "Artistic light dispersion with chromatic aberration and rainbow leaks.",
            parameters = AdjustmentParameters(
                exposure = 0.05f, contrast = 0.10f, saturation = 0.20f, vibrance = 0.25f,
                chromaticAberration = 0.45f, lightLeak = 0.30f, bloom = 0.20f
            )
        ),
        FilterPreset(
            id = 46,
            name = "Lomo Cyan",
            category = FilterCategory.CREATIVE_EXPERIMENTAL,
            description = "Quirky Lomography look with intense cyan shift and deep vignette.",
            parameters = AdjustmentParameters(
                contrast = 0.30f, saturation = 0.30f, temperature = -0.35f, tint = -0.25f,
                highlights = 0.10f, shadows = -0.20f, vignette = 0.40f, grain = 0.30f
            )
        ),
        FilterPreset(
            id = 47,
            name = "Solarized Violet",
            category = FilterCategory.CREATIVE_EXPERIMENTAL,
            description = "Experimental inverted highlight tone curve with electric purple and violet tint.",
            parameters = AdjustmentParameters(
                contrast = 0.35f, saturation = 0.40f, temperature = -0.15f, tint = 0.40f,
                highlights = -0.30f, shadows = 0.25f, chromaticAberration = 0.25f
            )
        ),
        FilterPreset(
            id = 48,
            name = "Neon Pulse",
            category = FilterCategory.CREATIVE_EXPERIMENTAL,
            description = "High-energy neon glow with extreme vibrance and stylized color separation.",
            parameters = AdjustmentParameters(
                contrast = 0.40f, saturation = 0.50f, vibrance = 0.45f, temperature = -0.25f,
                tint = 0.35f, glow = 0.35f, bloom = 0.30f
            )
        ),
        FilterPreset(
            id = 49,
            name = "Glitch Matrix",
            category = FilterCategory.CREATIVE_EXPERIMENTAL,
            description = "Cybernetic digital aesthetic with green tint, high grain, and light leaks.",
            parameters = AdjustmentParameters(
                contrast = 0.25f, saturation = -0.20f, temperature = -0.20f, tint = -0.35f,
                grain = 0.55f, chromaticAberration = 0.40f, lightLeak = 0.20f
            )
        ),
        FilterPreset(
            id = 50,
            name = "Psychedelic Pop",
            category = FilterCategory.CREATIVE_EXPERIMENTAL,
            description = "Bold, oversaturated rainbow pop style with high contrast and light leaks.",
            parameters = AdjustmentParameters(
                exposure = 0.10f, contrast = 0.35f, saturation = 0.60f, vibrance = 0.50f,
                temperature = 0.20f, tint = 0.25f, lightLeak = 0.35f, chromaticAberration = 0.30f
            )
        ),

        // CUSTOM INSPIRED SIGNATURE FILTERS (51 - 59)
        FilterPreset(
            id = 51,
            name = "Record Store Warmth",
            category = FilterCategory.WARM_GOLDEN,
            description = "Warm tungsten amber tint, high highlight bloom (0.35f), organic film grain (0.25f), lifted blacks.",
            parameters = AdjustmentParameters(
                temperature = 0.35f, tint = 0.10f, bloom = 0.35f, grain = 0.25f,
                blacks = 0.15f, highlights = 0.10f, saturation = 0.15f
            )
        ),
        FilterPreset(
            id = 52,
            name = "Golden Canopy",
            category = FilterCategory.WARM_GOLDEN,
            description = "Deep contrast, strong warmth (+15), high shadows lift (+0.1f), vignette.",
            parameters = AdjustmentParameters(
                contrast = 0.25f, temperature = 0.40f, shadows = 0.10f, vignette = 0.20f,
                saturation = 0.12f
            )
        ),
        FilterPreset(
            id = 53,
            name = "Teal & Warm Amber Story",
            category = FilterCategory.CINEMATIC,
            description = "Film-inspired color grading with teal shadows, warm golden skin tones, subtle halation.",
            parameters = AdjustmentParameters(
                temperature = 0.15f, tint = -0.15f, contrast = 0.20f, saturation = 0.15f,
                halation = 0.18f, vignette = 0.15f
            )
        ),
        FilterPreset(
            id = 54,
            name = "Misty Meadow",
            category = FilterCategory.GLOW_DREAMY,
            description = "Soft green tint, dreamy bloom (0.4f), highlight roll-off, soft focus effect.",
            parameters = AdjustmentParameters(
                tint = -0.18f, bloom = 0.40f, glow = 0.30f, highlights = -0.15f,
                contrast = -0.10f, shadows = 0.12f
            )
        ),
        FilterPreset(
            id = 55,
            name = "Emerald Forest Mist",
            category = FilterCategory.CREATIVE_EXPERIMENTAL,
            description = "Deep moody forest greens, atmospheric haze/diffusion, cool-toned shadows with warm highlights.",
            parameters = AdjustmentParameters(
                tint = -0.25f, temperature = -0.10f, bloom = 0.35f, glow = 0.25f,
                shadows = -0.10f, highlights = 0.15f, contrast = 0.18f
            )
        ),
        FilterPreset(
            id = 56,
            name = "Sunflower Amber Motion",
            category = FilterCategory.WARM_GOLDEN,
            description = "Soft motion glow, rich golden yellow shift, warm highlight halation.",
            parameters = AdjustmentParameters(
                temperature = 0.42f, vibrance = 0.25f, glow = 0.35f, halation = 0.25f,
                exposure = 0.08f, saturation = 0.20f
            )
        ),
        FilterPreset(
            id = 57,
            name = "Golden Diner Window",
            category = FilterCategory.CINEMATIC,
            description = "High contrast split-tone (teal window haze vs warm orange interior), atmospheric light leak.",
            parameters = AdjustmentParameters(
                contrast = 0.30f, temperature = 0.25f, tint = -0.10f, lightLeak = 0.30f,
                shadows = -0.15f, highlights = 0.20f, bloom = 0.20f
            )
        ),
        FilterPreset(
            id = 58,
            name = "Filmic Retro Poster",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Faded vintage sepia-brown tint, coarse grain (0.4f), low contrast lifted blacks.",
            parameters = AdjustmentParameters(
                contrast = -0.18f, temperature = 0.30f, tint = 0.15f, grain = 0.40f,
                blacks = 0.20f, fade = 0.25f, saturation = -0.20f
            )
        ),
        FilterPreset(
            id = 59,
            name = "Sunbeam Ray",
            category = FilterCategory.WARM_GOLDEN,
            description = "Backlit sun flare effect, silhouetted contrast enhancement, warm halation spread.",
            parameters = AdjustmentParameters(
                contrast = 0.32f, temperature = 0.38f, lightLeak = 0.35f, halation = 0.30f,
                glow = 0.20f, highlights = 0.25f
            )
        )
    )

    fun getFilterById(id: Int): FilterPreset? = filters.find { it.id == id }

    fun getFiltersByCategory(category: FilterCategory): List<FilterPreset> =
        filters.filter { it.category == category }
}
