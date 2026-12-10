package com.example.lumora.core.camera

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.hardware.camera2.CaptureRequest
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.util.Range
import androidx.camera.camera2.interop.Camera2Interop
import androidx.camera.core.AspectRatio
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceOrientedMeteringPointFactory
import androidx.camera.core.UseCase
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.lumora.core.filter.VideoFilterProcessor
import com.example.lumora.data.model.AspectRatioOption
import com.example.lumora.data.model.FilterPreset
import com.example.lumora.data.model.FlashMode
import com.example.lumora.data.model.VideoFrameRate
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

enum class CameraMode {
    PHOTO, VIDEO
}

@Singleton
class CameraManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val videoFilterProcessor: VideoFilterProcessor
) {

    private var cameraProvider: ProcessCameraProvider? = null
    private var camera: Camera? = null
    private var preview: Preview? = null
    private var imageCapture: ImageCapture? = null
    private var videoCapture: VideoCapture<Recorder>? = null
    private var activeRecording: Recording? = null
    private val executor: Executor = Executors.newSingleThreadExecutor()

    var currentLensFacing: Int = CameraSelector.LENS_FACING_BACK
        private set

    var currentFlashMode: FlashMode = FlashMode.OFF
        private set

    var currentAspectRatio: AspectRatioOption = AspectRatioOption.RATIO_4_3
        private set

    var currentCameraMode: CameraMode = CameraMode.PHOTO
        private set

    var currentVideoFrameRate: VideoFrameRate = VideoFrameRate.FPS_24
        private set

    /**
     * Initializes CameraX provider asynchronously.
     */
    suspend fun getCameraProvider(): ProcessCameraProvider {
        cameraProvider?.let { return it }
        return suspendCancellableCoroutine { continuation ->
            val providerFuture = ProcessCameraProvider.getInstance(context)
            providerFuture.addListener({
                try {
                    val provider = providerFuture.get()
                    cameraProvider = provider
                    if (continuation.isActive) {
                        continuation.resume(provider)
                    }
                } catch (e: Exception) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(e)
                    }
                }
            }, ContextCompat.getMainExecutor(context))
        }
    }

    /**
     * Binds CameraX Preview, ImageCapture, and VideoCapture to the given LifecycleOwner and PreviewView.
     */
    suspend fun bindCamera(
        previewView: PreviewView,
        lifecycleOwner: LifecycleOwner,
        lensFacing: Int = currentLensFacing,
        flashMode: FlashMode = currentFlashMode,
        aspectRatio: AspectRatioOption = currentAspectRatio,
        cameraMode: CameraMode = currentCameraMode,
        videoFrameRate: VideoFrameRate = currentVideoFrameRate
    ) = withContext(Dispatchers.Main) {
        currentFlashMode = flashMode
        currentAspectRatio = aspectRatio
        currentCameraMode = cameraMode
        currentVideoFrameRate = videoFrameRate

        val provider = cameraProvider ?: getCameraProvider()

        var requestedLensFacing = lensFacing
        var cameraSelector = CameraSelector.Builder()
            .requireLensFacing(requestedLensFacing)
            .build()

        if (!provider.hasCamera(cameraSelector)) {
            val fallbackLensFacing = if (requestedLensFacing == CameraSelector.LENS_FACING_BACK) {
                CameraSelector.LENS_FACING_FRONT
            } else {
                CameraSelector.LENS_FACING_BACK
            }

            val fallbackSelector = CameraSelector.Builder()
                .requireLensFacing(fallbackLensFacing)
                .build()

            if (provider.hasCamera(fallbackSelector)) {
                cameraSelector = fallbackSelector
                requestedLensFacing = fallbackLensFacing
            } else {
                val availableInfo = provider.availableCameraInfos.firstOrNull()
                if (availableInfo != null) {
                    cameraSelector = availableInfo.cameraSelector
                }
            }
        }
        currentLensFacing = requestedLensFacing

        val targetAspectRatio = when (aspectRatio) {
            AspectRatioOption.RATIO_16_9, AspectRatioOption.RATIO_FULL, AspectRatioOption.RATIO_2_39_1 -> AspectRatio.RATIO_16_9
            else -> AspectRatio.RATIO_4_3
        }

        // Preview setup with Video / Preview Stabilization support via CameraX and Camera2Interop
        val previewBuilder = Preview.Builder()
            .setTargetAspectRatio(targetAspectRatio)

        // CameraX high-level preview stabilization (if supported by CameraX API on runtime)
        try {
            val method = previewBuilder::class.java.getMethod("setPreviewStabilizationMode", Int::class.javaPrimitiveType)
            method.invoke(previewBuilder, 1) // 1 = STABILIZATION_MODE_ON
        } catch (_: Exception) {
            // High-level method fallback to Camera2Interop below
        }

        try {
            val previewExtender = Camera2Interop.Extender(previewBuilder)
            val stabMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE_PREVIEW_STABILIZATION
            } else {
                CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE_ON
            }
            previewExtender.setCaptureRequestOption(
                CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE,
                stabMode
            )
            previewExtender.setCaptureRequestOption(
                CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE,
                CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE_ON
            )
            val fpsRange = android.util.Range(videoFrameRate.fps, videoFrameRate.fps)
            previewExtender.setCaptureRequestOption(
                CaptureRequest.CONTROL_AE_TARGET_FPS_RANGE,
                fpsRange
            )
        } catch (e: Exception) {
            Log.w("CameraManager", "Preview stabilization options not supported on hardware", e)
        }

        preview = previewBuilder
            .build()
            .also { p ->
                p.setSurfaceProvider(ContextCompat.getMainExecutor(context), previewView.surfaceProvider)
            }

        // Image Capture setup with zero shutter lag (CAPTURE_MODE_MINIMIZE_LATENCY)
        val captureMode = ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
        val imageCaptureBuilder = ImageCapture.Builder()
            .setCaptureMode(captureMode)
            .setTargetAspectRatio(targetAspectRatio)

        when (flashMode) {
            FlashMode.ON -> imageCaptureBuilder.setFlashMode(ImageCapture.FLASH_MODE_ON)
            FlashMode.AUTO -> imageCaptureBuilder.setFlashMode(ImageCapture.FLASH_MODE_AUTO)
            FlashMode.OFF, FlashMode.TORCH -> imageCaptureBuilder.setFlashMode(ImageCapture.FLASH_MODE_OFF)
        }
        imageCapture = imageCaptureBuilder.build()

        // Video Capture setup with Video Stabilization support via CameraX and Camera2Interop
        val recorder = Recorder.Builder()
            .setQualitySelector(QualitySelector.from(Quality.HIGHEST, FallbackStrategy.higherQualityOrLowerThan(Quality.SD)))
            .build()

        val videoCaptureBuilder = VideoCapture.Builder(recorder)

        // CameraX high-level video stabilization (if supported by CameraX API on runtime)
        try {
            val method = videoCaptureBuilder::class.java.getMethod("setVideoStabilizationMode", Int::class.javaPrimitiveType)
            method.invoke(videoCaptureBuilder, 1) // 1 = STABILIZATION_MODE_ON
        } catch (_: Exception) {
            // High-level method fallback to Camera2Interop below
        }

        try {
            val videoExtender = Camera2Interop.Extender(videoCaptureBuilder)
            videoExtender.setCaptureRequestOption(
                CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE,
                CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE_ON
            )
            videoExtender.setCaptureRequestOption(
                CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE,
                CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE_ON
            )
            val fpsRange = android.util.Range(videoFrameRate.fps, videoFrameRate.fps)
            videoExtender.setCaptureRequestOption(
                CaptureRequest.CONTROL_AE_TARGET_FPS_RANGE,
                fpsRange
            )
        } catch (e: Exception) {
            Log.w("CameraManager", "Video stabilization options not supported on hardware", e)
        }
        videoCapture = videoCaptureBuilder.build()

        try {
            provider.unbindAll()

            // Bind VideoCapture directly with Preview and ImageCapture on cameraProvider
            val useCases = mutableListOf<UseCase>(preview!!)
            if (imageCapture != null) useCases.add(imageCapture!!)
            if (videoCapture != null) useCases.add(videoCapture!!)

            camera = provider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                *useCases.toTypedArray()
            )

            // Enable torch if FlashMode is TORCH
            val enableTorch = (flashMode == FlashMode.TORCH)
            camera?.cameraControl?.enableTorch(enableTorch)

        } catch (e: Exception) {
            Log.e("CameraManager", "Error binding all camera use cases, attempting fallback", e)
            try {
                provider.unbindAll()
                val fallbackUseCases = mutableListOf<UseCase>(preview!!)
                if (cameraMode == CameraMode.PHOTO) {
                    if (imageCapture != null) fallbackUseCases.add(imageCapture!!)
                } else {
                    if (videoCapture != null) fallbackUseCases.add(videoCapture!!)
                }
                camera = provider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    *fallbackUseCases.toTypedArray()
                )
            } catch (fallbackEx: Exception) {
                Log.e("CameraManager", "Fallback binding failed", fallbackEx)
            }
        }
    }

    fun setFlashMode(flashMode: FlashMode) {
        currentFlashMode = flashMode
        val modeInt = when (flashMode) {
            FlashMode.ON -> ImageCapture.FLASH_MODE_ON
            FlashMode.AUTO -> ImageCapture.FLASH_MODE_AUTO
            FlashMode.OFF, FlashMode.TORCH -> ImageCapture.FLASH_MODE_OFF
        }
        imageCapture?.flashMode = modeInt
        camera?.cameraControl?.enableTorch(flashMode == FlashMode.TORCH)
    }

    fun setVideoFrameRate(frameRate: VideoFrameRate) {
        currentVideoFrameRate = frameRate
    }

    fun getExposureRange(): Range<Int>? {
        return camera?.cameraInfo?.exposureState?.exposureCompensationRange
    }

    fun setExposureCompensation(index: Int) {
        camera?.cameraControl?.setExposureCompensationIndex(index)
    }

    /**
     * Controls hardware zoom ratio.
     */
    fun setZoomRatio(zoomRatio: Float): Float {
        val cam = camera ?: return zoomRatio
        val zoomState = cam.cameraInfo.zoomState.value
        val minZoom = zoomState?.minZoomRatio ?: 0.5f
        val maxZoom = zoomState?.maxZoomRatio ?: 5.0f
        val clamped = zoomRatio.coerceIn(minZoom, maxZoom)
        cam.cameraControl.setZoomRatio(clamped)
        return clamped
    }

    fun focusAndMetering(x: Float, y: Float, width: Int, height: Int, onComplete: (Boolean) -> Unit = {}) {
        val camControl = camera?.cameraControl ?: run {
            onComplete(false)
            return
        }

        if (width <= 0 || height <= 0) {
            onComplete(false)
            return
        }

        val factory = SurfaceOrientedMeteringPointFactory(width.toFloat(), height.toFloat())
        val point = factory.createPoint(x, y)
        val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE)
            .setAutoCancelDuration(3, TimeUnit.SECONDS)
            .build()

        val future = camControl.startFocusAndMetering(action)
        future.addListener({
            try {
                val result = future.get()
                onComplete(result.isFocusSuccessful)
            } catch (e: Exception) {
                onComplete(false)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun takePhoto(
        onPhotoCaptured: (Bitmap) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val capture = imageCapture ?: run {
            onError(IllegalStateException("ImageCapture is not initialized"))
            return
        }

        capture.takePicture(
            executor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    try {
                        val bitmap = imageProxyToBitmap(image)
                        image.close()
                        onPhotoCaptured(bitmap)
                    } catch (e: Exception) {
                        image.close()
                        onError(e)
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    onError(exception)
                }
            }
        )
    }

    /**
     * Starts video recording using CameraX VideoCapture and Recorder.
     * Output options configured with MediaStoreOutputOptions writing to Movies/LUMORA.
     */
    fun startRecording(
        outputFile: File,
        filterPreset: FilterPreset? = null,
        filterIntensity: Float = 1.0f,
        glowIntensity: Float = 0.0f,
        isAudioMuted: Boolean = false,
        onVideoSaved: (File) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val vCapture = videoCapture ?: run {
            onError(IllegalStateException("VideoCapture is not initialized"))
            return
        }

        val filename = "LUMORA_${System.currentTimeMillis()}.mp4"
        val contentValues = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, filename)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.DATE_ADDED, System.currentTimeMillis() / 1000)
            put(MediaStore.Video.Media.DATE_TAKEN, System.currentTimeMillis())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/LUMORA")
            }
        }

        val mediaStoreOutputOptions = MediaStoreOutputOptions.Builder(
            context.contentResolver,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        )
            .setContentValues(contentValues)
            .build()

        var pendingRecording = vCapture.output.prepareRecording(context, mediaStoreOutputOptions)

        if (!isAudioMuted && ContextCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            try {
                pendingRecording = pendingRecording.withAudioEnabled()
            } catch (e: SecurityException) {
                Log.w("CameraManager", "Record audio permission check security exception", e)
            }
        }

        activeRecording = pendingRecording.start(ContextCompat.getMainExecutor(context)) { event ->
            when (event) {
                is VideoRecordEvent.Finalize -> {
                    val isSuccess = !event.hasError()
                    if (isSuccess) {
                        CoroutineScope(Dispatchers.IO).launch {
                            val outputUri = event.outputResults.outputUri
                            var savedPath: String? = null
                            if (outputUri != Uri.EMPTY) {
                                try {
                                    val projection = arrayOf(MediaStore.Video.Media.DATA)
                                    val cursor = context.contentResolver.query(outputUri, projection, null, null, null)
                                    cursor?.use {
                                        if (it.moveToFirst()) {
                                            val idx = it.getColumnIndex(MediaStore.Video.Media.DATA)
                                            if (idx != -1) {
                                                savedPath = it.getString(idx)
                                            }
                                        }
                                    }
                                } catch (e: Exception) {
                                    Log.w("CameraManager", "Could not query DATA column for uri $outputUri", e)
                                }
                            }

                            val finalPath = savedPath ?: outputFile.absolutePath
                            val savedFile = File(finalPath)

                            if (filterPreset != null && savedFile.exists() && savedFile.length() > 0) {
                                val tempFiltered = File(context.cacheDir, "lumora_filtered_${System.currentTimeMillis()}.mp4")
                                val processed = videoFilterProcessor.processVideo(
                                    inputFile = savedFile,
                                    outputFile = tempFiltered,
                                    preset = filterPreset,
                                    filterIntensity = filterIntensity,
                                    glowIntensity = glowIntensity
                                )
                                if (processed && tempFiltered.exists() && tempFiltered.length() > 0) {
                                    var writtenToUri = false
                                    if (outputUri != Uri.EMPTY) {
                                        try {
                                            context.contentResolver.openOutputStream(outputUri, "wt")?.use { out ->
                                                tempFiltered.inputStream().use { input ->
                                                    input.copyTo(out)
                                                }
                                                writtenToUri = true
                                            }
                                        } catch (e: Exception) {
                                            Log.w("CameraManager", "Failed to write filtered video via ContentResolver openOutputStream", e)
                                        }
                                    }
                                    if (!writtenToUri) {
                                        try {
                                            tempFiltered.copyTo(savedFile, overwrite = true)
                                        } catch (e: Exception) {
                                            Log.w("CameraManager", "Failed to copy filtered video to file path", e)
                                        }
                                    }
                                    tempFiltered.delete()
                                }
                            }

                            // Scan file so it is immediately indexed by the native Gallery app
                            MediaScannerConnection.scanFile(
                                context,
                                arrayOf(finalPath),
                                arrayOf("video/mp4")
                            ) { path, uri ->
                                Log.d("CameraManager", "MediaScanner indexed video: $path -> $uri")
                            }

                            withContext(Dispatchers.Main) {
                                onVideoSaved(savedFile)
                            }
                        }
                    } else {
                        activeRecording?.close()
                        activeRecording = null
                        val cause = event.cause
                        onError(cause as? Exception ?: RuntimeException("Video recording finalized with error code: ${event.error}"))
                    }
                }
            }
        }
    }

    /**
     * Stops active video recording session.
     */
    fun stopRecording() {
        activeRecording?.stop()
        activeRecording = null
    }

    fun isRecording(): Boolean = activeRecording != null

    private fun imageProxyToBitmap(image: ImageProxy): Bitmap {
        val buffer = image.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        val rotation = image.imageInfo.rotationDegrees
        return if (rotation != 0) {
            val matrix = Matrix()
            matrix.postRotate(rotation.toFloat())
            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            if (rotated != bitmap) bitmap.recycle()
            rotated
        } else {
            bitmap
        }
    }
}
