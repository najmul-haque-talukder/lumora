package com.example.lumora.core.filter

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import com.example.lumora.data.model.AdjustmentParameters
import com.example.lumora.data.model.FilterCatalog
import com.example.lumora.data.model.FilterPreset
import java.util.Random
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

@Singleton
class FilterEngine @Inject constructor() {

    private val colorFilterCache = ConcurrentHashMap<String, ColorMatrixColorFilter>()

    init {
        precompileCatalogFilters()
    }

    /**
     * Pre-compiles and caches ColorMatrixColorFilter instances for all signature catalog filters
     * to eliminate runtime allocation latency during live preview and filtering.
     */
    fun precompileCatalogFilters() {
        try {
            FilterCatalog.filters.forEach { preset ->
                getColorMatrixColorFilter(preset.parameters, 1.0f)
            }
        } catch (e: Exception) {
            // Safe fallback during testing
        }
    }

    private fun buildCacheKey(params: AdjustmentParameters, intensity: Float): String {
        val roundedIntensity = (intensity * 100).toInt() / 100f
        return "${params.hashCode()}_$roundedIntensity"
    }

    /**
     * Retrieves a pre-compiled or cached ColorMatrixColorFilter instance for given parameters and intensity.
     */
    fun getColorMatrixColorFilter(params: AdjustmentParameters, intensity: Float = 1.0f): ColorMatrixColorFilter {
        val effIntensity = intensity.coerceIn(0f, 1f)
        val key = buildCacheKey(params, effIntensity)
        return colorFilterCache.getOrPut(key) {
            val blendedParams = calculateBlendedParameters(params, effIntensity)
            ColorMatrixColorFilter(createColorMatrix(blendedParams))
        }
    }

    /**
     * Convenience method to get cached ColorMatrixColorFilter for a FilterPreset.
     */
    fun getColorMatrixColorFilter(preset: FilterPreset, intensity: Float = 1.0f): ColorMatrixColorFilter {
        return getColorMatrixColorFilter(preset.parameters, intensity)
    }

    companion object {
        const val AGSL_SHADER_CODE = """
            uniform shader image;
            uniform float2 resolution;
            uniform float exposure;
            uniform float brightness;
            uniform float contrast;
            uniform float saturation;
            uniform float vibrance;
            uniform float temperature;
            uniform float tint;
            uniform float highlights;
            uniform float shadows;
            uniform float blacks;
            uniform float fade;
            uniform float grain;
            uniform float vignette;
            uniform float glow;
            uniform float bloom;
            uniform float halation;
            uniform float lightLeak;
            uniform float chromaticAberration;
            uniform float softFocus;
            uniform float anamorphicFlare;
            uniform float intensity;

            float rand(float2 co) {
                return fract(sin(dot(co, float2(12.9898, 78.233))) * 43758.5453);
            }

            half4 main(float2 fragCoord) {
                float2 uv = fragCoord / resolution;
                float effIntensity = clamp(intensity, 0.0, 1.0);
                
                half4 orig;
                if (chromaticAberration > 0.001 && effIntensity > 0.001) {
                    float caAmount = chromaticAberration * effIntensity * 0.015;
                    float2 offset = (uv - float2(0.5, 0.5)) * caAmount;
                    half4 rCol = image.eval(fragCoord + offset * resolution);
                    half4 gCol = image.eval(fragCoord);
                    half4 bCol = image.eval(fragCoord - offset * resolution);
                    orig = half4(rCol.r, gCol.g, bCol.b, gCol.a);
                } else {
                    orig = image.eval(fragCoord);
                }

                if (effIntensity <= 0.0) {
                    return orig;
                }

                half3 c = orig.rgb;

                // Exposure
                float expMult = pow(2.0, exposure * effIntensity);
                c *= expMult;

                // Brightness
                c += brightness * effIntensity * 0.5;

                // Contrast
                c = (c - 0.5) * (1.0 + contrast * effIntensity) + 0.5;

                // Temperature & Tint
                c.r += temperature * effIntensity * 0.15;
                c.b -= temperature * effIntensity * 0.15;
                c.g -= tint * effIntensity * 0.15;
                c.r += tint * effIntensity * 0.08;
                c.b += tint * effIntensity * 0.08;

                // Saturation & Vibrance
                float luma = dot(c, half3(0.2126, 0.7152, 0.0722));
                c = mix(half3(luma), c, 1.0 + saturation * effIntensity);
                float maxC = max(c.r, max(c.g, c.b));
                float minC = min(c.r, min(c.g, c.b));
                float sat = maxC - minC;
                c = mix(half3(luma), c, 1.0 + vibrance * effIntensity * (1.0 - sat));

                // Highlights & Shadows
                float hWeight = smoothstep(0.5, 1.0, luma);
                float sWeight = 1.0 - smoothstep(0.0, 0.5, luma);
                c += highlights * effIntensity * hWeight * 0.3;
                c += shadows * effIntensity * sWeight * 0.3;

                // Lifted Blacks / Fade
                float bLift = blacks * effIntensity * 0.2;
                float fLift = fade * effIntensity * 0.25;
                c = max(c, half3(0.0));
                c = c * (1.0 - (bLift + fLift)) + (bLift + fLift);

                // Highlight Bloom & Atmospheric Glow
                float effBloom = max(bloom, glow);
                if (effBloom > 0.001) {
                    float hlBloomWeight = smoothstep(0.35, 0.90, luma);
                    half3 bloomColor = (c + half3(0.25, 0.20, 0.25)) * hlBloomWeight * effBloom * effIntensity * 0.75;
                    c += bloomColor;
                }

                // Halation (Warm Orange-Red Highlight Bleed)
                if (halation > 0.001) {
                    float halWeight = smoothstep(0.40, 0.95, luma);
                    half3 halColor = half3(1.0, 0.35, 0.12) * halWeight * halation * effIntensity * 0.60;
                    c += halColor;
                }

                // Soft Focus Diffusion Haze
                if (softFocus > 0.001) {
                    float sfVal = softFocus * effIntensity;
                    c = mix(c, c + half3(0.12, 0.10, 0.14), sfVal * 0.35);
                    c = mix(c, half3(luma * 0.9 + 0.1), sfVal * 0.12);
                }

                // Light Leak
                if (lightLeak > 0.001) {
                    float leakDist = smoothstep(0.2, 1.0, uv.x * 0.8 + (1.0 - uv.y) * 0.6);
                    half3 leakColor = half3(1.0, 0.55, 0.25) * lightLeak * effIntensity * leakDist * 0.65;
                    c += leakColor;
                }

                // Anamorphic Lens Flare (Horizontal Blue/Amber Streak Flare)
                if (anamorphicFlare > 0.001) {
                    float flareAmt = anamorphicFlare * effIntensity;
                    float flareVal = 0.0;
                    for (float i = -4.0; i <= 4.0; i += 1.0) {
                        if (i == 0.0) continue;
                        float2 sampleUV = uv + float2(i * 0.02 * flareAmt, 0.0);
                        half4 sCol = image.eval(sampleUV * resolution);
                        float sLuma = dot(sCol.rgb, half3(0.2126, 0.7152, 0.0722));
                        float sHl = smoothstep(0.60, 0.95, sLuma);
                        float falloff = 1.0 - abs(i) / 5.0;
                        flareVal += sHl * falloff;
                    }
                    flareVal *= 0.22 * flareAmt;
                    half3 streakColor = half3(0.25, 0.65, 1.0) * flareVal;
                    c += streakColor;
                }

                // Vignette
                if (vignette > 0.001) {
                    float dist = length(uv - float2(0.5, 0.5)) * 1.414;
                    float vig = 1.0 - smoothstep(0.4, 1.2, dist) * vignette * effIntensity;
                    c *= vig;
                }

                // Film Grain
                if (grain > 0.001) {
                    float n = (rand(fragCoord) - 0.5) * grain * effIntensity * 0.25;
                    c += n;
                }

                c = clamp(c, 0.0, 1.0);
                c = mix(orig.rgb, c, effIntensity);

                return half4(c, orig.a);
            }
        """
    }

    /**
     * Calculates blended parameter values based on filter intensity [0.0f .. 1.0f].
     */
    fun calculateBlendedParameters(params: AdjustmentParameters, intensity: Float): AdjustmentParameters {
        val clamped = intensity.coerceIn(0f, 1f)
        return AdjustmentParameters(
            exposure = (params.exposure * clamped).coerceIn(-4f, 4f),
            brightness = (params.brightness * clamped).coerceIn(-2f, 2f),
            contrast = (params.contrast * clamped).coerceIn(-2f, 2f),
            saturation = (params.saturation * clamped).coerceIn(-2f, 5f),
            vibrance = (params.vibrance * clamped).coerceIn(-2f, 5f),
            temperature = (params.temperature * clamped).coerceIn(-2f, 2f),
            tint = (params.tint * clamped).coerceIn(-2f, 2f),
            highlights = (params.highlights * clamped).coerceIn(-2f, 2f),
            shadows = (params.shadows * clamped).coerceIn(-2f, 2f),
            whites = (params.whites * clamped).coerceIn(-2f, 2f),
            blacks = (params.blacks * clamped).coerceIn(-2f, 2f),
            grain = (params.grain * clamped).coerceIn(0f, 2f),
            fade = (params.fade * clamped).coerceIn(0f, 2f),
            vignette = (params.vignette * clamped).coerceIn(0f, 2f),
            glow = (params.glow * clamped).coerceIn(0f, 2f),
            bloom = (params.bloom * clamped).coerceIn(0f, 2f),
            halation = (params.halation * clamped).coerceIn(0f, 2f),
            lightLeak = (params.lightLeak * clamped).coerceIn(0f, 2f),
            chromaticAberration = (params.chromaticAberration * clamped).coerceIn(0f, 2f),
            softFocus = (params.softFocus * clamped).coerceIn(0f, 2f),
            anamorphicFlare = (params.anamorphicFlare * clamped).coerceIn(0f, 2f),
            lutName = params.lutName
        )
    }

    /**
     * High-resolution full image processing for photo capture and export.
     */
    fun applyFilter(srcBitmap: Bitmap, preset: FilterPreset, intensity: Float = 1.0f): Bitmap {
        return applyAdjustments(srcBitmap, preset.parameters, intensity)
    }

    /**
     * Applies filter preset with additional manual glow intensity layered on top.
     */
    fun applyFilterWithGlow(
        srcBitmap: Bitmap,
        preset: FilterPreset,
        intensity: Float = 1.0f,
        glowIntensity: Float = 0.0f
    ): Bitmap {
        val filtered = applyFilter(srcBitmap, preset, intensity)
        return if (glowIntensity > 0.001f) {
            applyAdjustments(filtered, AdjustmentParameters(glow = glowIntensity), 1.0f)
        } else {
            filtered
        }
    }

    /**
     * Applies full set of adjustment parameters to a Bitmap.
     * Guarantees output bitmap has valid pixels with alpha = 255.
     */
    fun applyAdjustments(srcBitmap: Bitmap, params: AdjustmentParameters, intensity: Float = 1.0f): Bitmap {
        if (srcBitmap.isRecycled || srcBitmap.width <= 0 || srcBitmap.height <= 0) {
            return srcBitmap
        }

        val effIntensity = intensity.coerceIn(0f, 1f)
        if (effIntensity <= 0f) {
            val copy = srcBitmap.copy(Bitmap.Config.ARGB_8888, true)
            copy.setHasAlpha(true)
            ensureOpaqueAlpha(copy)
            return copy
        }

        val width = srcBitmap.width
        val height = srcBitmap.height
        val outputBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        outputBitmap.setHasAlpha(true)

        val blendedParams = calculateBlendedParameters(params, effIntensity)

        // Build ColorMatrix for color adjustments using pre-compiled cached filter
        val filteredBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        filteredBitmap.setHasAlpha(true)

        val filteredCanvas = Canvas(filteredBitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = getColorMatrixColorFilter(blendedParams, 1.0f)
        }
        filteredCanvas.drawBitmap(srcBitmap, 0f, 0f, paint)

        // Apply Vignette overlay on filtered canvas
        if (blendedParams.vignette > 0.001f) {
            val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                val radius = maxOf(max(width, height) * 0.75f, 1f)
                shader = RadialGradient(
                    width / 2f, height / 2f, radius,
                    intArrayOf(Color.TRANSPARENT, Color.BLACK),
                    floatArrayOf(0.4f, 1.0f),
                    Shader.TileMode.CLAMP
                )
                xfermode = PorterDuffXfermode(PorterDuff.Mode.MULTIPLY)
                alpha = (blendedParams.vignette * 220).toInt().coerceIn(0, 255)
            }
            filteredCanvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), vignettePaint)
        }

        // Apply Soft Focus Diffusion overlay
        if (blendedParams.softFocus > 0.001f) {
            val scale = max(1, max(width, height) / 120)
            val sw = max(1, width / scale)
            val sh = max(1, height / scale)
            val softBitmap = Bitmap.createScaledBitmap(filteredBitmap, sw, sh, true)
            val softPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                xfermode = PorterDuffXfermode(PorterDuff.Mode.LIGHTEN)
                alpha = (blendedParams.softFocus * 140).toInt().coerceIn(0, 255)
            }
            filteredCanvas.drawBitmap(softBitmap, null, android.graphics.Rect(0, 0, width, height), softPaint)
            softBitmap.recycle()
        }

        // Apply Highlight Bloom & Glow overlay
        val effBloom = max(blendedParams.bloom, blendedParams.glow)
        if (effBloom > 0.001f) {
            val scale = max(1, max(width, height) / 120)
            val bw = max(1, width / scale)
            val bh = max(1, height / scale)
            val bloomBitmap = Bitmap.createScaledBitmap(filteredBitmap, bw, bh, true)

            val bloomCanvas = Canvas(bloomBitmap)
            val hlThreshPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
                    1.6f, 0f, 0f, 0f, -65f,
                    0f, 1.6f, 0f, 0f, -65f,
                    0f, 0f, 1.6f, 0f, -65f,
                    0f, 0f, 0f, 1f, 0f
                )))
            }
            bloomCanvas.drawBitmap(bloomBitmap, 0f, 0f, hlThreshPaint)

            val bloomOverlayPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                xfermode = PorterDuffXfermode(PorterDuff.Mode.SCREEN)
                alpha = (effBloom * 220).toInt().coerceIn(0, 255)
            }
            filteredCanvas.drawBitmap(bloomBitmap, null, android.graphics.Rect(0, 0, width, height), bloomOverlayPaint)
            bloomBitmap.recycle()
        }

        // Apply Halation (Warm Red/Orange Highlight Bleed) overlay
        if (blendedParams.halation > 0.001f) {
            val scale = max(1, max(width, height) / 120)
            val hw = max(1, width / scale)
            val hh = max(1, height / scale)
            val halationBitmap = Bitmap.createScaledBitmap(filteredBitmap, hw, hh, true)

            val halCanvas = Canvas(halationBitmap)
            val halColorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
                    2.2f, 0f, 0f, 0f, -40f,
                    0.6f, 1.0f, 0f, 0f, -60f,
                    0.1f, 0f, 0.4f, 0f, -80f,
                    0f, 0f, 0f, 1f, 0f
                )))
            }
            halCanvas.drawBitmap(halationBitmap, 0f, 0f, halColorPaint)

            val halOverlayPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                xfermode = PorterDuffXfermode(PorterDuff.Mode.SCREEN)
                alpha = (blendedParams.halation * 210).toInt().coerceIn(0, 255)
            }
            filteredCanvas.drawBitmap(halationBitmap, null, android.graphics.Rect(0, 0, width, height), halOverlayPaint)
            halationBitmap.recycle()
        }

        // Apply Light Leak overlay
        if (blendedParams.lightLeak > 0.001f) {
            val leakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    width * 0.5f, 0f, width.toFloat(), height * 0.8f,
                    intArrayOf(
                        Color.TRANSPARENT,
                        Color.argb(140, 255, 175, 90),
                        Color.argb(210, 255, 110, 60),
                        Color.argb(230, 255, 60, 120)
                    ),
                    floatArrayOf(0f, 0.45f, 0.8f, 1f),
                    Shader.TileMode.CLAMP
                )
                xfermode = PorterDuffXfermode(PorterDuff.Mode.SCREEN)
                alpha = (blendedParams.lightLeak * 230).toInt().coerceIn(0, 255)
            }
            filteredCanvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), leakPaint)
        }

        // Apply Anamorphic Lens Flare (Horizontal Blue/Amber Streak Flare) overlay
        if (blendedParams.anamorphicFlare > 0.001f) {
            val flareIntensity = blendedParams.anamorphicFlare
            val scaleW = max(1, width / 60)
            val scaleH = max(1, height / 120)
            val flareBitmap = Bitmap.createScaledBitmap(filteredBitmap, scaleW, scaleH, true)

            val flareCanvas = Canvas(flareBitmap)
            val highlightThresholdPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
                    0.3f, 0f, 0f, 0f, -80f,
                    0.6f, 0.7f, 0f, 0f, -70f,
                    0.2f, 0.8f, 1.6f, 0f, -50f,
                    0f, 0f, 0f, 1f, 0f
                )))
            }
            flareCanvas.drawBitmap(flareBitmap, 0f, 0f, highlightThresholdPaint)

            val stretchedBitmap = Bitmap.createScaledBitmap(flareBitmap, width, max(1, height / 8), true)

            val flareOverlayPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                xfermode = PorterDuffXfermode(PorterDuff.Mode.SCREEN)
                alpha = (flareIntensity * 240).toInt().coerceIn(0, 255)
            }

            filteredCanvas.drawBitmap(stretchedBitmap, null, android.graphics.Rect(0, 0, width, height), flareOverlayPaint)

            stretchedBitmap.recycle()
            flareBitmap.recycle()
        }

        // Apply Film Grain noise overlay
        if (blendedParams.grain > 0.001f) {
            applyGrainOverlay(filteredCanvas, width, height, blendedParams.grain)
        }

        // Draw final filtered image onto outputBitmap
        val outputCanvas = Canvas(outputBitmap)
        outputCanvas.drawBitmap(filteredBitmap, 0f, 0f, null)
        filteredBitmap.recycle()

        // Ensure output bitmap has full opacity alpha (255) for all pixels
        ensureOpaqueAlpha(outputBitmap)

        return outputBitmap
    }

    private fun ensureOpaqueAlpha(bitmap: Bitmap) {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        var modified = false
        for (i in pixels.indices) {
            val alpha = (pixels[i] ushr 24) and 0xFF
            if (alpha < 255) {
                pixels[i] = (pixels[i] and 0x00FFFFFF) or (0xFF shl 24)
                modified = true
            }
        }
        if (modified) {
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        }
    }

    /**
     * Constructs a 20-element FloatArray ColorMatrix for color transformation parameters.
     * Guarantees that the alpha row (row 4, indices 15..19) is strictly [0f, 0f, 0f, 1f, 0f]
     * so that the image alpha (index 18) is NEVER zeroed out or corrupted!
     */
    fun createColorMatrixArray(params: AdjustmentParameters): FloatArray {
        // Sanitize float parameters against NaN or Infinity
        val safeExp = if (params.exposure.isNaN() || params.exposure.isInfinite()) 0f else params.exposure.coerceIn(-4f, 4f)
        val safeBri = if (params.brightness.isNaN() || params.brightness.isInfinite()) 0f else params.brightness.coerceIn(-2f, 2f)
        val safeCon = if (params.contrast.isNaN() || params.contrast.isInfinite()) 0f else params.contrast.coerceIn(-2f, 2f)
        val safeSat = if (params.saturation.isNaN() || params.saturation.isInfinite()) 0f else params.saturation.coerceIn(-2f, 5f)
        val safeVib = if (params.vibrance.isNaN() || params.vibrance.isInfinite()) 0f else params.vibrance.coerceIn(-2f, 5f)
        val safeTemp = if (params.temperature.isNaN() || params.temperature.isInfinite()) 0f else params.temperature.coerceIn(-2f, 2f)
        val safeTint = if (params.tint.isNaN() || params.tint.isInfinite()) 0f else params.tint.coerceIn(-2f, 2f)
        val safeHl = if (params.highlights.isNaN() || params.highlights.isInfinite()) 0f else params.highlights.coerceIn(-2f, 2f)
        val safeSh = if (params.shadows.isNaN() || params.shadows.isInfinite()) 0f else params.shadows.coerceIn(-2f, 2f)
        val safeFade = if (params.fade.isNaN() || params.fade.isInfinite()) 0f else params.fade.coerceIn(0f, 2f)
        val safeBlacks = if (params.blacks.isNaN() || params.blacks.isInfinite()) 0f else params.blacks.coerceIn(-2f, 2f)

        // 1. Saturation & Vibrance Matrix
        val sat = (1.0f + safeSat + (safeVib * 0.4f)).coerceIn(0f, 10f)
        val invSat = 1.0f - sat
        val rLum = 0.213f * invSat
        val gLum = 0.715f * invSat
        val bLum = 0.072f * invSat

        var currentMatrix = floatArrayOf(
            rLum + sat, gLum, bLum, 0f, 0f,
            rLum, gLum + sat, bLum, 0f, 0f,
            rLum, gLum, bLum + sat, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )

        // 2. Contrast & Brightness / Exposure Matrix
        val contrastScale = (1.0f + safeCon).coerceIn(0f, 10f)
        val expShift = (Math.pow(2.0, safeExp.toDouble()) - 1.0).toFloat() * 100f
        val safeExpShift = if (expShift.isNaN() || expShift.isInfinite()) 0f else expShift
        val brightnessShift = (safeBri * 128f) + safeExpShift
        val fadeOffset = (safeFade * 30f) + (safeBlacks * 25f)
        val contrastOffset = (1.0f - contrastScale) * 128f + brightnessShift + fadeOffset

        val cmContrast = floatArrayOf(
            contrastScale, 0f, 0f, 0f, contrastOffset,
            0f, contrastScale, 0f, 0f, contrastOffset,
            0f, 0f, contrastScale, 0f, contrastOffset,
            0f, 0f, 0f, 1f, 0f
        )
        currentMatrix = multiplyColorMatrices(cmContrast, currentMatrix)

        // 3. Temperature & Tint Matrix
        val tempShiftR = safeTemp * 35f
        val tempShiftB = -safeTemp * 35f
        val tintShiftG = -safeTint * 30f
        val tintShiftR = safeTint * 15f
        val tintShiftB = safeTint * 15f

        val cmTempTint = floatArrayOf(
            1f, 0f, 0f, 0f, tempShiftR + tintShiftR,
            0f, 1f, 0f, 0f, tintShiftG,
            0f, 0f, 1f, 0f, tempShiftB + tintShiftB,
            0f, 0f, 0f, 1f, 0f
        )
        currentMatrix = multiplyColorMatrices(cmTempTint, currentMatrix)

        // 4. Highlights & Shadows Matrix
        val hlShift = safeHl * 20f
        val shShift = safeSh * 20f
        if (hlShift != 0f || shShift != 0f) {
            val cmHlSh = floatArrayOf(
                1f, 0f, 0f, 0f, hlShift + shShift,
                0f, 1f, 0f, 0f, hlShift + shShift,
                0f, 0f, 1f, 0f, hlShift + shShift,
                0f, 0f, 0f, 1f, 0f
            )
            currentMatrix = multiplyColorMatrices(cmHlSh, currentMatrix)
        }

        // 5. Sanitize final float array values against NaN/Infinity and strictly enforce alpha row [0, 0, 0, 1, 0]
        for (i in currentMatrix.indices) {
            if (currentMatrix[i].isNaN() || currentMatrix[i].isInfinite()) {
                currentMatrix[i] = if (i == 18) 1.0f else 0.0f
            }
        }

        // ALWAYS strictly force alpha row (indices 15..19) to [0f, 0f, 0f, 1f, 0f]
        currentMatrix[15] = 0f
        currentMatrix[16] = 0f
        currentMatrix[17] = 0f
        currentMatrix[18] = 1.0f // Row 4, Col 4 (Alpha multiplier) MUST ALWAYS BE 1.0f!
        currentMatrix[19] = 0f

        return currentMatrix
    }

    fun createColorMatrix(params: AdjustmentParameters): ColorMatrix {
        return ColorMatrix(createColorMatrixArray(params))
    }

    private fun multiplyColorMatrices(a: FloatArray, b: FloatArray): FloatArray {
        val result = FloatArray(20)
        for (y in 0..3) {
            val y5 = y * 5
            for (x in 0..3) {
                result[y5 + x] = a[y5 + 0] * b[0 + x] +
                                 a[y5 + 1] * b[5 + x] +
                                 a[y5 + 2] * b[10 + x] +
                                 a[y5 + 3] * b[15 + x]
            }
            result[y5 + 4] = a[y5 + 0] * b[4] +
                             a[y5 + 1] * b[9] +
                             a[y5 + 2] * b[14] +
                             a[y5 + 3] * b[19] +
                             a[y5 + 4]
        }
        return result
    }

    private fun applyGrainOverlay(canvas: Canvas, width: Int, height: Int, grainAmount: Float) {
        val sampleSize = max(1, max(width, height) / 400)
        val grainWidth = max(1, width / sampleSize)
        val grainHeight = max(1, height / sampleSize)

        val grainBitmap = Bitmap.createBitmap(grainWidth, grainHeight, Bitmap.Config.ARGB_8888)
        val random = Random()
        val pixels = IntArray(grainWidth * grainHeight)

        val alphaMax = (grainAmount * 120).toInt().coerceIn(0, 255)
        for (i in pixels.indices) {
            val n = random.nextInt(256)
            val a = (random.nextInt(alphaMax + 1))
            pixels[i] = Color.argb(a, n, n, n)
        }
        grainBitmap.setPixels(pixels, 0, grainWidth, 0, 0, grainWidth, grainHeight)

        val grainPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.OVERLAY)
        }
        val destRect = android.graphics.Rect(0, 0, width, height)
        canvas.drawBitmap(grainBitmap, null, destRect, grainPaint)
        grainBitmap.recycle()
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private var cachedRuntimeShader: android.graphics.RuntimeShader? = null

    /**
     * Android 13+ (API 33+) AGSL RenderEffect builder helper for Compose live preview.
     * Caches RuntimeShader instance to prevent re-compiling AGSL shader code on every frame.
     */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun createAgslRenderEffect(
        params: AdjustmentParameters,
        intensity: Float,
        width: Float,
        height: Float
    ): android.graphics.RenderEffect {
        val shader = cachedRuntimeShader ?: android.graphics.RuntimeShader(AGSL_SHADER_CODE).also {
            cachedRuntimeShader = it
        }
        shader.setFloatUniform("resolution", width, height)
        shader.setFloatUniform("exposure", params.exposure)
        shader.setFloatUniform("brightness", params.brightness)
        shader.setFloatUniform("contrast", params.contrast)
        shader.setFloatUniform("saturation", params.saturation)
        shader.setFloatUniform("vibrance", params.vibrance)
        shader.setFloatUniform("temperature", params.temperature)
        shader.setFloatUniform("tint", params.tint)
        shader.setFloatUniform("highlights", params.highlights)
        shader.setFloatUniform("shadows", params.shadows)
        shader.setFloatUniform("blacks", params.blacks)
        shader.setFloatUniform("fade", params.fade)
        shader.setFloatUniform("grain", params.grain)
        shader.setFloatUniform("vignette", params.vignette)
        shader.setFloatUniform("glow", params.glow)
        shader.setFloatUniform("bloom", params.bloom)
        shader.setFloatUniform("halation", params.halation)
        shader.setFloatUniform("lightLeak", params.lightLeak)
        shader.setFloatUniform("chromaticAberration", params.chromaticAberration)
        shader.setFloatUniform("softFocus", params.softFocus)
        shader.setFloatUniform("anamorphicFlare", params.anamorphicFlare)
        shader.setFloatUniform("intensity", intensity.coerceIn(0f, 1f))

        return android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "image")
    }
}
