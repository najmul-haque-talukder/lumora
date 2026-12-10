package com.example.lumora.core.filter

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.Shader
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.os.Build
import android.util.Log
import com.example.lumora.data.model.FilterPreset
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

@Singleton
class VideoFilterProcessor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val filterEngine: FilterEngine
) {

    /**
     * Applies active filter color matrix / parameters (exposure, brightness, contrast, saturation,
     * temperature, tint, color grading, glow, vignette, light leak) to a recorded MP4 video output file.
     * Processed asynchronously in background thread with zero redundant frame allocations.
     * Falls back gracefully if hardware re-encoding is unsupported on device.
     */
    suspend fun processVideo(
        inputFile: File,
        outputFile: File,
        preset: FilterPreset,
        filterIntensity: Float = 1.0f,
        glowIntensity: Float = 0.0f
    ): Boolean = withContext(Dispatchers.IO) {
        if (!inputFile.exists() || inputFile.length() == 0L) return@withContext false

        var retriever: MediaMetadataRetriever? = null
        var extractor: MediaExtractor? = null
        var encoder: MediaCodec? = null
        var muxer: MediaMuxer? = null

        try {
            val blendedParams = filterEngine.calculateBlendedParameters(preset.parameters, filterIntensity)
            val finalParams = if (glowIntensity > 0f) {
                blendedParams.copy(glow = maxOf(blendedParams.glow, glowIntensity))
            } else {
                blendedParams
            }

            val androidCm = filterEngine.createColorMatrix(finalParams)
            if (androidCm.array.isEmpty()) return@withContext false

            retriever = MediaMetadataRetriever()
            retriever.setDataSource(inputFile.absolutePath)

            val widthStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
            val heightStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val rotationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)

            val rawWidth = widthStr?.toIntOrNull() ?: 1080
            val rawHeight = heightStr?.toIntOrNull() ?: 1920
            val durationMs = durationStr?.toLongOrNull() ?: 0L
            val rotation = rotationStr?.toIntOrNull() ?: 0

            if (durationMs <= 0L) {
                return@withContext false
            }

            // Swap dimensions if rotation is 90 or 270 degrees
            val (origW, origH) = if (rotation == 90 || rotation == 270) {
                Pair(rawHeight, rawWidth)
            } else {
                Pair(rawWidth, rawHeight)
            }

            // Ensure even dimensions required by H.264 video encoder
            val width = if (origW % 2 != 0) origW - 1 else origW
            val height = if (origH % 2 != 0) origH - 1 else origH

            val frameRate = 30
            val frameIntervalUs = 1_000_000L / frameRate
            val durationUs = durationMs * 1000L

            // 1. Prepare MediaCodec Encoder
            val outputFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, 6_000_000)
                setInteger(MediaFormat.KEY_FRAME_RATE, frameRate)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }

            encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            encoder.configure(outputFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val inputSurface = encoder.createInputSurface()
            encoder.start()

            // 2. Prepare Audio Track setup from input file
            extractor = MediaExtractor()
            extractor.setDataSource(inputFile.absolutePath)
            var audioTrackIndex = -1
            var audioFormat: MediaFormat? = null

            for (i in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    audioFormat = format
                    break
                }
            }

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var muxerVideoTrack = -1
            var muxerAudioTrack = -1
            var isMuxerStarted = false

            if (audioTrackIndex >= 0 && audioFormat != null) {
                muxerAudioTrack = muxer.addTrack(audioFormat)
            }

            val bufferInfo = MediaCodec.BufferInfo()

            // Filter paint using GPU ColorMatrix
            val filterPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(androidCm.array)
            }

            // Optional Vignette paint overlay
            val vignettePaint = if (finalParams.vignette > 0.001f) {
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    val radius = maxOf(max(width, height) * 0.75f, 1f)
                    shader = RadialGradient(
                        width / 2f, height / 2f, radius,
                        intArrayOf(Color.TRANSPARENT, Color.BLACK),
                        floatArrayOf(0.4f, 1.0f),
                        Shader.TileMode.CLAMP
                    )
                    xfermode = PorterDuffXfermode(PorterDuff.Mode.MULTIPLY)
                    alpha = (finalParams.vignette * 220).toInt().coerceIn(0, 255)
                }
            } else null

            // Optional Light Leak paint overlay
            val lightLeakPaint = if (finalParams.lightLeak > 0.001f) {
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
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
                    alpha = (finalParams.lightLeak * 230).toInt().coerceIn(0, 255)
                }
            } else null

            val dstRect = Rect(0, 0, width, height)

            fun drainEncoder(endOfStream: Boolean, currentPtsUs: Long) {
                if (endOfStream) {
                    try {
                        encoder.signalEndOfInputStream()
                    } catch (_: Exception) {}
                }
                val timeoutUs = if (endOfStream) 10_000L else 1_000L
                while (true) {
                    val encoderStatus = encoder.dequeueOutputBuffer(bufferInfo, timeoutUs)
                    if (encoderStatus == MediaCodec.INFO_TRY_AGAIN_LATER) {
                        if (!endOfStream) break
                    } else if (encoderStatus == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        if (isMuxerStarted) {
                            throw RuntimeException("Format changed twice")
                        }
                        val newFormat = encoder.outputFormat
                        muxerVideoTrack = muxer.addTrack(newFormat)
                        muxer.start()
                        isMuxerStarted = true
                    } else if (encoderStatus >= 0) {
                        val encodedData = encoder.getOutputBuffer(encoderStatus)
                        if (encodedData != null && bufferInfo.size > 0 && isMuxerStarted) {
                            encodedData.position(bufferInfo.offset)
                            encodedData.limit(bufferInfo.offset + bufferInfo.size)
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                                bufferInfo.presentationTimeUs = currentPtsUs
                            }
                            muxer.writeSampleData(muxerVideoTrack, encodedData, bufferInfo)
                        }
                        encoder.releaseOutputBuffer(encoderStatus, false)
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            break
                        }
                    }
                }
            }

            // 3. Render filtered frames onto encoder inputSurface
            var currentUs = 0L
            var frameIndex = 0L

            while (currentUs < durationUs) {
                var frameBitmap = retriever.getFrameAtTime(currentUs, MediaMetadataRetriever.OPTION_CLOSEST)
                if (frameBitmap == null) {
                    frameBitmap = retriever.getFrameAtTime(currentUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                }

                if (frameBitmap != null) {
                    val targetPtsUs = frameIndex * frameIntervalUs
                    val canvas: Canvas? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        try {
                            inputSurface.lockHardwareCanvas()
                        } catch (e: Exception) {
                            inputSurface.lockCanvas(null)
                        }
                    } else {
                        inputSurface.lockCanvas(null)
                    }

                    if (canvas != null) {
                        try {
                            val bmpWidth = frameBitmap.width
                            val bmpHeight = frameBitmap.height
                            val srcRect = Rect(0, 0, bmpWidth, bmpHeight)

                            if (bmpWidth == width && bmpHeight == height) {
                                canvas.drawBitmap(frameBitmap, srcRect, dstRect, filterPaint)
                            } else if (rotation != 0) {
                                canvas.save()
                                when (rotation) {
                                    90 -> {
                                        canvas.translate(width.toFloat(), 0f)
                                        canvas.rotate(90f)
                                    }
                                    180 -> {
                                        canvas.translate(width.toFloat(), height.toFloat())
                                        canvas.rotate(180f)
                                    }
                                    270 -> {
                                        canvas.translate(0f, height.toFloat())
                                        canvas.rotate(270f)
                                    }
                                }
                                val unrotatedDst = Rect(0, 0, bmpWidth, bmpHeight)
                                canvas.drawBitmap(frameBitmap, srcRect, unrotatedDst, filterPaint)
                                canvas.restore()
                            } else {
                                canvas.drawBitmap(frameBitmap, srcRect, dstRect, filterPaint)
                            }

                            if (vignettePaint != null) {
                                canvas.drawRect(dstRect, vignettePaint)
                            }

                            if (lightLeakPaint != null) {
                                canvas.drawRect(dstRect, lightLeakPaint)
                            }
                        } finally {
                            inputSurface.unlockCanvasAndPost(canvas)
                        }
                    }
                    frameBitmap.recycle()

                    drainEncoder(endOfStream = false, currentPtsUs = targetPtsUs)
                    frameIndex++
                }
                currentUs += frameIntervalUs
            }

            drainEncoder(endOfStream = true, currentPtsUs = frameIndex * frameIntervalUs)

            // 4. Mux audio track if present
            if (audioTrackIndex >= 0 && muxerAudioTrack >= 0 && isMuxerStarted) {
                extractor.selectTrack(audioTrackIndex)
                val bufferSize = 64 * 1024
                val buffer = ByteBuffer.allocate(bufferSize)
                val audioBufferInfo = MediaCodec.BufferInfo()

                while (true) {
                    audioBufferInfo.offset = 0
                    audioBufferInfo.size = extractor.readSampleData(buffer, 0)
                    if (audioBufferInfo.size < 0) break
                    audioBufferInfo.presentationTimeUs = extractor.sampleTime

                    val sampleFlags = extractor.sampleFlags
                    var flags = 0
                    if ((sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
                        flags = flags or MediaCodec.BUFFER_FLAG_KEY_FRAME
                    }
                    audioBufferInfo.flags = flags

                    muxer.writeSampleData(muxerAudioTrack, buffer, audioBufferInfo)
                    extractor.advance()
                }
                extractor.unselectTrack(audioTrackIndex)
            }

            true
        } catch (e: Exception) {
            Log.e("VideoFilterProcessor", "Error applying filter to video frames, falling back to original video", e)
            if (outputFile.exists()) outputFile.delete()
            false
        } finally {
            try { encoder?.stop() } catch (_: Exception) {}
            try { encoder?.release() } catch (_: Exception) {}
            try { muxer?.stop() } catch (_: Exception) {}
            try { muxer?.release() } catch (_: Exception) {}
            try { extractor?.release() } catch (_: Exception) {}
            try { retriever?.release() } catch (_: Exception) {}
        }
    }
}
