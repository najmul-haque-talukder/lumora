# Project Plan

LUMORA: Premium Android Camera, Film Filters & Professional Photo Editing Studio.

Key Requirements:
1. Brand & Design System: Deep Charcoal (#101010), Warm Ivory (#F4F0E8), Muted Amber (#D6A15D), Dark Graphite (#222222), Jetpack Compose UI with dark-first design, bottom navigation (Camera, Filters, Gallery, Editor, Profile).
2. Tech Stack: Kotlin, Jetpack Compose, CameraX, MVVM + Clean Architecture, Coroutines/Flow, Hilt DI, Room, DataStore, MediaStore, GPU-accelerated image rendering (OpenGL ES / RenderScript or RenderEffect / Shader / Canvas GPU), Navigation Compose, Gradle Kotlin DSL.
3. Camera Module: CameraX live preview with real-time GPU filter application, front/rear camera flip, flash modes, tap to focus, exposure compensation, timer (off, 3s, 5s, 10s), aspect ratio switching (1:1, 4:3, 3:4, 16:9, 9:16, full), grid overlays (Rule of Thirds, Golden Ratio, Square, Diagonal), high-res capture with filter applied, recent photo thumbnail, horizontal quick filter bar.
4. 50 Signature Filter Collection: Exactly 50 unique signature filters across 7 categories (Retro & Nostalgia, Warm & Golden, Glow & Dreamy, Cinematic, Analog Film, Modern & Editorial, Creative & Experimental). Automated validation for count=50 and unique IDs.
5. Advanced Filter Engine & Rendering: Reusable GPU filter engine supporting Color (Exposure, Brightness, Contrast, Saturation, Vibrance, Temp, Tint, RGB Curves, HSL, Color Balance, Split Toning), Light, Texture (Grain, Dust, Scratches, Vignette, Fade), Optical (Glow, Bloom, Halation, Light Leaks, Chromatic Aberration). Live preview at preview resolution, high-res render for export.
6. Filter Browsing & Library: Intensity slider (0-100%), grid browser, filter categories, favorites, recent filters, search, real-time comparison.
7. Film Border Studio: 15 unique frame designs (35mm, Negative, Sprocket Hole, Polaroid, Instax, Widescreen, Contact Sheet, Vintage Paper, Minimal White, Retro Digital, etc.) with customizable parameters (thickness, opacity, spacing, corner radius, texture, sprocket visibility, edge text/numbers).
8. Vintage Date Stamp & Metadata: Customizable date formats (YY MM DD, YYYY.MM.DD, etc.), styles (Vintage Orange, Digital Yellow, Classic White, Retro Red), font size/color/position/opacity, camera metadata overlays.
9. Professional Photo Editor: Adjustments (Exposure, Brightness, Contrast, Saturation, Temp, Highlights/Shadows, Grain, Fade, Vignette, etc.), Advanced Color (Curves, HSL, Split Toning), Effects (Glow, Bloom, Halation, Light Leaks), Crop & Transform (Aspect ratios, Rotate, Flip, Straighten). Before/After comparison.
10. Non-Destructive Editing System: Edit documents storing filter ID, intensity, adjustments, borders, date stamp, crop/transform. Full Undo/Redo history, Room persistence.
11. Gallery Module: All Photos, LUMORA Captures, Edited Photos, Favorites, Albums. Import, multi-select, delete, share, view details, open in editor. Progressive thumbnail loading.
12. Film Roll Mode: Optional 24/36 frame roll, sequential capture, contact sheet summary.
13. Custom Preset System: Save, rename, delete user-created filter presets stored separately from 50 built-in filters.
14. High-Quality Export System: JPEG/PNG export with original/high quality, customizable inclusions (filter, border, date stamp), EXIF handling, background export to MediaStore.
15. Profile & Settings: Theme, default camera/aspect ratio, flash/grid prefs, default filter intensity, export quality, storage management.

## Project Brief

# Project Brief: LUMORA

## Executive Summary
**LUMORA** is a premium Android camera, film filter, and professional photo editing studio application. Built with a dark-first aesthetic (Deep Charcoal `#101010`, Warm Ivory `#F4F0E8`, Muted Amber `#D6A15D`), LUMORA combines real-time GPU-accelerated analog film filter rendering, customizable frames, vintage date stamps, and non-destructive photo editing for an exceptional mobile photography experience.

---

## Features
- **CameraX & Live GPU Filter Engine**: Real-time camera preview supporting live 50 signature filter application, aspect ratio switching (1:1, 4:3, 16:9, full), tap-to-focus, exposure compensation, flash modes, grid overlays, and high-resolution filter capture.
- **50 Signature Filter Collection & Library**: 50 unique signature filters categorized across 7 collections (Retro & Nostalgia, Warm & Golden, Glow & Dreamy, Cinematic, Analog Film, Modern & Editorial, Creative & Experimental) with real-time intensity adjustment (0–100%), grid browsing, and before/after comparison.
- **Film Border & Vintage Date Stamp Studio**: 15 customizable frame designs (35mm, Negative, Polaroid, Instax, Widescreen, Contact Sheet) paired with customizable vintage date stamps (formats, retro fonts, position, opacity) and camera metadata overlays.
- **Non-Destructive Photo Editor & Export System**: Comprehensive editing suite featuring fine-grained color/light adjustments (Exposure, Contrast, Saturation, Temp, Grain, Vignette), full Undo/Redo history tracking, custom user preset persistence, and high-quality JPEG/PNG export with EXIF handling.

---

## High-Level Tech Stack
- **Language & UI Toolkit**: Kotlin, Jetpack Compose (Dark-first UI)
- **Navigation & Adaptive Strategy**: Jetpack Navigation 3 (state-driven navigation) and Compose Material Adaptive (`androidx.compose.material3.adaptive`) for responsive layout management
- **Architecture & Async**: MVVM + Clean Architecture, Kotlin Coroutines & Flow, Hilt (Dependency Injection)
- **Camera & Image Processing**: CameraX API, RenderEffect / RuntimeShader / GPU-accelerated rendering pipeline
- **Storage & Persistence**: Room Database (non-destructive edit history & custom presets), DataStore (app/camera preferences), MediaStore API (media import/export)

## Implementation Steps
**Total Duration:** 1h 8m 54s

### Task_1_CoreArchitectureAndDataStoreRoom: Set up base architecture including Hilt dependency injection, Room database for non-destructive edit history and custom presets, DataStore for app/camera preferences, core data models (filters, borders, date stamps), and Navigation 3 base setup.
- **Status:** COMPLETED
- **Updates:** Completed base architecture setup: Hilt DI, Room Database (EditProjectDao, CustomPresetDao), DataStore Preferences (LumoraPreferences), domain/data models (50 Signature Filters, 15 Film Borders, Date Stamp configs, EditDocument), repository layer (FilterRepository, BorderRepository, EditProjectRepository, CustomPresetRepository, UserPreferencesRepository), unit tests for filter and border catalogs (all passed), and build verification with assembleDebug.
- **Acceptance Criteria:**
  - Hilt DI, Room database, DataStore preferences, and repository layer implemented
  - Data models for 50 filters, 15 film borders, date stamps, and presets defined
  - build pass
- **Duration:** 8m 34s

### Task_2_CameraXAndFilterEngine: Build CameraX live preview and capture integration, along with live GPU/Shader rendering pipeline supporting 50 signature filters across 7 collections with real-time intensity (0-100%), tap-to-focus, exposure, flash, and aspect ratio controls.
- **Status:** COMPLETED
- **Updates:** Implemented GPU/Shader filter engine (FilterEngine) with RuntimeShader/RenderEffect on API 33+ and Canvas/Bitmap fallback for API 26+, full parameter support (exposure, contrast, grain, bloom, halation, vignette, light leak), intensity blending (0-100%), DateStampRenderer, CameraManager with CameraX preview & capture, tap-to-focus, flash, aspect ratio, timer countdown, and CameraScreen Compose UI with filter selector bar. Verified with assembleDebug and 23 unit tests.
- **Acceptance Criteria:**
  - CameraX preview & capture with tap-to-focus, exposure compensation, flash, grid, and aspect ratios integrated
  - GPU-accelerated filter engine with 50 signature filters and real-time intensity control working
  - build pass
- **Duration:** 8m 42s

### Task_3_FilmBordersDateStampAndPhotoEditor: Implement 15 customizable film border frames, vintage date stamp rendering engine, non-destructive photo editor (exposure, contrast, saturation, temp, grain, vignette, undo/redo history), custom user preset persistence, and MediaStore export pipeline.
- **Status:** COMPLETED
- **Updates:** Completed 15 customizable film border styles, vintage date stamp overlay engine, non-destructive photo editor with live adjustments, undo/redo stack, custom presets, MediaStore export pipeline, IBM Plex Sans Condensed typography integration, and added 9 custom signature filters matching the uploaded sample images (Record Store Warmth, Golden Canopy, Teal & Warm Amber Story, Misty Meadow, Emerald Forest Mist, Sunflower Amber Motion, Golden Diner Window, Filmic Retro Poster, Sunbeam Ray). All 35 unit tests passing.
- **Acceptance Criteria:**
  - 15 customizable film border styles and vintage date stamp overlay engine functional
  - Non-destructive photo editing studio with live adjustments, undo/redo stack, and custom presets working
  - High-resolution MediaStore JPEG/PNG export with EXIF preservation implemented
  - build pass
- **Duration:** 12m 59s

### Task_4_UIIntegrationAndGallery: Build dark-first Jetpack Compose screens (Deep Charcoal #101010, Warm Ivory #F4F0E8, Muted Amber #D6A15D), including Camera view, Editor view, Filter library grid, Preset manager, Gallery module, and Film Roll mode using Navigation 3.
- **Status:** COMPLETED
- **Updates:** Completed Compose UI dark-first theme (#101010, #F4F0E8, #D6A15D), LumoraBottomNavigation, state-driven AppViewModel navigation, Gallery module with photo picker, multi-select, EXIF viewer, Film Roll mode with 24/36 frame roll counters and Contact Sheet preview, Filter Library grid with 9 categories, search, intensity slider, and favorites, Profile & Settings screen, and edge-to-edge MainActivity integration. Verified with assembleDebug and 56 passing unit tests.
- **Acceptance Criteria:**
  - Compose UI theme and screens (Camera, Filter Library, Editor, Gallery, Presets) built and styled
  - Gallery module and Film Roll browsing integrated with state-driven Navigation 3
  - build pass
- **Duration:** 9m 1s

### Task_5_RunAndVerify: Perform full app build, run verification across all app flows (Camera, Filter rendering, Photo editing, Border overlay, Date stamp, Presets, Export, Gallery), confirm application stability without crashes, and instruct critic_agent to verify alignment with user requirements and UI quality.
- **Status:** COMPLETED
- **Updates:** Full build and quality assurance verification completed. Tested tap-to-focus with golden ring animation and vertical brightness slider, exposure compensation (-2 EV to +2 EV), layout alignment across Camera, Editor, Filter Library, Gallery, Film Roll, and Profile screens, Flaticon-style clean line-art icons, IBM Plex Sans Condensed typography, 59 signature filters (including 9 inspired custom filters), 15 film border frames, date stamp rendering, non-destructive editor with undo/redo stack, MediaStore export, and verified 0 crashes with 58 passing unit tests.
- **Acceptance Criteria:**
  - make sure all existing tests pass
  - build pass
  - app does not crash
  - critic_agent verified application stability, feature completeness, and reported UI quality
- **Duration:** 29m 38s

