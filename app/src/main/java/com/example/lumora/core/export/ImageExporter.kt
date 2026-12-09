package com.example.lumora.core.export

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.lumora.core.filmframe.FilmBorderRenderer
import com.example.lumora.core.filter.DateStampRenderer
import com.example.lumora.core.filter.FilterEngine
import com.example.lumora.data.model.EditDocument
import com.example.lumora.data.model.FilterCatalog
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

enum class ExportQuality(val qualityInt: Int, val displayName: String) {
    HIGH(100, "High (100%)"),
    MEDIUM(85, "Medium (85%)")
}

enum class ExportFormat(val mimeType: String, val extension: String, val compressFormat: Bitmap.CompressFormat) {
    JPEG("image/jpeg", "jpg", Bitmap.CompressFormat.JPEG),
    PNG("image/png", "png", Bitmap.CompressFormat.PNG)
}

@Singleton
class ImageExporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val filterEngine: FilterEngine,
    private val filmBorderRenderer: FilmBorderRenderer,
    private val dateStampRenderer: DateStampRenderer
) {

    /**
     * Renders the complete EditDocument at FULL original image resolution and exports to MediaStore.
     */
    suspend fun exportImage(
        document: EditDocument,
        sourceBitmap: Bitmap? = null,
        format: ExportFormat = ExportFormat.JPEG,
        quality: ExportQuality = ExportQuality.HIGH
    ): Uri? = withContext(Dispatchers.IO) {
        try {
            // 1. Load full resolution original bitmap if not supplied
            val rawBitmap = sourceBitmap ?: loadFullBitmap(document.originalImagePath) ?: return@withContext null

            // 2. Transform: Rotation & Aspect Ratio Crop
            val transformedBitmap = applyTransformations(rawBitmap, document.rotateDegrees, document.cropAspectRatio)

            // 3. Filter & Adjustments Pipeline
            val preset = FilterCatalog.getFilterById(document.filterId) ?: FilterCatalog.filters.first()
            val filteredBitmap = filterEngine.applyFilter(transformedBitmap, preset, document.filterIntensity)
            val adjustedBitmap = filterEngine.applyAdjustments(filteredBitmap, document.adjustments, 1.0f)

            // 4. Film Border Overlay
            val borderedBitmap = if (document.borderId != null) {
                filmBorderRenderer.applyBorder(adjustedBitmap, document.borderConfig)
            } else {
                adjustedBitmap
            }

            // 5. Date Stamp & Metadata Overlay
            val finalBitmap = if (document.dateStampConfig.enabled) {
                dateStampRenderer.applyDateStamp(borderedBitmap, document.dateStampConfig)
            } else {
                borderedBitmap
            }

            // 6. Write final bitmap to MediaStore
            val exportedUri = writeToMediaStore(finalBitmap, format, quality)

            // 7. Embed EXIF metadata if Uri was created
            exportedUri?.let { uri ->
                embedExifData(uri, document)
            }

            exportedUri
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Saves a high-resolution Bitmap directly to the device MediaStore gallery (Pictures/LUMORA).
     */
    suspend fun saveImageToGallery(
        bitmap: Bitmap,
        format: ExportFormat = ExportFormat.JPEG,
        quality: ExportQuality = ExportQuality.HIGH
    ): Uri? = withContext(Dispatchers.IO) {
        writeToMediaStore(bitmap, format, quality)
    }

    private fun loadFullBitmap(path: String): Bitmap? {
        return try {
            val file = File(path)
            if (file.exists()) {
                BitmapFactory.decodeFile(file.absolutePath)
            } else {
                val uri = Uri.parse(path)
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun applyTransformations(src: Bitmap, rotateDegrees: Float, cropAspectRatio: Float?): Bitmap {
        var result = src

        // Apply Rotation
        if (rotateDegrees != 0f) {
            val matrix = Matrix().apply { postRotate(rotateDegrees) }
            result = Bitmap.createBitmap(result, 0, 0, result.width, result.height, matrix, true)
        }

        // Apply Aspect Ratio Crop
        if (cropAspectRatio != null && cropAspectRatio > 0f) {
            val srcRatio = result.width.toFloat() / result.height.toFloat()
            if (Math.abs(srcRatio - cropAspectRatio) > 0.01f) {
                val targetW: Int
                val targetH: Int
                if (srcRatio > cropAspectRatio) {
                    targetH = result.height
                    targetW = (targetH * cropAspectRatio).toInt().coerceIn(1, result.width)
                } else {
                    targetW = result.width
                    targetH = (targetW / cropAspectRatio).toInt().coerceIn(1, result.height)
                }
                val startX = (result.width - targetW) / 2
                val startY = (result.height - targetH) / 2
                result = Bitmap.createBitmap(result, startX, startY, targetW, targetH)
            }
        }

        return result
    }

    private fun writeToMediaStore(
        bitmap: Bitmap,
        format: ExportFormat,
        quality: ExportQuality
    ): Uri? {
        val resolver = context.contentResolver
        val filename = "LUMORA_${System.currentTimeMillis()}.${format.extension}"

        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, format.mimeType)
            put(MediaStore.Images.Media.DATE_ADDED, System.currentTimeMillis() / 1000)
            put(MediaStore.Images.Media.DATE_TAKEN, System.currentTimeMillis())

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/LUMORA")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues) ?: return null

        try {
            resolver.openOutputStream(uri)?.use { outputStream ->
                bitmap.compress(format.compressFormat, quality.qualityInt, outputStream)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
            }

            return uri
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            return null
        }
    }

    private fun embedExifData(uri: Uri, document: EditDocument) {
        try {
            context.contentResolver.openFileDescriptor(uri, "rw")?.use { pfd ->
                val exif = ExifInterface(pfd.fileDescriptor)
                val dateFormat = SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US)
                exif.setAttribute(ExifInterface.TAG_DATETIME, dateFormat.format(Date()))
                exif.setAttribute(ExifInterface.TAG_MAKE, "LUMORA")
                exif.setAttribute(
                    ExifInterface.TAG_MODEL,
                    document.dateStampConfig.metadata.model ?: "LUMORA Analog Camera"
                )
                exif.setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL.toString())
                exif.saveAttributes()
            }
        } catch (e: Exception) {
            // Non-fatal if EXIF cannot be written
        }
    }
}
