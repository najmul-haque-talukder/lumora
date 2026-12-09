package com.example.lumora.ui.camera

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.util.Range
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.FlashAuto
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Grid3x3
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MicOff
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Timer10
import androidx.compose.material.icons.outlined.Timer3
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorMatrixColorFilter
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.lumora.core.camera.CameraManager
import com.example.lumora.core.camera.CameraMode
import com.example.lumora.core.filter.FilterEngine
import com.example.lumora.data.model.AspectRatioOption
import com.example.lumora.data.model.FlashMode
import com.example.lumora.data.model.GridOverlayType
import com.example.lumora.data.model.TimerOption
import com.example.lumora.data.model.VideoFrameRate
import com.example.lumora.ui.theme.IbmPlexSansCondensed
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun CameraScreen(
    viewModel: CameraViewModel,
    cameraManager: CameraManager,
    filterEngine: FilterEngine,
    onNavigateToGallery: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onPhotoCapturedNav: (String) -> Unit = {},
    onNavigateToFilmRoll: () -> Unit = {}
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasCameraPermission = permissions[Manifest.permission.CAMERA] == true
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasCameraPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (!hasCameraPermission) {
        CameraPermissionRequestScreen(
            onRequestPermission = {
                permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
            }
        )
    } else {
        CameraContent(
            viewModel = viewModel,
            cameraManager = cameraManager,
            filterEngine = filterEngine,
            onNavigateToGallery = onNavigateToGallery,
            onNavigateToSettings = onNavigateToSettings,
            onPhotoCapturedNav = onPhotoCapturedNav,
            onNavigateToFilmRoll = onNavigateToFilmRoll
        )
    }
}

@Composable
fun CameraContent(
    viewModel: CameraViewModel,
    cameraManager: CameraManager,
    filterEngine: FilterEngine,
    onNavigateToGallery: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onPhotoCapturedNav: (String) -> Unit,
    onNavigateToFilmRoll: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()

    var previewView: PreviewView? by remember { mutableStateOf(null) }
    var previewSize by remember { mutableStateOf(IntSize.Zero) }

    // Rebind camera when lens, aspect ratio, flash mode, cameraMode, previewView, or lifecycle state updates
    LaunchedEffect(uiState.lensFacing, uiState.aspectRatio, uiState.flashMode, uiState.cameraMode, previewView, lifecycleState) {
        if (lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) {
            previewView?.let { pView ->
                cameraManager.bindCamera(
                    previewView = pView,
                    lifecycleOwner = lifecycleOwner,
                    lensFacing = uiState.lensFacing,
                    flashMode = uiState.flashMode,
                    aspectRatio = uiState.aspectRatio,
                    cameraMode = uiState.cameraMode
                )
                val range = cameraManager.getExposureRange()
                viewModel.updateExposureRange(range)
            }
        }
    }

    val accentGold = Color(0xFFD6A15D)
    val darkBackground = Color(0xFF101010)

    val containerAspectRatio = when (uiState.aspectRatio) {
        AspectRatioOption.RATIO_4_3 -> 3f / 4f
        AspectRatioOption.RATIO_16_9 -> 9f / 16f
        AspectRatioOption.RATIO_2_39_1 -> 1f / 2.39f
        AspectRatioOption.RATIO_1_1 -> 1f
        AspectRatioOption.RATIO_FULL -> 0f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(darkBackground)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Toolbar Controls
            CameraTopBar(
                flashMode = uiState.flashMode,
                timerOption = uiState.timerOption,
                gridType = uiState.gridOverlayType,
                aspectRatio = uiState.aspectRatio,
                videoFrameRate = uiState.videoFrameRate,
                showExposureSlider = uiState.showExposureSlider,
                cameraMode = uiState.cameraMode,
                isAudioMuted = uiState.isAudioMuted,
                accentColor = accentGold,
                onFlashClick = {
                    viewModel.cycleFlashMode()
                    cameraManager.setFlashMode(uiState.flashMode)
                },
                onTimerClick = { viewModel.cycleTimer() },
                onGridClick = { viewModel.cycleGridOverlay() },
                onAspectRatioClick = { viewModel.cycleAspectRatio() },
                onFrameRateClick = { viewModel.cycleVideoFrameRate(cameraManager) },
                onExposureClick = { viewModel.toggleExposureSlider() },
                onMuteClick = { viewModel.toggleAudioMute() },
                onSettingsClick = onNavigateToSettings
            )

            // Main Preview Container with Aspect Ratio
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val previewModifier = if (containerAspectRatio > 0f) {
                    Modifier
                        .aspectRatio(containerAspectRatio)
                        .clip(RoundedCornerShape(16.dp))
                } else {
                    Modifier.fillMaxSize()
                }

                Box(
                    modifier = previewModifier
                        .onGloballyPositioned { layoutCoordinates ->
                            previewSize = layoutCoordinates.size
                        }
                        .pointerInput(Unit) {
                            detectTransformGestures { _, _, zoom, _ ->
                                if (zoom != 1f) {
                                    viewModel.onPinchZoom(zoom, cameraManager)
                                }
                            }
                        }
                        .pointerInput(previewSize) {
                            detectTapGestures { offset ->
                                if (previewSize.width > 0 && previewSize.height > 0) {
                                    viewModel.onFocusTap(offset, previewSize.width, previewSize.height, cameraManager)
                                }
                            }
                        }
                        .pointerInput(previewSize) {
                            detectVerticalDragGestures(
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    viewModel.onExposureDrag(dragAmount, cameraManager)
                                }
                            )
                        }
                ) {
                    val blendedParams = remember(uiState.activeFilter, uiState.filterIntensity, uiState.glowIntensity) {
                        val blended = filterEngine.calculateBlendedParameters(
                            uiState.activeFilter.parameters,
                            uiState.filterIntensity
                        )
                        if (uiState.glowIntensity > 0f) {
                            blended.copy(glow = maxOf(blended.glow, uiState.glowIntensity))
                        } else {
                            blended
                        }
                    }

                    val composeColorFilter = remember(blendedParams) {
                        val androidCm = filterEngine.createColorMatrix(blendedParams)
                        val composeCm = androidx.compose.ui.graphics.ColorMatrix(androidCm.array)
                        ColorMatrixColorFilter(composeCm)
                    }

                    // Live CameraX Preview Surface - clean TextureView display with live Compose color matrix grading
                    AndroidView(
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                previewView = this
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                colorFilter = composeColorFilter
                            }
                    )

                    // Live Vignette Overlay
                    if (blendedParams.vignette > 0.001f) {
                        val vigAlpha = (blendedParams.vignette * 0.7f).coerceIn(0f, 0.9f)
                        val vigRadius = maxOf(maxOf(previewSize.width, previewSize.height) * 0.75f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = androidx.compose.ui.graphics.Brush.radialGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = vigAlpha)),
                                        radius = vigRadius
                                    )
                                )
                        )
                    }

                    // Live Light Leak Overlay
                    if (blendedParams.lightLeak > 0.001f) {
                        val leakAlpha = (blendedParams.lightLeak * 0.6f).coerceIn(0f, 0.85f)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0xFFFFAF5A).copy(alpha = leakAlpha * 0.5f),
                                            Color(0xFFFF6E3C).copy(alpha = leakAlpha * 0.7f),
                                            Color(0xFFFF3C78).copy(alpha = leakAlpha * 0.8f)
                                        )
                                    )
                                )
                        )
                    }

                    // Grid Overlay Layer
                    GridOverlay(gridType = uiState.gridOverlayType)

                    // 24 FPS • 2.39:1 • STABILIZED Badge in Video Mode
                    if (uiState.cameraMode == CameraMode.VIDEO) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.75f))
                                .clickable { viewModel.cycleVideoFrameRate(cameraManager) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Videocam,
                                    contentDescription = null,
                                    tint = Color.Red,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                val ratioText = if (uiState.aspectRatio == AspectRatioOption.RATIO_2_39_1) "2.39:1" else uiState.aspectRatio.label
                                Text(
                                    text = "${uiState.videoFrameRate.label} • $ratioText • STABILIZED",
                                    color = Color.White,
                                    fontFamily = IbmPlexSansCondensed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Focus Target Indicator with Interactive Exposure Slider
                    FocusIndicator(
                        focusPoint = uiState.focusPoint,
                        exposureEV = uiState.exposureEV,
                        focusAlpha = uiState.focusAlpha,
                        isFocusing = uiState.isFocusing,
                        previewSize = previewSize,
                        accentColor = accentGold
                    )

                    // Exposure Slider Overlay (Fixed side toggle fallback)
                    if (uiState.showExposureSlider && uiState.exposureRange != null) {
                        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                            ExposureSliderOverlay(
                                exposureIndex = uiState.exposureIndex,
                                range = uiState.exposureRange ?: Range(0, 0),
                                accentColor = accentGold,
                                onValueChange = { index ->
                                    viewModel.setExposureIndex(index)
                                    cameraManager.setExposureCompensation(index)
                                }
                            )
                        }
                    }

                    // Live Zoom Indicator Overlay
                    if (uiState.isZooming) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.Black.copy(alpha = 0.75f))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.1fx", uiState.zoomRatio),
                                color = accentGold,
                                fontFamily = IbmPlexSansCondensed,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Active Video Recording Timer Indicator with Pulsing Dot & Audio Levels
                    if (uiState.isRecordingVideo) {
                        val mins = uiState.recordingDurationSeconds / 60
                        val secs = uiState.recordingDurationSeconds % 60
                        val timerStr = String.format(Locale.US, "%02d:%02d", mins, secs)

                        val infiniteTransition = rememberInfiniteTransition()
                        val pulseAlpha by infiniteTransition.animateFloat(
                            initialValue = 0.2f,
                            targetValue = 1.0f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(600),
                                repeatMode = RepeatMode.Reverse
                            )
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 16.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.Black.copy(alpha = 0.8f))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color.Red)
                                        .alpha(pulseAlpha)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = timerStr,
                                    color = Color.White,
                                    fontFamily = IbmPlexSansCondensed,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                if (!uiState.isAudioMuted) {
                                    Spacer(modifier = Modifier.width(10.dp))
                                    // Animated Audio Level VU Meter Bars
                                    val bar1Height by infiniteTransition.animateFloat(
                                        initialValue = 4f, targetValue = 14f,
                                        animationSpec = infiniteRepeatable(tween(250), RepeatMode.Reverse)
                                    )
                                    val bar2Height by infiniteTransition.animateFloat(
                                        initialValue = 14f, targetValue = 6f,
                                        animationSpec = infiniteRepeatable(tween(350), RepeatMode.Reverse)
                                    )
                                    val bar3Height by infiniteTransition.animateFloat(
                                        initialValue = 8f, targetValue = 16f,
                                        animationSpec = infiniteRepeatable(tween(200), RepeatMode.Reverse)
                                    )
                                    Row(
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        modifier = Modifier.height(16.dp)
                                    ) {
                                        Box(modifier = Modifier.width(3.dp).height(bar1Height.dp).background(accentGold))
                                        Box(modifier = Modifier.width(3.dp).height(bar2Height.dp).background(accentGold))
                                        Box(modifier = Modifier.width(3.dp).height(bar3Height.dp).background(accentGold))
                                    }
                                }
                            }
                        }
                    }

                    // Timer Countdown Overlay for Photo Mode
                    uiState.timerCountdown?.let { count ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.4f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = count.toString(),
                                color = accentGold,
                                fontFamily = IbmPlexSansCondensed,
                                fontSize = 96.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Shutter Feedback Flash Effect
                    if (uiState.isCapturing) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White.copy(alpha = 0.6f))
                        )
                    }
                }
            }

            // Quick Horizontal Filter Selector Bar
            FilterSelectorBar(
                filters = uiState.availableFilters,
                activeFilter = uiState.activeFilter,
                intensity = uiState.filterIntensity,
                glowIntensity = uiState.glowIntensity,
                isIntensitySliderVisible = uiState.isFilterIntensitySliderVisible,
                favoriteFilterIds = uiState.favoriteFilterIds,
                onFilterSelected = { viewModel.selectFilter(it) },
                onToggleFavorite = { viewModel.toggleFavoriteFilter(it) },
                onIntensityChanged = { viewModel.setFilterIntensity(it) },
                onGlowChanged = { viewModel.setGlowIntensity(it) },
                accentColor = accentGold
            )

            // Zoom Level Pills (0.5x | 1.0x | 2.0x | 3.0x | 5.0x)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF101010))
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val zoomLevels = listOf(0.5f, 1.0f, 2.0f, 3.0f, 5.0f)
                zoomLevels.forEach { zoom ->
                    val isSelected = Math.abs(uiState.zoomRatio - zoom) < 0.15f
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) accentGold else Color.White.copy(alpha = 0.1f))
                            .border(1.dp, if (isSelected) accentGold else Color.White.copy(alpha = 0.2f), CircleShape)
                            .clickable { viewModel.setZoomRatio(zoom, cameraManager) }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${zoom}x",
                            color = if (isSelected) Color.Black else Color.White.copy(alpha = 0.85f),
                            fontFamily = IbmPlexSansCondensed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Mode Toggle Switch [ PHOTO | VIDEO ]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF101010))
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (uiState.cameraMode == CameraMode.PHOTO) accentGold.copy(alpha = 0.25f) else Color.Transparent)
                        .clickable { viewModel.setCameraMode(CameraMode.PHOTO) }
                        .padding(horizontal = 18.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "PHOTO",
                        color = if (uiState.cameraMode == CameraMode.PHOTO) accentGold else Color.White.copy(alpha = 0.6f),
                        fontFamily = IbmPlexSansCondensed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (uiState.cameraMode == CameraMode.VIDEO) Color.Red.copy(alpha = 0.25f) else Color.Transparent)
                        .clickable { viewModel.setCameraMode(CameraMode.VIDEO) }
                        .padding(horizontal = 18.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "VIDEO",
                        color = if (uiState.cameraMode == CameraMode.VIDEO) Color.Red else Color.White.copy(alpha = 0.6f),
                        fontFamily = IbmPlexSansCondensed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Bottom Shutter & Controls Bar
            CameraBottomBar(
                cameraMode = uiState.cameraMode,
                isRecordingVideo = uiState.isRecordingVideo,
                recentPhoto = uiState.recentCapturedPhoto,
                isCapturing = uiState.isCapturing,
                accentColor = accentGold,
                onGalleryClick = onNavigateToGallery,
                onShutterClick = {
                    viewModel.triggerPhotoCapture(cameraManager)
                },
                onVideoCaptureClick = {
                    viewModel.toggleVideoRecording(cameraManager)
                },
                onSwitchCameraClick = { viewModel.toggleLens() }
            )
        }
    }
}

@Composable
fun CameraTopBar(
    flashMode: FlashMode,
    timerOption: TimerOption,
    gridType: GridOverlayType,
    aspectRatio: AspectRatioOption,
    videoFrameRate: VideoFrameRate,
    showExposureSlider: Boolean,
    cameraMode: CameraMode,
    isAudioMuted: Boolean,
    accentColor: Color,
    onFlashClick: () -> Unit,
    onTimerClick: () -> Unit,
    onGridClick: () -> Unit,
    onAspectRatioClick: () -> Unit,
    onFrameRateClick: () -> Unit,
    onExposureClick: () -> Unit,
    onMuteClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(56.dp)
            .background(Color(0xFF101010))
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onFlashClick, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = when (flashMode) {
                    FlashMode.OFF -> Icons.Outlined.FlashOff
                    FlashMode.ON -> Icons.Outlined.FlashOn
                    FlashMode.AUTO -> Icons.Outlined.FlashAuto
                    FlashMode.TORCH -> Icons.Outlined.FlashOn
                },
                contentDescription = "Flash Mode",
                tint = if (flashMode != FlashMode.OFF) accentColor else Color(0xFFF4F0E8)
            )
        }

        IconButton(onClick = onTimerClick, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = when (timerOption) {
                    TimerOption.OFF -> Icons.Outlined.Timer
                    TimerOption.SEC_3 -> Icons.Outlined.Timer3
                    TimerOption.SEC_10 -> Icons.Outlined.Timer10
                },
                contentDescription = "Timer",
                tint = if (timerOption != TimerOption.OFF) accentColor else Color(0xFFF4F0E8)
            )
        }

        IconButton(onClick = onGridClick, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.Outlined.Grid3x3,
                contentDescription = "Grid",
                tint = if (gridType != GridOverlayType.NONE) accentColor else Color(0xFFF4F0E8)
            )
        }

        if (cameraMode == CameraMode.VIDEO) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = 0.2f))
                    .border(1.dp, accentColor, RoundedCornerShape(8.dp))
                    .clickable { onFrameRateClick() }
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            ) {
                Text(
                    text = videoFrameRate.label,
                    color = accentColor,
                    fontFamily = IbmPlexSansCondensed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(onClick = onMuteClick, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = if (isAudioMuted) Icons.Outlined.MicOff else Icons.Outlined.Mic,
                    contentDescription = "Audio Mute",
                    tint = if (isAudioMuted) Color.Red else accentColor
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.15f))
                .clickable { onAspectRatioClick() }
                .padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            Text(
                text = if (aspectRatio == AspectRatioOption.RATIO_2_39_1) "2.39:1" else aspectRatio.label,
                color = accentColor,
                fontFamily = IbmPlexSansCondensed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        IconButton(onClick = onExposureClick, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.Outlined.LightMode,
                contentDescription = "Exposure",
                tint = if (showExposureSlider) accentColor else Color(0xFFF4F0E8)
            )
        }

        IconButton(onClick = onSettingsClick, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = "Settings",
                tint = Color(0xFFF4F0E8)
            )
        }
    }
}

@Composable
fun ExposureSliderOverlay(
    exposureIndex: Int,
    range: Range<Int>,
    accentColor: Color,
    onValueChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.75f))
            .padding(vertical = 12.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "EV: ${if (exposureIndex > 0) "+$exposureIndex" else exposureIndex}",
            color = accentColor,
            fontFamily = IbmPlexSansCondensed,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Slider(
            value = exposureIndex.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = range.lower.toFloat()..range.upper.toFloat(),
            steps = (range.upper - range.lower).coerceAtLeast(0),
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor
            )
        )
    }
}

@Composable
fun CameraBottomBar(
    cameraMode: CameraMode,
    isRecordingVideo: Boolean,
    recentPhoto: Bitmap?,
    isCapturing: Boolean,
    accentColor: Color,
    onGalleryClick: () -> Unit,
    onShutterClick: () -> Unit,
    onVideoCaptureClick: () -> Unit,
    onSwitchCameraClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val shutterScale = remember { Animatable(1.0f) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(108.dp)
            .background(Color(0xFF101010))
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Column: Gallery Thumbnail Preview
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.1f))
                    .border(1.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .clickable { onGalleryClick() },
                contentAlignment = Alignment.Center
            ) {
                if (recentPhoto != null) {
                    Image(
                        bitmap = recentPhoto.asImageBitmap(),
                        contentDescription = "Recent Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Collections,
                        contentDescription = "Gallery",
                        tint = Color(0xFFF4F0E8),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Center Column: Shutter Button
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val ringColor = if (cameraMode == CameraMode.VIDEO) Color.Red else accentColor

            Box(
                modifier = Modifier
                    .size(76.dp)
                    .scale(shutterScale.value)
                    .clip(CircleShape)
                    .border(4.dp, ringColor, CircleShape)
                    .clickable(enabled = !isCapturing) {
                        scope.launch {
                            shutterScale.animateTo(0.85f, tween(100))
                            shutterScale.animateTo(1.0f, tween(100))
                        }
                        if (cameraMode == CameraMode.PHOTO) {
                            onShutterClick()
                        } else {
                            onVideoCaptureClick()
                        }
                    }
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isCapturing) {
                    CircularProgressIndicator(
                        color = accentColor,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(40.dp)
                    )
                } else if (cameraMode == CameraMode.VIDEO) {
                    if (isRecordingVideo) {
                        // Stop square icon when recording
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.Red)
                        )
                    } else {
                        // Red recording shutter dot when ready
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color.Red)
                        )
                    }
                } else {
                    // White photo shutter dot
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
        }

        // Right Column: Camera Switcher Button
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd
        ) {
            IconButton(
                onClick = onSwitchCameraClick,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Icon(
                    imageVector = Icons.Outlined.Cameraswitch,
                    contentDescription = "Switch Camera",
                    tint = Color(0xFFF4F0E8),
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
fun CameraPermissionRequestScreen(
    onRequestPermission: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101010))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Color(0xFFD6A15D).copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Cameraswitch,
                contentDescription = null,
                tint = Color(0xFFD6A15D),
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Camera & Microphone Permission Required",
            color = Color(0xFFF4F0E8),
            fontFamily = IbmPlexSansCondensed,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "LUMORA needs camera and microphone access to capture photos and record video with live retro film filters.",
            color = Color(0xFFF4F0E8).copy(alpha = 0.7f),
            fontFamily = IbmPlexSansCondensed,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFD6A15D))
                .clickable { onRequestPermission() }
                .padding(horizontal = 28.dp, vertical = 14.dp)
        ) {
            Text(
                text = "Grant Permissions",
                color = Color(0xFF101010),
                fontFamily = IbmPlexSansCondensed,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
