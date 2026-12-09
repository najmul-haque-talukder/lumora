package com.example.lumora.core.filmframe

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.example.lumora.R
import com.example.lumora.data.model.BorderType
import com.example.lumora.data.model.FilmBorderCatalog
import com.example.lumora.data.model.FilmBorderConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

@Singleton
class FilmBorderRenderer @Inject constructor(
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

    private val typefaceMedium: Typeface by lazy {
        context?.let { ctx ->
            try {
                ResourcesCompat.getFont(ctx, R.font.ibm_plex_sans_condensed_medium)
            } catch (e: Exception) {
                null
            }
        } ?: Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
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
     * Renders a selected film border overlay onto the provided bitmap.
     */
    fun applyBorder(srcBitmap: Bitmap, config: FilmBorderConfig): Bitmap {
        val borderType = FilmBorderCatalog.getBorderById(config.borderId)?.borderType ?: BorderType.CLASSIC_35MM

        val width = srcBitmap.width
        val height = srcBitmap.height
        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        val thicknessPct = config.thickness.coerceIn(0.01f, 0.25f)
        val minDim = Math.min(width, height).toFloat()

        // Calculate margin dimensions based on border style
        val (topMargin, bottomMargin, leftMargin, rightMargin) = calculateMargins(borderType, width, height, thicknessPct)

        val photoLeft = leftMargin
        val photoTop = topMargin
        val photoRight = width - rightMargin
        val photoBottom = height - bottomMargin
        val photoRect = RectF(photoLeft, photoTop, photoRight, photoBottom)

        // Determine border background color
        val baseColor = getBorderBackgroundColor(borderType, config.colorHex)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = baseColor
            alpha = (config.opacity * 255).toInt().coerceIn(0, 255)
        }

        // 1. Draw solid outer frame canvas
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // 2. Draw photo inside frame (with optional rounded corners or clip path)
        val effectiveCornerRadius = if (config.cornerRadius > 0f) {
            config.cornerRadius * (minDim * 0.005f)
        } else if (borderType == BorderType.INSTAX) {
            minDim * 0.03f
        } else if (borderType == BorderType.VINTAGE_PAPER) {
            minDim * 0.02f
        } else {
            0f
        }

        if (effectiveCornerRadius > 0f) {
            val clipPath = Path().apply {
                addRoundRect(photoRect, effectiveCornerRadius, effectiveCornerRadius, Path.Direction.CW)
            }
            canvas.save()
            canvas.clipPath(clipPath)
            canvas.drawBitmap(srcBitmap, null, photoRect, null)
            canvas.restore()
        } else {
            canvas.drawBitmap(srcBitmap, null, photoRect, null)
        }

        // 3. Draw signature overlays for each of the 15 film frame types
        drawBorderDecorations(
            canvas = canvas,
            borderType = borderType,
            config = config,
            width = width,
            height = height,
            photoRect = photoRect
        )

        return output
    }

    private fun calculateMargins(
        borderType: BorderType,
        width: Int,
        height: Int,
        thicknessPct: Float
    ): Quad<Float, Float, Float, Float> {
        val minDim = Math.min(width, height).toFloat()
        return when (borderType) {
            BorderType.POLAROID -> {
                val side = minDim * thicknessPct
                Quad(side, height * (thicknessPct * 3.8f), side, side)
            }
            BorderType.INSTAX -> {
                val side = minDim * thicknessPct
                Quad(side, height * (thicknessPct * 2.5f), side, side)
            }
            BorderType.CINEMA_WIDESCREEN -> {
                val targetRatio = 2.39f
                val contentHeight = width / targetRatio
                val bar = max((height - contentHeight) / 2f, height * max(thicknessPct, 0.12f))
                Quad(bar, bar, 0f, 0f)
            }
            BorderType.SPROCKET_HOLE -> {
                val side = width * max(thicknessPct * 1.4f, 0.08f)
                val topBot = height * thicknessPct
                Quad(topBot, topBot, side, side)
            }
            BorderType.EDITORIAL_MAGAZINE -> {
                val side = minDim * thicknessPct
                Quad(side, height * (thicknessPct * 2.2f), side, side)
            }
            BorderType.CONTACT_SHEET -> {
                val pad = minDim * (thicknessPct * 1.2f)
                Quad(pad, pad, pad, pad)
            }
            else -> {
                val pad = minDim * thicknessPct
                Quad(pad, pad, pad, pad)
            }
        }
    }

    private fun getBorderBackgroundColor(borderType: BorderType, customColorHex: String): Int {
        // If user customized color, use it (unless default dark)
        if (customColorHex != "#121212") {
            return try { Color.parseColor(customColorHex) } catch (e: Exception) { Color.parseColor("#121212") }
        }

        return when (borderType) {
            BorderType.POLAROID -> Color.parseColor("#F7F6F2")
            BorderType.INSTAX -> Color.parseColor("#FAFAFA")
            BorderType.KODAK_INSPIRED -> Color.parseColor("#1C1A17")
            BorderType.FILM_NEGATIVE -> Color.parseColor("#141210")
            BorderType.VINTAGE_PAPER -> Color.parseColor("#F3EBDD")
            BorderType.MINIMAL_WHITE -> Color.parseColor("#FFFFFF")
            BorderType.MIDNIGHT_BLACK -> Color.parseColor("#0D0D0D")
            BorderType.CLASSIC_PRINT -> Color.parseColor("#FEFEFE")
            BorderType.EDITORIAL_MAGAZINE -> Color.parseColor("#F9F9F9")
            BorderType.CINEMA_WIDESCREEN -> Color.parseColor("#000000")
            BorderType.RETRO_DIGITAL -> Color.parseColor("#181C20")
            BorderType.VINTAGE_FILM_ROLL -> Color.parseColor("#191715")
            BorderType.SPROCKET_HOLE -> Color.parseColor("#0F0F0F")
            BorderType.CONTACT_SHEET -> Color.parseColor("#111111")
            BorderType.CLASSIC_35MM -> Color.parseColor("#121212")
        }
    }

    private fun drawBorderDecorations(
        canvas: Canvas,
        borderType: BorderType,
        config: FilmBorderConfig,
        width: Int,
        height: Int,
        photoRect: RectF
    ) {
        val minDim = Math.min(width, height).toFloat()
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = typefaceBold
        }

        when (borderType) {
            BorderType.CLASSIC_35MM -> {
                // Subtle inner rebate line around photo
                val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#33FFFFFF")
                    style = Paint.Style.STROKE
                    strokeWidth = (minDim * 0.002f).coerceAtLeast(1f)
                }
                canvas.drawRect(photoRect, linePaint)

                if (config.showEdgeText) {
                    textPaint.color = Color.parseColor("#D4A359")
                    textPaint.textSize = (minDim * 0.022f).coerceAtLeast(10f)
                    val topText = config.customText ?: "KODAK SAFETY 35MM"
                    canvas.drawText(topText, photoRect.left + 20f, photoRect.top - (textPaint.textSize * 0.4f), textPaint)
                }
                if (config.showFrameNumber) {
                    textPaint.color = Color.parseColor("#D4A359")
                    textPaint.textSize = (minDim * 0.022f).coerceAtLeast(10f)
                    val botText = "▶ 24A   25"
                    canvas.drawText(botText, photoRect.right - textPaint.measureText(botText) - 20f, photoRect.bottom + textPaint.textSize + 4f, textPaint)
                }
            }

            BorderType.FILM_NEGATIVE -> {
                // Orange mask stripes in top and bottom margins
                val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#44D87638")
                }
                canvas.drawRect(0f, 0f, width.toFloat(), photoRect.top, maskPaint)
                canvas.drawRect(0f, photoRect.bottom, width.toFloat(), height.toFloat(), maskPaint)

                textPaint.color = Color.parseColor("#FFC107")
                textPaint.textSize = (minDim * 0.025f).coerceAtLeast(11f)

                if (config.showEdgeText) {
                    val label = config.customText ?: "KODAK PORTRA 400"
                    canvas.drawText(label, photoRect.left + 15f, photoRect.top - 8f, textPaint)
                }
                if (config.showFrameNumber) {
                    canvas.drawText("▶ 36A", photoRect.right - 120f, photoRect.bottom + textPaint.textSize + 6f, textPaint)
                }
            }

            BorderType.SPROCKET_HOLE -> {
                if (config.showSprockets) {
                    drawSprocketHoles(canvas, photoRect, width, height)
                }
            }

            BorderType.VINTAGE_FILM_ROLL -> {
                textPaint.color = Color.parseColor("#B58C54")
                textPaint.textSize = (minDim * 0.023f).coerceAtLeast(10f)

                val rollText = config.customText ?: "ROLL 120  FUJIFILM PRO 400H"
                if (config.showEdgeText) {
                    canvas.drawText(rollText, photoRect.left, photoRect.top - 8f, textPaint)
                }
                if (config.showFrameNumber) {
                    canvas.drawText("[ 04 ] ▶▶", photoRect.right - 130f, photoRect.bottom + textPaint.textSize + 6f, textPaint)
                }
            }

            BorderType.KODAK_INSPIRED -> {
                // Yellow accent bar at top margin edge
                val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#FFC107")
                }
                canvas.drawRect(photoRect.left, photoRect.top - 6f, photoRect.right, photoRect.top - 2f, goldPaint)

                textPaint.color = Color.parseColor("#FFC107")
                textPaint.textSize = (minDim * 0.024f).coerceAtLeast(11f)

                val text = config.customText ?: "SAFETY FILM  ISO 400 / 27°"
                if (config.showEdgeText) {
                    canvas.drawText(text, photoRect.left, photoRect.top - 12f, textPaint)
                }
                if (config.showFrameNumber) {
                    canvas.drawText("▶ 18A", photoRect.right - 100f, photoRect.bottom + textPaint.textSize + 6f, textPaint)
                }
            }

            BorderType.POLAROID -> {
                // Subtle inner shadow keyline
                val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#22000000")
                    style = Paint.Style.STROKE
                    strokeWidth = (minDim * 0.003f).coerceAtLeast(1.5f)
                }
                canvas.drawRect(photoRect, shadowPaint)

                // Optional handwritten custom text centered in bottom chin
                val caption = config.customText
                if (!caption.isNullOrBlank()) {
                    val captionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#2B2B2B")
                        textSize = (minDim * 0.038f).coerceAtLeast(14f)
                        typeface = typefaceMedium
                    }
                    val textW = captionPaint.measureText(caption)
                    val textX = (width - textW) / 2f
                    val textY = photoRect.bottom + ((height - photoRect.bottom) * 0.6f)
                    canvas.drawText(caption, textX, textY, captionPaint)
                }
            }

            BorderType.INSTAX -> {
                val instaxBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#15000000")
                    style = Paint.Style.STROKE
                    strokeWidth = (minDim * 0.002f).coerceAtLeast(1f)
                }
                val r = minDim * 0.03f
                canvas.drawRoundRect(photoRect, r, r, instaxBorderPaint)
            }

            BorderType.CINEMA_WIDESCREEN -> {
                if (config.showEdgeText) {
                    textPaint.color = Color.parseColor("#66FFFFFF")
                    textPaint.textSize = (minDim * 0.02f).coerceAtLeast(10f)
                    val cineText = config.customText ?: "2.39:1 ANAMORPHIC CINE"
                    val tw = textPaint.measureText(cineText)
                    canvas.drawText(cineText, width - tw - 24f, height - 16f, textPaint)
                }
            }

            BorderType.CONTACT_SHEET -> {
                textPaint.color = Color.parseColor("#E0E0E0")
                textPaint.textSize = (minDim * 0.024f).coerceAtLeast(11f)

                if (config.showFrameNumber) {
                    canvas.drawText("01", photoRect.left, photoRect.top - 8f, textPaint)
                    canvas.drawText("01A", photoRect.left + 50f, photoRect.top - 8f, textPaint)
                    canvas.drawText("02", photoRect.right - 80f, photoRect.bottom + textPaint.textSize + 6f, textPaint)
                }

                if (config.showSprockets) {
                    drawSprocketHoles(canvas, photoRect, width, height)
                }
            }

            BorderType.VINTAGE_PAPER -> {
                val paperInnerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#208B7E66")
                    style = Paint.Style.STROKE
                    strokeWidth = (minDim * 0.005f).coerceAtLeast(2f)
                }
                val r = minDim * 0.02f
                canvas.drawRoundRect(photoRect, r, r, paperInnerBorder)
            }

            BorderType.MINIMAL_WHITE -> {
                val thinBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#E0E0E0")
                    style = Paint.Style.STROKE
                    strokeWidth = 1f
                }
                canvas.drawRect(photoRect, thinBorder)
            }

            BorderType.MIDNIGHT_BLACK -> {
                val thinBevel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#33FFFFFF")
                    style = Paint.Style.STROKE
                    strokeWidth = 1.5f
                }
                canvas.drawRect(photoRect, thinBevel)
            }

            BorderType.RETRO_DIGITAL -> {
                textPaint.color = Color.parseColor("#00FF66")
                textPaint.textSize = (minDim * 0.025f).coerceAtLeast(11f)
                textPaint.typeface = typefaceRegular

                val recText = "[● REC]"
                canvas.drawText(recText, photoRect.left + 10f, photoRect.top - 10f, textPaint)

                val osdText = config.customText ?: "RAW  12M  ISO 400"
                val tw = textPaint.measureText(osdText)
                canvas.drawText(osdText, photoRect.right - tw - 10f, photoRect.bottom + textPaint.textSize + 6f, textPaint)
            }

            BorderType.CLASSIC_PRINT -> {
                val glossBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#10000000")
                    style = Paint.Style.STROKE
                    strokeWidth = (minDim * 0.003f).coerceAtLeast(1f)
                }
                canvas.drawRect(photoRect, glossBorder)
            }

            BorderType.EDITORIAL_MAGAZINE -> {
                val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#111111")
                    textSize = (minDim * 0.035f).coerceAtLeast(13f)
                    typeface = typefaceBold
                    letterSpacing = 0.25f
                }
                val title = config.customText ?: "L U M O R A   E D I T O R I A L"
                val tw = titlePaint.measureText(title)
                val tx = (width - tw) / 2f
                val ty = photoRect.bottom + ((height - photoRect.bottom) * 0.55f)
                canvas.drawText(title, tx, ty, titlePaint)
            }
        }
    }

    private fun drawSprocketHoles(canvas: Canvas, photoRect: RectF, width: Int, height: Int) {
        val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#050505")
        }
        val holeBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#22FFFFFF")
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }

        val holeW = (photoRect.left * 0.45f).coerceAtLeast(12f)
        val holeH = holeW * 1.35f
        val numHoles = (height / (holeH * 1.8f)).toInt().coerceAtLeast(4)
        val spacing = height.toFloat() / numHoles

        for (i in 0 until numHoles) {
            val centerY = (i + 0.5f) * spacing
            val top = centerY - (holeH / 2f)

            // Left margin sprocket hole
            val leftHole = RectF((photoRect.left - holeW) / 2f, top, ((photoRect.left - holeW) / 2f) + holeW, top + holeH)
            canvas.drawRoundRect(leftHole, 4f, 4f, holePaint)
            canvas.drawRoundRect(leftHole, 4f, 4f, holeBorderPaint)

            // Right margin sprocket hole
            val rightX = photoRect.right + ((width - photoRect.right - holeW) / 2f)
            val rightHole = RectF(rightX, top, rightX + holeW, top + holeH)
            canvas.drawRoundRect(rightHole, 4f, 4f, holePaint)
            canvas.drawRoundRect(rightHole, 4f, 4f, holeBorderPaint)
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
