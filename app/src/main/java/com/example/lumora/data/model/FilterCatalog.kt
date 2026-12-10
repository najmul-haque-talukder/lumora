package com.example.lumora.data.model

object FilterCatalog {
    val filters: List<FilterPreset> = listOf(
        // CINEMATIC (1st priority - Teal filters at IDs 1 to 10)
        FilterPreset(
            id = 1,
            name = "Teal & Orange",
            category = FilterCategory.CINEMATIC,
            description = "Classic Hollywood blockbuster contrast curve, teal shadows and vibrant orange skin tones.",
            parameters = AdjustmentParameters(
                contrast = 0.35f, saturation = 0.20f, temperature = -0.12f, tint = -0.18f,
                highlights = 0.22f, shadows = -0.22f, blacks = -0.10f, vignette = 0.25f
            )
        ),
        FilterPreset(
            id = 2,
            name = "Teal & Warm Amber Story",
            category = FilterCategory.CINEMATIC,
            description = "Film-inspired color grading with teal shadows, warm golden skin tones, subtle halation.",
            parameters = AdjustmentParameters(
                temperature = 0.15f, tint = -0.15f, contrast = 0.20f, saturation = 0.15f,
                halation = 0.18f, vignette = 0.15f
            )
        ),
        FilterPreset(
            id = 3,
            name = "Cyberpunk Teal",
            category = FilterCategory.CINEMATIC,
            description = "Vibrant neon contrast with electric cyan shadows, hot orange highlights, and dark shadows.",
            parameters = AdjustmentParameters(
                contrast = 0.40f, saturation = 0.45f, vibrance = 0.35f, temperature = -0.22f,
                tint = 0.28f, blacks = -0.20f, glow = 0.25f, chromaticAberration = 0.18f, vignette = 0.25f
            )
        ),
        FilterPreset(
            id = 4,
            name = "Teal & Sunset Gold",
            category = FilterCategory.CINEMATIC,
            description = "High contrast teal split-tone with brilliant golden sunset highlights and rich atmospheric glow.",
            parameters = AdjustmentParameters(
                contrast = 0.35f, saturation = 0.25f, temperature = -0.10f, tint = -0.15f,
                highlights = 0.25f, shadows = -0.22f, glow = 0.18f, vignette = 0.20f
            )
        ),
        FilterPreset(
            id = 5,
            name = "Hollywood Teal",
            category = FilterCategory.CINEMATIC,
            description = "Rich blockbuster 35mm Hollywood look with golden highlights and moody dark blue-green shadows.",
            parameters = AdjustmentParameters(
                exposure = -0.02f, contrast = 0.32f, saturation = 0.15f, temperature = -0.18f,
                tint = -0.10f, highlights = 0.22f, shadows = -0.20f, glow = 0.15f, halation = 0.20f, vignette = 0.22f
            )
        ),
        FilterPreset(
            id = 6,
            name = "Moody Green",
            category = FilterCategory.CINEMATIC,
            description = "Deep cinematic moody green shadows, muted warm midtones, high contrast.",
            parameters = AdjustmentParameters(
                contrast = 0.30f, saturation = -0.10f, temperature = -0.15f, tint = -0.25f,
                highlights = 0.15f, shadows = -0.25f, blacks = -0.15f, vignette = 0.28f
            )
        ),
        FilterPreset(
            id = 7,
            name = "Midnight Blue",
            category = FilterCategory.CINEMATIC,
            description = "Cool midnight blue shadow tones paired with warm tungsten highlight glow.",
            parameters = AdjustmentParameters(
                exposure = -0.06f, contrast = 0.38f, saturation = 0.18f, temperature = -0.32f,
                tint = -0.08f, highlights = 0.25f, shadows = -0.30f, blacks = -0.18f, glow = 0.18f, vignette = 0.30f
            )
        ),
        FilterPreset(
            id = 8,
            name = "Film Noir",
            category = FilterCategory.CINEMATIC,
            description = "Dramatic high-contrast black and white with crushed blacks and bright highlights.",
            parameters = AdjustmentParameters(
                contrast = 0.45f, saturation = -1.0f, highlights = 0.30f, shadows = -0.35f,
                blacks = -0.25f, grain = 0.20f, vignette = 0.32f
            )
        ),
        FilterPreset(
            id = 9,
            name = "Blue Hour",
            category = FilterCategory.CINEMATIC,
            description = "Cool cyan-blue twilight shadows with glowing tungsten gold highlights and subtle haze.",
            parameters = AdjustmentParameters(
                exposure = -0.05f, contrast = 0.30f, saturation = 0.15f, temperature = -0.35f,
                tint = -0.10f, highlights = 0.20f, shadows = -0.25f, glow = 0.15f, vignette = 0.25f
            )
        ),
        FilterPreset(
            id = 10,
            name = "Blockbuster 35mm",
            category = FilterCategory.CINEMATIC,
            description = "Rich cinematic density, deep shadows, subtle halation, and filmic curve.",
            parameters = AdjustmentParameters(
                exposure = -0.04f, contrast = 0.28f, saturation = 0.12f, temperature = 0.08f,
                tint = -0.05f, shadows = -0.18f, halation = 0.25f, grain = 0.15f, vignette = 0.25f
            )
        ),
        FilterPreset(
            id = 11,
            name = "Golden Diner Window",
            category = FilterCategory.CINEMATIC,
            description = "High contrast split-tone (teal window haze vs warm orange interior), atmospheric light leak.",
            parameters = AdjustmentParameters(
                contrast = 0.30f, temperature = 0.25f, tint = -0.10f, lightLeak = 0.30f,
                shadows = -0.15f, highlights = 0.20f, bloom = 0.20f
            )
        ),
        FilterPreset(
            id = 12,
            name = "Dune Spice",
            category = FilterCategory.CINEMATIC,
            description = "Desert Amber & Cyan Sky split-tone inspired by epic desert cinema with intense warm highlights and deep cyan shadows.",
            parameters = AdjustmentParameters(
                exposure = 0.05f, contrast = 0.35f, temperature = 0.38f, tint = -0.22f,
                highlights = 0.25f, shadows = -0.20f, bloom = 0.20f, halation = 0.30f,
                anamorphicFlare = 0.25f, vignette = 0.20f
            )
        ),
        FilterPreset(
            id = 13,
            name = "Blade Runner 2049",
            category = FilterCategory.CINEMATIC,
            description = "Neon Magenta & Industrial Amber sci-fi mood with moody glowing atmospheric haze and horizontal streak flare.",
            parameters = AdjustmentParameters(
                contrast = 0.42f, saturation = 0.35f, vibrance = 0.30f, temperature = 0.18f,
                tint = 0.35f, blacks = -0.15f, glow = 0.30f, chromaticAberration = 0.22f,
                anamorphicFlare = 0.45f, vignette = 0.28f
            )
        ),
        FilterPreset(
            id = 14,
            name = "Matrix Code",
            category = FilterCategory.CINEMATIC,
            description = "Deep Emerald & Lifted Charcoal green-tinted digital noir aesthetics with high contrast density.",
            parameters = AdjustmentParameters(
                exposure = -0.05f, contrast = 0.38f, saturation = -0.15f, temperature = -0.25f,
                tint = -0.45f, shadows = -0.25f, blacks = 0.12f, fade = 0.10f,
                anamorphicFlare = 0.20f, vignette = 0.32f
            )
        ),
        FilterPreset(
            id = 15,
            name = "Oppenheimer 70mm",
            category = FilterCategory.CINEMATIC,
            description = "High Contrast Monochrome 70mm Film preset with rich silver highlights, crushed darks, and IMAX grain.",
            parameters = AdjustmentParameters(
                exposure = -0.02f, contrast = 0.52f, saturation = -1.0f, highlights = 0.32f,
                shadows = -0.35f, blacks = -0.20f, grain = 0.35f, vignette = 0.25f
            )
        ),
        FilterPreset(
            id = 16,
            name = "Interstellar Gold",
            category = FilterCategory.CINEMATIC,
            description = "Warm Cosmic Glow & Deep Space Contrast with golden highlight bloom and anamorphic streak flares.",
            parameters = AdjustmentParameters(
                exposure = 0.04f, contrast = 0.36f, saturation = 0.18f, temperature = 0.32f,
                tint = 0.05f, highlights = 0.25f, shadows = -0.22f, glow = 0.28f, bloom = 0.35f,
                anamorphicFlare = 0.40f, vignette = 0.24f
            )
        ),
        FilterPreset(
            id = 17,
            name = "La La Land Vintage",
            category = FilterCategory.CINEMATIC,
            description = "Pastel Sunset Hollywood Magenta color grade with dreamlike soft bloom and vintage warmth.",
            parameters = AdjustmentParameters(
                exposure = 0.06f, contrast = 0.15f, saturation = 0.28f, temperature = 0.15f,
                tint = 0.25f, highlights = 0.18f, softFocus = 0.20f, bloom = 0.30f,
                halation = 0.22f, vignette = 0.15f
            )
        ),

        // GLOW & DREAMY (2nd priority)
        FilterPreset(
            id = 18,
            name = "Angel Glow",
            category = FilterCategory.GLOW_DREAMY,
            description = "Pure ethereal white-pink soft bloom with luminous highlights, halation, and warm ivory tones.",
            parameters = AdjustmentParameters(
                exposure = 0.08f, contrast = -0.08f, saturation = 0.08f, temperature = 0.10f,
                tint = 0.12f, highlights = 0.15f, blacks = 0.08f, glow = 0.45f, bloom = 0.65f,
                halation = 0.50f, softFocus = 0.30f
            )
        ),
        FilterPreset(
            id = 19,
            name = "Dreamy Haze",
            category = FilterCategory.GLOW_DREAMY,
            description = "Soft morning dew haze with cool blue-green diffusion and misty highlight bloom.",
            parameters = AdjustmentParameters(
                brightness = 0.08f, contrast = -0.18f, saturation = -0.12f, temperature = -0.20f,
                tint = -0.10f, shadows = 0.25f, glow = 0.38f, bloom = 0.50f, softFocus = 0.35f
            )
        ),
        FilterPreset(
            id = 20,
            name = "Golden Hour Glow",
            category = FilterCategory.GLOW_DREAMY,
            description = "Rich warm golden hour bloom with amber light leak, glowing warmth, and sunlit atmosphere.",
            parameters = AdjustmentParameters(
                exposure = 0.06f, contrast = 0.08f, saturation = 0.20f, vibrance = 0.22f,
                temperature = 0.36f, tint = 0.06f, highlights = 0.18f, glow = 0.40f, bloom = 0.60f,
                halation = 0.35f, lightLeak = 0.45f
            )
        ),
        FilterPreset(
            id = 21,
            name = "Pearl Velvet",
            category = FilterCategory.GLOW_DREAMY,
            description = "Soft velvet glow with pearl white diffusion, reduced contrast, and gentle fade.",
            parameters = AdjustmentParameters(
                contrast = -0.12f, saturation = -0.08f, vibrance = 0.10f, temperature = 0.04f,
                highlights = 0.10f, shadows = 0.18f, fade = 0.15f, glow = 0.35f, bloom = 0.55f, softFocus = 0.40f
            )
        ),
        FilterPreset(
            id = 22,
            name = "Ethereal Fairytale",
            category = FilterCategory.GLOW_DREAMY,
            description = "Soft focus diffusion, glowing fairytale highlights, and balanced cyan-gold atmospheric tones.",
            parameters = AdjustmentParameters(
                contrast = -0.15f, saturation = -0.05f, temperature = 0.05f, tint = -0.08f,
                shadows = 0.25f, glow = 0.42f, bloom = 0.52f, halation = 0.40f, softFocus = 0.45f
            )
        ),
        FilterPreset(
            id = 23,
            name = "Romantic Candlelight",
            category = FilterCategory.GLOW_DREAMY,
            description = "Warm cozy candlelight glow with rich golden light leak, amber warmth, and soft bloom.",
            parameters = AdjustmentParameters(
                exposure = 0.04f, contrast = 0.06f, saturation = 0.18f, temperature = 0.44f,
                tint = 0.08f, highlights = 0.15f, glow = 0.45f, bloom = 0.55f, halation = 0.38f, lightLeak = 0.40f
            )
        ),
        FilterPreset(
            id = 24,
            name = "Dreamy Pastel Haze",
            category = FilterCategory.GLOW_DREAMY,
            description = "Soft pastel pink/violet haze with lifted blacks, gentle light leak, and airy vibrance.",
            parameters = AdjustmentParameters(
                contrast = -0.18f, saturation = -0.05f, vibrance = 0.20f, temperature = 0.08f,
                tint = 0.18f, shadows = 0.20f, blacks = 0.12f, fade = 0.22f, glow = 0.35f,
                bloom = 0.58f, halation = 0.32f, lightLeak = 0.35f, softFocus = 0.35f
            )
        ),
        FilterPreset(
            id = 25,
            name = "Aesthetic Film Bloom",
            category = FilterCategory.GLOW_DREAMY,
            description = "Nostalgic 70s cinema bloom with warm orange-teal halation and subtle analog grain.",
            parameters = AdjustmentParameters(
                contrast = 0.10f, saturation = 0.12f, temperature = 0.18f, tint = -0.12f,
                highlights = 0.12f, grain = 0.25f, glow = 0.35f, bloom = 0.58f, halation = 0.48f, vignette = 0.15f
            )
        ),
        FilterPreset(
            id = 26,
            name = "Vintage Romance Glow",
            category = FilterCategory.GLOW_DREAMY,
            description = "Warm vintage blush glow with subtle vibrance, soft highlight roll-off, and silky diffusion.",
            parameters = AdjustmentParameters(
                brightness = 0.05f, contrast = -0.08f, saturation = 0.10f, vibrance = 0.15f,
                temperature = 0.16f, tint = 0.12f, highlights = 0.12f, shadows = 0.10f,
                glow = 0.38f, bloom = 0.50f, halation = 0.32f, softFocus = 0.30f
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

        // RETRO & NOSTALGIA
        FilterPreset(
            id = 27,
            name = "Kodachrome 64",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Warm, vivid reds and classic 1970s slide film look.",
            parameters = AdjustmentParameters(
                exposure = 0.05f, contrast = 0.15f, saturation = 0.10f, vibrance = 0.15f,
                temperature = 0.20f, tint = 0.05f, highlights = -0.10f, shadows = 0.05f,
                fade = 0.08f, vignette = 0.15f
            )
        ),
        FilterPreset(
            id = 28,
            name = "Super 8 Retro",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Soft retro grain, faded blacks, warm highlights reminiscent of 8mm home movies.",
            parameters = AdjustmentParameters(
                contrast = -0.05f, saturation = -0.10f, temperature = 0.25f, tint = 0.10f,
                shadows = 0.15f, grain = 0.45f, fade = 0.20f, vignette = 0.25f, lightLeak = 0.15f
            )
        ),
        FilterPreset(
            id = 29,
            name = "Polaroid 600",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Instant film aesthetic with elevated shadows, soft magenta tint, and organic fade.",
            parameters = AdjustmentParameters(
                exposure = 0.08f, contrast = -0.10f, saturation = -0.05f, temperature = 0.10f,
                tint = 0.15f, shadows = 0.20f, fade = 0.25f, vignette = 0.10f, grain = 0.30f
            )
        ),
        FilterPreset(
            id = 30,
            name = "1998 Flashback",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Authentic 90s disposable camera snapshot with vivid warm flash highlights and retro grain.",
            parameters = AdjustmentParameters(
                brightness = 0.08f, contrast = 0.18f, saturation = 0.20f, temperature = 0.15f,
                tint = 0.08f, grain = 0.38f, chromaticAberration = 0.15f, vignette = 0.18f
            )
        ),
        FilterPreset(
            id = 31,
            name = "Disposable 90s",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Flash snapshot style with high saturation, slight chromatic aberration, and grain.",
            parameters = AdjustmentParameters(
                brightness = 0.10f, contrast = 0.20f, saturation = 0.25f, temperature = 0.12f,
                highlights = 0.15f, grain = 0.35f, chromaticAberration = 0.20f, vignette = 0.15f
            )
        ),
        FilterPreset(
            id = 32,
            name = "Vintage Summer",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Sun-drenched vintage summer warmth, golden haze, and faded soft shadows.",
            parameters = AdjustmentParameters(
                exposure = 0.06f, contrast = 0.05f, saturation = 0.15f, temperature = 0.32f,
                tint = 0.05f, shadows = 0.12f, fade = 0.15f, lightLeak = 0.20f
            )
        ),
        FilterPreset(
            id = 33,
            name = "80s Synthwave",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Vibrant retro vibes with deep shadows, neon magenta tint, and punchy contrast.",
            parameters = AdjustmentParameters(
                contrast = 0.25f, saturation = 0.30f, vibrance = 0.25f, temperature = -0.15f,
                tint = 0.35f, blacks = -0.15f, vignette = 0.20f
            )
        ),
        FilterPreset(
            id = 34,
            name = "Warm Sepia",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Timeless monochromatic sepia tone with soft contrast and paper warmth.",
            parameters = AdjustmentParameters(
                saturation = -0.85f, temperature = 0.45f, tint = 0.20f, contrast = 0.05f,
                fade = 0.15f, grain = 0.25f, vignette = 0.20f
            )
        ),
        FilterPreset(
            id = 35,
            name = "Sepia Story",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Deep vintage brown sepia story tone with rich paper contrast and antique vignette.",
            parameters = AdjustmentParameters(
                saturation = -0.90f, temperature = 0.50f, tint = 0.25f, contrast = 0.12f,
                shadows = -0.10f, fade = 0.20f, grain = 0.30f, vignette = 0.28f
            )
        ),
        FilterPreset(
            id = 36,
            name = "Dusty Memories",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Muted memory archive look with dusty warm tint, faded blacks, and soft vintage grain.",
            parameters = AdjustmentParameters(
                contrast = -0.15f, saturation = -0.25f, temperature = 0.28f, tint = 0.12f,
                shadows = 0.20f, fade = 0.30f, grain = 0.35f, vignette = 0.15f
            )
        ),
        FilterPreset(
            id = 37,
            name = "Old Paper Print",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Aged matte print style with heavy fade, warm cream highlights, and soft contrast.",
            parameters = AdjustmentParameters(
                contrast = -0.20f, saturation = -0.30f, temperature = 0.30f, tint = 0.10f,
                highlights = -0.15f, shadows = 0.25f, fade = 0.35f
            )
        ),
        FilterPreset(
            id = 38,
            name = "VCR Glitch Film",
            category = FilterCategory.RETRO_NOSTALGIA,
            description = "Analog magnetic video noise effect with chromatic aberration and cool blue tint.",
            parameters = AdjustmentParameters(
                contrast = 0.10f, saturation = -0.15f, temperature = -0.20f, tint = -0.10f,
                grain = 0.50f, chromaticAberration = 0.35f, lightLeak = 0.10f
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

        // WARM & GOLDEN
        FilterPreset(
            id = 39,
            name = "Golden Hour 70s",
            category = FilterCategory.WARM_GOLDEN,
            description = "Intense golden warmth, boosted highlights, and rich amber midtones.",
            parameters = AdjustmentParameters(
                exposure = 0.05f, contrast = 0.10f, saturation = 0.20f, temperature = 0.40f,
                tint = 0.08f, highlights = 0.10f, shadows = 0.05f, glow = 0.15f
            )
        ),
        FilterPreset(
            id = 40,
            name = "Tuscan Sun",
            category = FilterCategory.WARM_GOLDEN,
            description = "Earthy warm tones, vibrant yellows, soft contrast, and radiant warmth.",
            parameters = AdjustmentParameters(
                brightness = 0.05f, contrast = 0.08f, saturation = 0.18f, vibrance = 0.20f,
                temperature = 0.35f, tint = -0.05f, highlights = -0.05f, shadows = 0.10f
            )
        ),
        FilterPreset(
            id = 41,
            name = "Honey Amber",
            category = FilterCategory.WARM_GOLDEN,
            description = "Smooth honey-tinted warmth with soft highlights and deep, cozy shadows.",
            parameters = AdjustmentParameters(
                contrast = 0.05f, saturation = 0.12f, temperature = 0.30f, tint = 0.12f,
                shadows = -0.05f, fade = 0.10f, glow = 0.10f, vignette = 0.10f
            )
        ),
        FilterPreset(
            id = 42,
            name = "Sunset Flare",
            category = FilterCategory.WARM_GOLDEN,
            description = "High vibrance, glowing highlights, warm orange tint, and subtle light leak.",
            parameters = AdjustmentParameters(
                exposure = 0.10f, saturation = 0.25f, vibrance = 0.30f, temperature = 0.45f,
                highlights = 0.20f, glow = 0.25f, lightLeak = 0.25f, bloom = 0.15f
            )
        ),
        FilterPreset(
            id = 43,
            name = "Sahara Dunes",
            category = FilterCategory.WARM_GOLDEN,
            description = "Warm desert aesthetic with lifted shadows, high temperature, and dry contrast.",
            parameters = AdjustmentParameters(
                contrast = 0.15f, saturation = -0.10f, vibrance = 0.10f, temperature = 0.38f,
                highlights = -0.10f, shadows = 0.15f, fade = 0.12f
            )
        ),
        FilterPreset(
            id = 44,
            name = "Sunflower Amber Motion",
            category = FilterCategory.WARM_GOLDEN,
            description = "Soft motion glow, rich golden yellow shift, warm highlight halation.",
            parameters = AdjustmentParameters(
                temperature = 0.42f, vibrance = 0.25f, glow = 0.35f, halation = 0.25f,
                exposure = 0.08f, saturation = 0.20f
            )
        ),
        FilterPreset(
            id = 45,
            name = "Sunbeam Ray",
            category = FilterCategory.WARM_GOLDEN,
            description = "Backlit sun flare effect, silhouetted contrast enhancement, warm halation spread.",
            parameters = AdjustmentParameters(
                contrast = 0.32f, temperature = 0.38f, lightLeak = 0.35f, halation = 0.30f,
                glow = 0.20f, highlights = 0.25f
            )
        ),
        FilterPreset(
            id = 51,
            name = "Record Store Warmth",
            category = FilterCategory.WARM_GOLDEN,
            description = "Warm tungsten amber tint, high highlight bloom (0.35f), lifted blacks.",
            parameters = AdjustmentParameters(
                temperature = 0.35f, tint = 0.10f, bloom = 0.35f,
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

        // ANALOG FILM
        FilterPreset(
            id = 46,
            name = "Portra 400",
            category = FilterCategory.ANALOG_FILM,
            description = "Renowned portrait film stock with warm, natural skin tones and gentle latitude.",
            parameters = AdjustmentParameters(
                exposure = 0.04f, contrast = 0.05f, saturation = 0.08f, vibrance = 0.12f,
                temperature = 0.15f, tint = 0.05f, highlights = -0.10f, shadows = 0.08f
            )
        ),
        FilterPreset(
            id = 47,
            name = "Classic Chrome",
            category = FilterCategory.ANALOG_FILM,
            description = "Muted color palette with deep shadow contrast inspired by classic documentary film.",
            parameters = AdjustmentParameters(
                contrast = 0.22f, saturation = -0.22f, temperature = -0.05f, tint = -0.05f,
                shadows = -0.12f, blacks = -0.08f, vignette = 0.12f
            )
        ),
        FilterPreset(
            id = 48,
            name = "Gold 200",
            category = FilterCategory.ANALOG_FILM,
            description = "Classic consumer color negative film with iconic golden warmth and rich red tones.",
            parameters = AdjustmentParameters(
                exposure = 0.05f, contrast = 0.12f, saturation = 0.18f, temperature = 0.25f,
                tint = 0.05f, highlights = -0.08f, shadows = 0.08f, grain = 0.20f
            )
        ),
        FilterPreset(
            id = 49,
            name = "Tri-X 400 B&W",
            category = FilterCategory.ANALOG_FILM,
            description = "Iconic high-contrast black and white film grain with rich micro-details.",
            parameters = AdjustmentParameters(
                contrast = 0.32f, saturation = -1.0f, highlights = 0.15f, shadows = -0.18f,
                grain = 0.45f, vignette = 0.15f
            )
        ),
        FilterPreset(
            id = 50,
            name = "Fuji Pro 400H",
            category = FilterCategory.ANALOG_FILM,
            description = "Soft pastel cyan and green shadows with smooth skin tones and luminous highlights.",
            parameters = AdjustmentParameters(
                exposure = 0.06f, contrast = -0.04f, saturation = 0.05f, temperature = -0.08f,
                tint = -0.12f, highlights = -0.08f, shadows = 0.12f
            )
        ),
        FilterPreset(
            id = 53,
            name = "Agfa Vista 200",
            category = FilterCategory.ANALOG_FILM,
            description = "Vivid, punchy analog color film look with rich blues and warm reds.",
            parameters = AdjustmentParameters(
                contrast = 0.18f, saturation = 0.25f, vibrance = 0.20f, temperature = 0.10f,
                tint = 0.05f, vignette = 0.12f
            )
        ),
        FilterPreset(
            id = 55,
            name = "Ektar 100",
            category = FilterCategory.ANALOG_FILM,
            description = "Ultra-vivid color saturation and crisp high-definition film aesthetic.",
            parameters = AdjustmentParameters(
                contrast = 0.22f, saturation = 0.35f, vibrance = 0.30f, temperature = 0.05f,
                highlights = 0.10f, shadows = -0.08f
            )
        ),
        FilterPreset(
            id = 56,
            name = "Ilford HP5",
            category = FilterCategory.ANALOG_FILM,
            description = "Smooth medium-contrast B&W film stock with rich shadow details.",
            parameters = AdjustmentParameters(
                contrast = 0.15f, saturation = -1.0f, highlights = -0.05f, shadows = 0.10f,
                vignette = 0.10f
            )
        ),
        FilterPreset(
            id = 57,
            name = "CineStill 800T",
            category = FilterCategory.ANALOG_FILM,
            description = "Tungsten-balanced color film with signature red halation around bright highlights.",
            parameters = AdjustmentParameters(
                exposure = 0.02f, contrast = 0.20f, saturation = 0.15f, temperature = -0.30f,
                tint = -0.10f, highlights = 0.20f, halation = 0.40f
            )
        ),

        // MODERN EDITORIAL
        FilterPreset(
            id = 59,
            name = "Vogue Minimal",
            category = FilterCategory.MODERN_EDITORIAL,
            description = "Clean high-end fashion magazine look with neutral whites and crisp contrast.",
            parameters = AdjustmentParameters(
                exposure = 0.05f, contrast = 0.18f, saturation = -0.10f, vibrance = 0.05f,
                highlights = 0.12f, whites = 0.10f, blacks = -0.08f
            )
        ),
        FilterPreset(
            id = 60,
            name = "High Contrast Urban",
            category = FilterCategory.MODERN_EDITORIAL,
            description = "Sharp urban architectural aesthetic with punchy contrast and deep blacks.",
            parameters = AdjustmentParameters(
                contrast = 0.35f, saturation = 0.10f, highlights = 0.18f, shadows = -0.22f,
                blacks = -0.15f, vignette = 0.15f
            )
        ),
        FilterPreset(
            id = 61,
            name = "Clean Studio",
            category = FilterCategory.MODERN_EDITORIAL,
            description = "Pure neutral color rendition with soft shadow fill and immaculate highlights.",
            parameters = AdjustmentParameters(
                brightness = 0.05f, contrast = 0.05f, saturation = 0.02f, vibrance = 0.05f,
                highlights = -0.05f, shadows = 0.08f
            )
        ),
        FilterPreset(
            id = 62,
            name = "Muted Tones",
            category = FilterCategory.MODERN_EDITORIAL,
            description = "Sophisticated muted palette with desaturated secondary colors and matte finish.",
            parameters = AdjustmentParameters(
                contrast = -0.08f, saturation = -0.35f, vibrance = -0.20f, temperature = 0.05f,
                shadows = 0.10f, fade = 0.15f
            )
        ),

        // CREATIVE & EXPERIMENTAL
        FilterPreset(
            id = 63,
            name = "Infrared Dream",
            category = FilterCategory.CREATIVE_EXPERIMENTAL,
            description = "Surreal foliage color shift turning greens into vivid crimson and magenta.",
            parameters = AdjustmentParameters(
                contrast = 0.20f, saturation = 0.45f, temperature = 0.35f, tint = 0.45f,
                highlights = 0.15f, glow = 0.15f, bloom = 0.15f
            )
        ),
        FilterPreset(
            id = 64,
            name = "Chroma Prism",
            category = FilterCategory.CREATIVE_EXPERIMENTAL,
            description = "Artistic light dispersion with chromatic aberration and rainbow leaks.",
            parameters = AdjustmentParameters(
                exposure = 0.05f, contrast = 0.10f, saturation = 0.20f, vibrance = 0.25f,
                chromaticAberration = 0.45f, lightLeak = 0.30f, bloom = 0.20f
            )
        ),
        FilterPreset(
            id = 65,
            name = "Emerald Forest Mist",
            category = FilterCategory.CREATIVE_EXPERIMENTAL,
            description = "Deep moody forest greens, atmospheric haze/diffusion, cool-toned shadows with warm highlights.",
            parameters = AdjustmentParameters(
                tint = -0.25f, temperature = -0.10f, bloom = 0.35f, glow = 0.25f,
                shadows = -0.10f, highlights = 0.15f, contrast = 0.18f
            )
        )
    )

    fun getFilterById(id: Int): FilterPreset? = filters.find { it.id == id }

    fun getFiltersByCategory(category: FilterCategory): List<FilterPreset> =
        filters.filter { it.category == category }
}
