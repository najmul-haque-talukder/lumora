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
import com.example.lumora.data.model.FilterPreset
import java.util.Random
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

@Singleton
class FilterEngine @Inject constructor() {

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
            exposure = params.exposure * clamped,
            brightness = params.brightness * clamped,
            contrast = params.contrast * clamped,
            saturation = params.saturation * clamped,
            vibrance = params.vibrance * clamped,
            temperature = params.temperature * clamped,
            tint = params.tint * clamped,
            highlights = params.highlights * clamped,
            shadows = params.shadows * clamped,
            whites = params.whites * clamped,
            blacks = params.blacks * clamped,
            grain = params.grain * clamped,
            fade = params.fade * clamped,
            vignette = params.vignette * clamped,
            glow = params.glow * clamped,
            bloom = params.bloom * clamped,
            halation = params.halation * clamped,
            lightLeak = params.lightLeak * clamped,
            chromaticAberration = params.chromaticAberration * clamped,
            softFocus = params.softFocus * clamped,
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
     * Applies full set of adjustment parameters to a Bitmap.
     */
    fun applyAdjustments(srcBitmap: Bitmap, params: AdjustmentParameters, intensity: Float = 1.0f): Bitmap {
        val effIntensity = intensity.coerceIn(0f, 1f)
        if (effIntensity <= 0f) return srcBitmap.copy(srcBitmap.config ?: Bitmap.Config.ARGB_8888, true)

        val width = srcBitmap.width
        val height = srcBitmap.height
        val outputBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(outputBitmap)

        // Draw base image first
        canvas.drawBitmap(srcBitmap, 0f, 0f, null)

        val blendedParams = calculateBlendedParameters(params, effIntensity)

        // Build ColorMatrix for color adjustments
        val colorMatrix = createColorMatrix(blendedParams)
        val filteredBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val filteredCanvas = Canvas(filteredBitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(colorMatrix)
        }
        filteredCanvas.drawBitmap(srcBitmap, 0f, 0f, paint)

        // Apply Vignette overlay on filtered canvas
        if (blendedParams.vignette > 0.001f) {
            val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                val radius = max(width, height) * 0.75f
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

        // Apply Film Grain noise overlay
        if (blendedParams.grain > 0.001f) {
            applyGrainOverlay(filteredCanvas, width, height, blendedParams.grain)
        }

        // Blend filtered result onto output bitmap using requested intensity alpha
        val blendPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            alpha = (effIntensity * 255).toInt().coerceIn(0, 255)
        }
        canvas.drawBitmap(filteredBitmap, 0f, 0f, blendPaint)
        filteredBitmap.recycle()

        return outputBitmap
    }

    /**
     * Constructs android.graphics.ColorMatrix for color transformation parameters.
     */
    fun createColorMatrix(params: AdjustmentParameters): ColorMatrix {
        val matrix = ColorMatrix()

        // 1. Saturation & Vibrance
        val sat = 1.0f + params.saturation + (params.vibrance * 0.4f)
        matrix.setSaturation(sat.coerceAtLeast(0f))

        // 2. Contrast & Brightness / Exposure
        val contrastScale = 1.0f + params.contrast
        val expShift = (Math.pow(2.0, params.exposure.toDouble()) - 1.0).toFloat() * 100f
        val brightnessShift = (params.brightness * 128f) + expShift
        val fadeOffset = (params.fade * 30f) + (params.blacks * 25f)
        val contrastOffset = (1.0f - contrastScale) * 128f + brightnessShift + fadeOffset

        val cmContrast = ColorMatrix(floatArrayOf(
            contrastScale, 0f, 0f, 0f, contrastOffset,
            0f, contrastScale, 0f, 0f, contrastOffset,
            0f, 0f, contrastScale, 0f, contrastOffset,
            0f, 0f, 0f, 1f, 0f
        ))
        matrix.postConcat(cmContrast)

        // 3. Temperature & Tint
        val tempShiftR = params.temperature * 35f
        val tempShiftB = -params.temperature * 35f
        val tintShiftG = -params.tint * 30f
        val tintShiftR = params.tint * 15f
        val tintShiftB = params.tint * 15f

        val cmTempTint = ColorMatrix(floatArrayOf(
            1f, 0f, 0f, 0f, tempShiftR + tintShiftR,
            0f, 1f, 0f, 0f, tintShiftG,
            0f, 0f, 1f, 0f, tempShiftB + tintShiftB,
            0f, 0f, 0f, 1f, 0f
        ))
        matrix.postConcat(cmTempTint)

        // 4. Highlights & Shadows
        val hlShift = params.highlights * 20f
        val shShift = params.shadows * 20f
        if (hlShift != 0f || shShift != 0f) {
            val cmHlSh = ColorMatrix(floatArrayOf(
                1f, 0f, 0f, 0f, hlShift + shShift,
                0f, 1f, 0f, 0f, hlShift + shShift,
                0f, 0f, 1f, 0f, hlShift + shShift,
                0f, 0f, 0f, 1f, 0f
            ))
            matrix.postConcat(cmHlSh)
        }

        return matrix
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

    /**
     * Android 13+ (API 33+) AGSL RenderEffect builder helper for Compose live preview.
     */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun createAgslRenderEffect(
        params: AdjustmentParameters,
        intensity: Float,
        width: Float,
        height: Float
    ): android.graphics.RenderEffect {
        val shader = android.graphics.RuntimeShader(AGSL_SHADER_CODE)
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
        shader.setFloatUniform("intensity", intensity.coerceIn(0f, 1f))

        return android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "image")
    }
}
