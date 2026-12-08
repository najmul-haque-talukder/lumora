package com.example.lumora.core.filter

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.example.lumora.R
import com.example.lumora.data.model.DateStampConfig
import com.example.lumora.data.model.DateStampFormat
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

@Singleton
class DateStampRenderer @Inject constructor(
    @param:ApplicationContext private val context: Context?
) {
    constructor() : this(null)
    private val typefaceBold: Typeface by lazy {
        context?.let { ctx ->
            try {
                ResourcesCompat.getFont(ctx, R.font.ibm_plex_sans_condensed_bold)
            } catch (e: Exception) {
                null
            }
        } ?: Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }

    private val typefaceRegular: Typeface by lazy {
        context?.let { ctx ->
            try {
                ResourcesCompat.getFont(ctx, R.font.ibm_plex_sans_condensed_regular)
            } catch (e: Exception) {
                null
            }
        } ?: Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
    }

    /**
     * Applies a retro digital/analog date stamp to the captured bitmap based on DateStampConfig.
     */
    fun applyDateStamp(srcBitmap: Bitmap, config: DateStampConfig, currentDate: Date = Date()): Bitmap {
        if (!config.enabled) return srcBitmap

        val output = srcBitmap.copy(srcBitmap.config ?: Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(output)
        val width = output.width
        val height = output.height

        // Determine date string
        val dateText = formatDateText(config, currentDate)

        // Determine metadata string (ISO, shutter, aperture, lens, camera model)
        val metaParts = mutableListOf<String>()
        val m = config.metadata
        if (m.showIso && !m.iso.isNullOrBlank()) metaParts.add(m.iso)
        if (m.showShutter && !m.shutter.isNullOrBlank()) metaParts.add(m.shutter)
        if (m.showAperture && !m.aperture.isNullOrBlank()) metaParts.add(m.aperture)
        if (m.showLens && !m.lens.isNullOrBlank()) metaParts.add(m.lens)
        if (m.showModel && !m.model.isNullOrBlank()) metaParts.add(m.model)
        val metadataText = if (metaParts.isNotEmpty()) metaParts.joinToString(" • ") else null

        // Scaling font size based on image height
        val baseFontSize = (height * 0.035f * (config.fontSize / 16f)).coerceAtLeast(14f)
        val metaFontSize = baseFontSize * 0.55f

        val textColor = parseColor(config.style.colorHex, Color.YELLOW)
        val glowColor = config.style.glowColorHex?.let { parseColor(it, Color.RED) }

        // Main text paint with IBM Plex Sans Condensed feel
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = baseFontSize
            typeface = typefaceBold
            alpha = (config.opacity * 255).toInt().coerceIn(0, 255)
        }

        // Glow paint (rendered behind)
        val glowPaint = glowColor?.let {
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = it
                textSize = baseFontSize
                typeface = typefaceBold
                alpha = (config.opacity * 180).toInt().coerceIn(0, 255)
                strokeWidth = baseFontSize * 0.15f
                style = Paint.Style.STROKE
            }
        }

        val metadataPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = metaFontSize
            typeface = typefaceRegular
            alpha = (config.opacity * 200).toInt().coerceIn(0, 255)
        }

        // Measure text for position calculation
        val textWidth = textPaint.measureText(dateText)
        val fontMetrics = textPaint.fontMetrics
        val textHeight = fontMetrics.descent - fontMetrics.ascent

        // Calculate (x, y) coordinates with padding safeguards
        val padding = baseFontSize * 0.8f
        val maxX = max(padding, width - textWidth - padding)
        val maxY = max(padding + textHeight, height - padding)

        val posX = (config.positionX * (maxX - padding)).coerceIn(padding, maxX)
        val posY = (config.positionY * maxY).coerceIn(padding + textHeight, maxY)

        // Draw glow first if available
        glowPaint?.let {
            canvas.drawText(dateText, posX, posY, it)
        }

        // Draw main date text
        canvas.drawText(dateText, posX, posY, textPaint)

        // Draw metadata if present right below main date text
        metadataText?.let {
            val metaY = posY + metaFontSize * 1.3f
            if (metaY < height - padding / 2f) {
                canvas.drawText(it, posX, metaY, metadataPaint)
            }
        }

        return output
    }

    fun formatDateText(config: DateStampConfig, date: Date = Date()): String {
        return if (config.format == DateStampFormat.CUSTOM) {
            config.customText?.ifBlank { "LUMORA '98" } ?: "LUMORA '98"
        } else {
            try {
                val sdf = SimpleDateFormat(config.format.pattern, Locale.US)
                sdf.format(date).uppercase(Locale.US)
            } catch (e: Exception) {
                "'98 05 24"
            }
        }
    }

    private fun parseColor(hex: String, fallback: Int): Int {
        return try {
            Color.parseColor(hex)
        } catch (e: Exception) {
            fallback
        }
    }
}
