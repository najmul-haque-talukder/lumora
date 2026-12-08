package com.example.lumora.core.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.util.Range
import androidx.camera.core.AspectRatio
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceOrientedMeteringPointFactory
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.lumora.data.model.AspectRatioOption
import com.example.lumora.data.model.FlashMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class CameraManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private var cameraProvider: ProcessCameraProvider? = null
    private var camera: Camera? = null
    private var preview: Preview? = null
    private var imageCapture: ImageCapture? = null
    private val executor: Executor = Executors.newSingleThreadExecutor()

    var currentLensFacing: Int = CameraSelector.LENS_FACING_BACK
        private set

    var currentFlashMode: FlashMode = FlashMode.OFF
        private set

    var currentAspectRatio: AspectRatioOption = AspectRatioOption.RATIO_4_3
        private set

    /**
     * Initializes CameraX provider asynchronously.
     */
    suspend fun getCameraProvider(): ProcessCameraProvider = suspendCancellableCoroutine { continuation ->
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                cameraProvider = provider
                continuation.resume(provider)
            } catch (e: Exception) {
                continuation.resumeWithException(e)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    /**
     * Binds CameraX Preview and ImageCapture to the given LifecycleOwner and PreviewView.
     */
    suspend fun bindCamera(
        previewView: PreviewView,
        lifecycleOwner: LifecycleOwner,
        lensFacing: Int = currentLensFacing,
        flashMode: FlashMode = currentFlashMode,
        aspectRatio: AspectRatioOption = currentAspectRatio
    ) {
        currentLensFacing = lensFacing
        currentFlashMode = flashMode
        currentAspectRatio = aspectRatio

        val provider = cameraProvider ?: getCameraProvider()

        val cameraSelector = CameraSelector.Builder()
            .requireLensFacing(lensFacing)
            .build()

        val targetAspectRatio = when (aspectRatio) {
            AspectRatioOption.RATIO_16_9, AspectRatioOption.RATIO_FULL -> AspectRatio.RATIO_16_9
            else -> AspectRatio.RATIO_4_3
        }

        preview = Preview.Builder()
            .setTargetAspectRatio(targetAspectRatio)
            .build()
            .also {
                it.surfaceProvider = previewView.surfaceProvider
            }

        val captureMode = ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY
        val imageCaptureBuilder = ImageCapture.Builder()
            .setCaptureMode(captureMode)
            .setTargetAspectRatio(targetAspectRatio)

        when (flashMode) {
            FlashMode.ON -> imageCaptureBuilder.setFlashMode(ImageCapture.FLASH_MODE_ON)
            FlashMode.AUTO -> imageCaptureBuilder.setFlashMode(ImageCapture.FLASH_MODE_AUTO)
            FlashMode.OFF, FlashMode.TORCH -> imageCaptureBuilder.setFlashMode(ImageCapture.FLASH_MODE_OFF)
        }

        imageCapture = imageCaptureBuilder.build()

        try {
            provider.unbindAll()
            camera = provider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                imageCapture
            )

            // Enable torch if FlashMode is TORCH
            val enableTorch = (flashMode == FlashMode.TORCH)
            camera?.cameraControl?.enableTorch(enableTorch)

        } catch (e: Exception) {
            e.printStackTrace()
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

    fun getExposureRange(): Range<Int>? {
        return camera?.cameraInfo?.exposureState?.exposureCompensationRange
    }

    fun setExposureCompensation(index: Int) {
        camera?.cameraControl?.setExposureCompensationIndex(index)
    }

    /**
     * Triggers tap-to-focus and metering action at specified preview coordinates.
     */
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

    /**
     * Takes a high-resolution photo asynchronously and returns the rotated Bitmap.
     */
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
