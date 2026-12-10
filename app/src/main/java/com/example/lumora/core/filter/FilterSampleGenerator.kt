package com.example.lumora.core.filter

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import com.example.lumora.data.model.FilterPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

object FilterSampleGenerator {
    private var cachedBaseBitmap: Bitmap? = null
    private val thumbnailCache = ConcurrentHashMap<String, Bitmap>()

    /**
     * Creates and caches a high-quality sample photographic base bitmap (180x220)
     * containing sky, horizon sun highlight, foliage green, portrait skin tone, and dark clothing.
     */
    fun getBaseSampleBitmap(): Bitmap {
        cachedBaseBitmap?.let {
            if (!it.isRecycled) return it
        }

        val width = 180
        val height = 220
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Sky Gradient (Deep Sky Blue to Sunset Amber)
        val skyPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height * 0.55f,
                intArrayOf(
                    Color.rgb(65, 125, 195),  // Deep Sky Blue
                    Color.rgb(135, 180, 225), // Soft Sky
                    Color.rgb(240, 190, 140), // Sunset Amber
                    Color.rgb(255, 215, 160)  // Golden Horizon
                ),
                floatArrayOf(0f, 0.4f, 0.85f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height * 0.55f, skyPaint)

        // 2. Sun Disc / High Brightness Source
        val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                width * 0.7f, height * 0.25f, width * 0.35f,
                intArrayOf(Color.argb(255, 255, 250, 220), Color.argb(180, 255, 220, 150), Color.TRANSPARENT),
                floatArrayOf(0f, 0.4f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(width * 0.7f, height * 0.25f, width * 0.35f, sunPaint)

        // 3. Ground / Mountain & Foliage Layer
        val groundPaint = Paint().apply {
            shader = LinearGradient(
                0f, height * 0.5f, 0f, height.toFloat(),
                intArrayOf(
                    Color.rgb(75, 115, 85),  // Foliage Green
                    Color.rgb(45, 80, 60),   // Deep Forest Green
                    Color.rgb(30, 45, 40)    // Dark Ground
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, height * 0.55f, width.toFloat(), height.toFloat(), groundPaint)

        // 4. Portrait Subject Oval (Warm Skin Tone)
        val skinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(220, 160, 130)
        }
        canvas.drawOval(width * 0.3f, height * 0.42f, width * 0.7f, height * 0.78f, skinPaint)

        // 5. Subject Clothing / Dark Anchor Element
        val shirtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(40, 50, 70)
        }
        canvas.drawRect(width * 0.25f, height * 0.7f, width * 0.75f, height.toFloat(), shirtPaint)

        cachedBaseBitmap = bitmap
        return bitmap
    }

    /**
     * Optimized thumbnail generation with bitmap downsampling on Dispatchers.IO.
     * Caches generated thumbnails for instantaneous UI scrolling.
     */
    suspend fun getFilteredThumbnail(
        filterEngine: FilterEngine,
        preset: FilterPreset,
        intensity: Float = 1.0f,
        targetWidth: Int = 90,
        targetHeight: Int = 110
    ): Bitmap = withContext(Dispatchers.IO) {
        val cacheKey = "${preset.id}_${(intensity * 100).toInt()}_${targetWidth}x${targetHeight}"
        thumbnailCache[cacheKey]?.let {
            if (!it.isRecycled) return@withContext it
        }

        val base = getBaseSampleBitmap()
        val scaledBase = if (base.width != targetWidth || base.height != targetHeight) {
            Bitmap.createScaledBitmap(base, targetWidth, targetHeight, true)
        } else {
            base
        }

        val filtered = filterEngine.applyFilter(scaledBase, preset, intensity)
        thumbnailCache[cacheKey] = filtered
        filtered
    }

    /**
     * Decodes and downsamples a bitmap from a file path using inSampleSize on Dispatchers.IO.
     */
    suspend fun decodeSampledBitmapFromFile(
        filePath: String,
        reqWidth: Int,
        reqHeight: Int
    ): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(filePath, options)
            options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)
            options.inJustDecodeBounds = false
            BitmapFactory.decodeFile(filePath, options)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Calculates optimal inSampleSize power-of-two factor for decoding image bounds.
     */
    fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height: Int, width: Int) = options.outHeight to options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight: Int = height / 2
            val halfWidth: Int = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}
