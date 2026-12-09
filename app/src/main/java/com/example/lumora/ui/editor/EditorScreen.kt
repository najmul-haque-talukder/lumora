package com.example.lumora.ui.editor

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Brightness6
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Colorize
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.CropOriginal
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Flare
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Gradient
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.Highlight
import androidx.compose.material.icons.outlined.InvertColors
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LineWeight
import androidx.compose.material.icons.outlined.MovieFilter
import androidx.compose.material.icons.outlined.Opacity
import androidx.compose.material.icons.outlined.OpenWith
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material.icons.outlined.RoundedCorner
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lumora.data.model.AdjustmentParameters
import com.example.lumora.data.model.DateStampConfig
import com.example.lumora.data.model.DateStampFormat
import com.example.lumora.data.model.DateStampStyle
import com.example.lumora.data.model.FilmBorder
import com.example.lumora.data.model.FilmBorderConfig
import com.example.lumora.data.model.FilterPreset
import com.example.lumora.ui.theme.IbmPlexSansCondensed
import java.util.Locale

@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    imagePath: String,
    projectId: String? = null,
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(imagePath, projectId) {
        viewModel.initImage(imagePath, projectId)
    }

    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    val accentColor = Color(0xFFD6A15D)
    val darkBg = Color(0xFF101010)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(darkBg)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Bar Controls
            EditorTopBar(
                canUndo = uiState.canUndo,
                canRedo = uiState.canRedo,
                isComparing = uiState.isCompareMode,
                accentColor = accentColor,
                onBackClick = onNavigateBack,
                onUndoClick = { viewModel.undo() },
                onRedoClick = { viewModel.redo() },
                onResetClick = { viewModel.reset() },
                onComparePressed = { isPressing -> viewModel.toggleCompare(isPressing) },
                onSaveProjectClick = { viewModel.saveProject() },
                onExportClick = { viewModel.exportImage() }
            )

            // Center Interactive Image Preview
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                EditorPreviewArea(
                    editedBitmap = uiState.editedPreviewBitmap,
                    originalBitmap = uiState.originalPreviewBitmap,
                    isComparing = uiState.isCompareMode,
                    isProcessing = uiState.isProcessingPreview,
                    accentColor = accentColor,
                    onComparePress = { isPressing -> viewModel.toggleCompare(isPressing) }
                )
            }

            // Bottom Control Studio Tabs
            EditorControlStudio(
                selectedTab = uiState.selectedTab,
                uiState = uiState,
                viewModel = viewModel,
                accentColor = accentColor
            )
        }

        // Processing / Export Overlay
        if (uiState.isExporting) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = accentColor)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Rendering High-Res Export...",
                        color = Color(0xFFF4F0E8),
                        fontFamily = IbmPlexSansCondensed,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Save Custom Preset Dialog
        if (uiState.showSavePresetDialog) {
            SavePresetDialog(
                accentColor = accentColor,
                onDismiss = { viewModel.showSavePresetDialog(false) },
                onSave = { name -> viewModel.saveCustomPreset(name) }
            )
        }
    }
}

@Composable
fun EditorTopBar(
    canUndo: Boolean,
    canRedo: Boolean,
    isComparing: Boolean,
    accentColor: Color,
    onBackClick: () -> Unit,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    onResetClick: () -> Unit,
    onComparePressed: (Boolean) -> Unit,
    onSaveProjectClick: () -> Unit,
    onExportClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(56.dp)
            .background(Color(0xFF181818))
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                tint = Color(0xFFF4F0E8)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onUndoClick, enabled = canUndo, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Undo,
                    contentDescription = "Undo",
                    tint = if (canUndo) Color(0xFFF4F0E8) else Color.White.copy(alpha = 0.2f)
                )
            }

            IconButton(onClick = onRedoClick, enabled = canRedo, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Redo,
                    contentDescription = "Redo",
                    tint = if (canRedo) Color(0xFFF4F0E8) else Color.White.copy(alpha = 0.2f)
                )
            }

            IconButton(onClick = onResetClick, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Outlined.RestartAlt,
                    contentDescription = "Reset All",
                    tint = Color(0xFFF4F0E8)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Compare Button (Hold to view original)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isComparing) accentColor else Color.White.copy(alpha = 0.1f))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                onComparePressed(true)
                                tryAwaitRelease()
                                onComparePressed(false)
                            }
                        )
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = "Compare",
                        tint = if (isComparing) Color.Black else Color(0xFFF4F0E8),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Hold",
                        color = if (isComparing) Color.Black else Color(0xFFF4F0E8),
                        fontFamily = IbmPlexSansCondensed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onSaveProjectClick, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Outlined.BookmarkAdd,
                    contentDescription = "Save Project",
                    tint = accentColor
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor)
                    .clickable { onExportClick() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.FileDownload,
                        contentDescription = "Export",
                        tint = Color.Black,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Export",
                        color = Color.Black,
                        fontFamily = IbmPlexSansCondensed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun EditorPreviewArea(
    editedBitmap: Bitmap?,
    originalBitmap: Bitmap?,
    isComparing: Boolean,
    isProcessing: Boolean,
    accentColor: Color,
    onComparePress: (Boolean) -> Unit
) {
    val displayBitmap = if (isComparing) originalBitmap else (editedBitmap ?: originalBitmap)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF080808))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onComparePress(true)
                        tryAwaitRelease()
                        onComparePress(false)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (displayBitmap != null) {
            Image(
                bitmap = displayBitmap.asImageBitmap(),
                contentDescription = "Edit Preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            CircularProgressIndicator(color = accentColor)
        }

        if (isComparing) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(accentColor)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "ORIGINAL IMAGE",
                    color = Color.Black,
                    fontFamily = IbmPlexSansCondensed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (isProcessing) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(8.dp)
            ) {
                CircularProgressIndicator(
                    color = accentColor,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun EditorControlStudio(
    selectedTab: EditorTab,
    uiState: EditorUiState,
    viewModel: EditorViewModel,
    accentColor: Color
) {
    val tabs = listOf(
        EditorTab.FILTERS to ("Filters" to Icons.Outlined.Palette),
        EditorTab.ADJUST to ("Adjust" to Icons.Outlined.Tune),
        EditorTab.CINEMATIC to ("Cinematic Studio" to Icons.Outlined.MovieFilter),
        EditorTab.BORDERS to ("Borders" to Icons.Outlined.CropOriginal),
        EditorTab.DATE_STAMP to ("Date Stamp" to Icons.Outlined.CalendarToday),
        EditorTab.CROP to ("Crop & Transform" to Icons.Outlined.Crop)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF141414))
    ) {
        // Tab Row Header
        ScrollableTabRow(
            selectedTabIndex = selectedTab.ordinal,
            containerColor = Color(0xFF181818),
            contentColor = accentColor,
            edgePadding = 8.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTab.ordinal]),
                    color = accentColor
                )
            }
        ) {
            tabs.forEach { (tab, pair) ->
                val (label, icon) = pair
                val isSelected = selectedTab == tab
                Tab(
                    selected = isSelected,
                    onClick = { viewModel.setTab(tab) },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) accentColor else Color(0xFF888888),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                color = if (isSelected) accentColor else Color(0xFF888888),
                                fontFamily = IbmPlexSansCondensed,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                )
            }
        }

        // Active Tab Content Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .background(Color(0xFF141414))
                .padding(12.dp)
        ) {
            when (selectedTab) {
                EditorTab.FILTERS -> FilterStudioTab(
                    filters = uiState.availableFilters,
                    activeFilterId = uiState.document.filterId,
                    intensity = uiState.document.filterIntensity,
                    favoriteFilterIds = uiState.favoriteFilterIds,
                    accentColor = accentColor,
                    onSelectFilter = { viewModel.selectFilter(it.id) },
                    onToggleFavorite = { viewModel.toggleFavoriteFilter(it) },
                    onIntensityChange = { viewModel.setFilterIntensity(it) }
                )

                EditorTab.ADJUST -> AdjustStudioTab(
                    adjustments = uiState.document.adjustments,
                    accentColor = accentColor,
                    onAdjustmentsChange = { viewModel.updateAdjustments(it) },
                    onSavePresetClick = { viewModel.showSavePresetDialog(true) }
                )

                EditorTab.CINEMATIC -> CinematicStudioTab(
                    adjustments = uiState.document.adjustments,
                    activeBorderId = uiState.document.borderId,
                    cropAspectRatio = uiState.document.cropAspectRatio,
                    accentColor = accentColor,
                    onAdjustmentsChange = { viewModel.updateAdjustments(it) },
                    onSelectBorder = { viewModel.selectBorder(it) },
                    onSetCropAspectRatio = { viewModel.setCropAspectRatio(it) }
                )

                EditorTab.BORDERS -> BordersStudioTab(
                    borders = uiState.availableBorders,
                    activeBorderId = uiState.document.borderId,
                    config = uiState.document.borderConfig,
                    accentColor = accentColor,
                    onSelectBorder = { viewModel.selectBorder(it) },
                    onConfigChange = { viewModel.updateBorderConfig(it) }
                )

                EditorTab.DATE_STAMP -> DateStampStudioTab(
                    config = uiState.document.dateStampConfig,
                    accentColor = accentColor,
                    onConfigChange = { viewModel.updateDateStampConfig(it) }
                )

                EditorTab.CROP -> CropStudioTab(
                    currentCrop = uiState.document.cropAspectRatio,
                    currentDegrees = uiState.document.rotateDegrees,
                    accentColor = accentColor,
                    onSelectAspect = { viewModel.setCropAspectRatio(it) },
                    onRotateClick = { viewModel.rotate90Degrees() }
                )
            }
        }
    }
}

@Composable
fun FilterStudioTab(
    filters: List<FilterPreset>,
    activeFilterId: Int,
    intensity: Float,
    favoriteFilterIds: Set<Int>,
    accentColor: Color,
    onSelectFilter: (FilterPreset) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onIntensityChange: (Float) -> Unit
) {
    var selectedCategoryTab by remember { mutableStateOf("ALL") }

    val displayedFilters = remember(filters, favoriteFilterIds, selectedCategoryTab) {
        when (selectedCategoryTab) {
            "FAVORITES" -> filters.filter { favoriteFilterIds.contains(it.id) }
            "CINEMATIC" -> filters.filter { it.category == com.example.lumora.data.model.FilterCategory.CINEMATIC }
            "GLOW" -> filters.filter { it.category == com.example.lumora.data.model.FilterCategory.GLOW_DREAMY }
            "RETRO" -> filters.filter { it.category == com.example.lumora.data.model.FilterCategory.RETRO_NOSTALGIA }
            "WARM" -> filters.filter { it.category == com.example.lumora.data.model.FilterCategory.WARM_GOLDEN }
            "ANALOG" -> filters.filter { it.category == com.example.lumora.data.model.FilterCategory.ANALOG_FILM }
            "EDITORIAL" -> filters.filter { it.category == com.example.lumora.data.model.FilterCategory.MODERN_EDITORIAL }
            "CREATIVE" -> filters.filter { it.category == com.example.lumora.data.model.FilterCategory.CREATIVE_EXPERIMENTAL }
            else -> filters
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Category Pills
        val categories = listOf(
            "ALL" to "All",
            "FAVORITES" to "Favorites ❤️",
            "CINEMATIC" to "Cinematic",
            "GLOW" to "Glow",
            "RETRO" to "Retro",
            "WARM" to "Warm",
            "ANALOG" to "Analog",
            "EDITORIAL" to "Editorial",
            "CREATIVE" to "Creative"
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
        ) {
            items(categories) { (key, label) ->
                val isSelected = selectedCategoryTab == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) accentColor else Color.White.copy(alpha = 0.1f))
                        .clickable { selectedCategoryTab = key }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.Black else Color.White.copy(alpha = 0.85f),
                        fontFamily = IbmPlexSansCondensed,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        // Horizontal Filters Scroll
        if (displayedFilters.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No favorite filters yet. Tap ❤️ to add!",
                    color = Color.White.copy(alpha = 0.6f),
                    fontFamily = IbmPlexSansCondensed,
                    fontSize = 12.sp
                )
            }
        } else {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(displayedFilters, key = { it.id }) { preset ->
                    val isSelected = preset.id == activeFilterId
                    val isFav = favoriteFilterIds.contains(preset.id)
                    Column(
                        modifier = Modifier
                            .width(72.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) accentColor.copy(alpha = 0.2f) else Color(0xFF202020))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) accentColor else Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onSelectFilter(preset) }
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(getCategoryColor(preset.category)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .clickable { onToggleFavorite(preset.id) }
                                    .padding(2.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (isFav) Color.Red else Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = preset.name,
                            color = Color(0xFFF4F0E8),
                            fontFamily = IbmPlexSansCondensed,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Intensity Slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Intensity",
                color = Color(0xFFF4F0E8),
                fontFamily = IbmPlexSansCondensed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(8.dp))
            Slider(
                value = intensity,
                onValueChange = onIntensityChange,
                valueRange = 0f..1f,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = accentColor,
                    activeTrackColor = accentColor
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${(intensity * 100).toInt()}%",
                color = accentColor,
                fontFamily = IbmPlexSansCondensed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CinematicStudioTab(
    adjustments: AdjustmentParameters,
    activeBorderId: Int?,
    cropAspectRatio: Float?,
    accentColor: Color,
    onAdjustmentsChange: (AdjustmentParameters) -> Unit,
    onSelectBorder: (Int?) -> Unit,
    onSetCropAspectRatio: (Float?) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "CINEMATIC ANAMORPHIC STUDIO",
            color = Color(0xFF888888),
            fontFamily = IbmPlexSansCondensed,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 1. Anamorphic Lens Flare Control
        AdjustmentSliderItem(
            label = "Anamorphic Flare",
            value = adjustments.anamorphicFlare,
            range = 0f..1f,
            accentColor = accentColor,
            icon = Icons.Outlined.Flare,
            defaultValue = 0f
        ) {
            onAdjustmentsChange(adjustments.copy(anamorphicFlare = it))
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 2. Split Toning Controls (Shadows / Highlights Tint)
        Text(
            text = "SPLIT TONING TINT",
            color = Color(0xFF888888),
            fontFamily = IbmPlexSansCondensed,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        AdjustmentSliderItem(
            label = "Shadows Tint",
            value = adjustments.tint,
            range = -1f..1f,
            accentColor = accentColor,
            icon = Icons.Outlined.WbCloudy,
            defaultValue = 0f
        ) {
            onAdjustmentsChange(adjustments.copy(tint = it))
        }

        AdjustmentSliderItem(
            label = "Highlights Tint",
            value = adjustments.temperature,
            range = -1f..1f,
            accentColor = accentColor,
            icon = Icons.Outlined.Highlight,
            defaultValue = 0f
        ) {
            onAdjustmentsChange(adjustments.copy(temperature = it))
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 3. Cinematic Letterbox Bars Toggle
        val isLetterboxActive = activeBorderId == 8
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF202020))
                .clickable { onSelectBorder(if (isLetterboxActive) null else 8) }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.MovieFilter,
                    contentDescription = null,
                    tint = if (isLetterboxActive) accentColor else Color(0xFF888888),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "2.39:1 Cinema Letterbox Bars",
                        color = Color.White,
                        fontFamily = IbmPlexSansCondensed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Authentic theatrical widescreen black bars",
                        color = Color(0xFF888888),
                        fontFamily = IbmPlexSansCondensed,
                        fontSize = 11.sp
                    )
                }
            }

            Switch(
                checked = isLetterboxActive,
                onCheckedChange = { isChecked -> onSelectBorder(if (isChecked) 8 else null) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = accentColor,
                    checkedTrackColor = accentColor.copy(alpha = 0.4f)
                )
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 4. Anamorphic Aspect Ratio Crop
        Text(
            text = "ANAMORPHIC ASPECT RATIO CROP",
            color = Color(0xFF888888),
            fontFamily = IbmPlexSansCondensed,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        val cropOptions = listOf(
            2.39f to "2.39:1 Anamorphic",
            16f / 9f to "16:9 Widescreen",
            4f / 3f to "4:3 Classic",
            1f to "1:1 Square",
            null to "Original"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            cropOptions.forEach { (ratio, label) ->
                val isSelected = if (ratio == null) {
                    cropAspectRatio == null
                } else {
                    cropAspectRatio != null && Math.abs(cropAspectRatio - ratio) < 0.02f
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) accentColor.copy(alpha = 0.25f) else Color(0xFF202020))
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) accentColor else Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onSetCropAspectRatio(ratio) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) accentColor else Color(0xFFF4F0E8),
                        fontFamily = IbmPlexSansCondensed,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
fun AdjustStudioTab(
    adjustments: AdjustmentParameters,
    accentColor: Color,
    onAdjustmentsChange: (AdjustmentParameters) -> Unit,
    onSavePresetClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LIGHT & COLOR ADJUSTMENTS",
                color = Color(0xFF888888),
                fontFamily = IbmPlexSansCondensed,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(accentColor.copy(alpha = 0.2f))
                    .border(1.dp, accentColor, RoundedCornerShape(6.dp))
                    .clickable { onSavePresetClick() }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkAdd,
                        contentDescription = "Save Preset",
                        tint = accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Save Preset",
                        color = accentColor,
                        fontFamily = IbmPlexSansCondensed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        AdjustmentSliderItem("Exposure", adjustments.exposure, -1f..1f, accentColor, icon = Icons.Outlined.LightMode, defaultValue = 0f) {
            onAdjustmentsChange(adjustments.copy(exposure = it))
        }
        AdjustmentSliderItem("Brightness", adjustments.brightness, -1f..1f, accentColor, icon = Icons.Outlined.Brightness6, defaultValue = 0f) {
            onAdjustmentsChange(adjustments.copy(brightness = it))
        }
        AdjustmentSliderItem("Contrast", adjustments.contrast, -1f..1f, accentColor, icon = Icons.Outlined.Contrast, defaultValue = 0f) {
            onAdjustmentsChange(adjustments.copy(contrast = it))
        }
        AdjustmentSliderItem("Saturation", adjustments.saturation, -1f..1f, accentColor, icon = Icons.Outlined.InvertColors, defaultValue = 0f) {
            onAdjustmentsChange(adjustments.copy(saturation = it))
        }
        AdjustmentSliderItem("Temperature", adjustments.temperature, -1f..1f, accentColor, icon = Icons.Outlined.Thermostat, defaultValue = 0f) {
            onAdjustmentsChange(adjustments.copy(temperature = it))
        }
        AdjustmentSliderItem("Tint", adjustments.tint, -1f..1f, accentColor, icon = Icons.Outlined.Colorize, defaultValue = 0f) {
            onAdjustmentsChange(adjustments.copy(tint = it))
        }
        AdjustmentSliderItem("Highlights", adjustments.highlights, -1f..1f, accentColor, icon = Icons.Outlined.Highlight, defaultValue = 0f) {
            onAdjustmentsChange(adjustments.copy(highlights = it))
        }
        AdjustmentSliderItem("Shadows", adjustments.shadows, -1f..1f, accentColor, icon = Icons.Outlined.WbCloudy, defaultValue = 0f) {
            onAdjustmentsChange(adjustments.copy(shadows = it))
        }
        AdjustmentSliderItem("Grain", adjustments.grain, 0f..1f, accentColor, icon = Icons.Outlined.Grain, defaultValue = 0f) {
            onAdjustmentsChange(adjustments.copy(grain = it))
        }
        AdjustmentSliderItem("Vignette", adjustments.vignette, 0f..1f, accentColor, icon = Icons.Outlined.RadioButtonUnchecked, defaultValue = 0f) {
            onAdjustmentsChange(adjustments.copy(vignette = it))
        }
        AdjustmentSliderItem("Fade", adjustments.fade, 0f..1f, accentColor, icon = Icons.Outlined.Gradient, defaultValue = 0f) {
            onAdjustmentsChange(adjustments.copy(fade = it))
        }
        AdjustmentSliderItem("Glow", adjustments.glow, 0f..1f, accentColor, icon = Icons.Outlined.AutoAwesome, defaultValue = 0f) {
            onAdjustmentsChange(adjustments.copy(glow = it))
        }
        AdjustmentSliderItem("Bloom", adjustments.bloom, 0f..1f, accentColor, icon = Icons.Outlined.AutoAwesome, defaultValue = 0f) {
            onAdjustmentsChange(adjustments.copy(bloom = it))
        }
        AdjustmentSliderItem("Halation", adjustments.halation, 0f..1f, accentColor, icon = Icons.Outlined.Flare, defaultValue = 0f) {
            onAdjustmentsChange(adjustments.copy(halation = it))
        }
    }
}

@Composable
fun AdjustmentSliderItem(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accentColor: Color,
    icon: ImageVector? = null,
    defaultValue: Float = 0f,
    valueFormatter: ((Float) -> String)? = null,
    onValueChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (value != defaultValue) accentColor else Color(0xFFA6A29C),
                modifier = Modifier
                    .size(18.dp)
                    .padding(end = 4.dp)
            )
        }

        Text(
            text = label,
            color = Color(0xFFF4F0E8),
            fontFamily = IbmPlexSansCondensed,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(84.dp)
        )

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = Color.White.copy(alpha = 0.15f)
            )
        )

        Spacer(modifier = Modifier.width(6.dp))

        val displayValue = valueFormatter?.invoke(value) ?: when {
            label.equals("Exposure", ignoreCase = true) -> String.format(Locale.US, "%+.1f EV", value)
            range.start == 0f && range.endInclusive == 1f -> String.format(Locale.US, "%d%%", (value * 100).toInt())
            range.start == -1f && range.endInclusive == 1f -> String.format(Locale.US, "%+d%%", (value * 100).toInt())
            else -> String.format(Locale.US, "%.2f", value)
        }

        Box(
            modifier = Modifier
                .width(56.dp)
                .background(
                    color = if (value != defaultValue) accentColor.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(4.dp)
                )
                .padding(horizontal = 4.dp, vertical = 2.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = displayValue,
                color = if (value != defaultValue) accentColor else Color(0xFFA6A29C),
                fontFamily = IbmPlexSansCondensed,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End
            )
        }

        IconButton(
            onClick = { onValueChange(defaultValue) },
            enabled = value != defaultValue,
            modifier = Modifier.size(28.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.RestartAlt,
                contentDescription = "Reset $label",
                tint = if (value != defaultValue) accentColor else Color.White.copy(alpha = 0.15f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun BordersStudioTab(
    borders: List<FilmBorder>,
    activeBorderId: Int?,
    config: FilmBorderConfig,
    accentColor: Color,
    onSelectBorder: (Int?) -> Unit,
    onConfigChange: (FilmBorderConfig) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Border Picker Scroll
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                val isNoneSelected = activeBorderId == null
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isNoneSelected) accentColor.copy(alpha = 0.2f) else Color(0xFF202020))
                        .border(
                            width = if (isNoneSelected) 2.dp else 1.dp,
                            color = if (isNoneSelected) accentColor else Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelectBorder(null) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("NONE", color = Color(0xFFF4F0E8), fontFamily = IbmPlexSansCondensed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            items(borders, key = { it.id }) { border ->
                val isSelected = activeBorderId == border.id
                Column(
                    modifier = Modifier
                        .width(72.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) accentColor.copy(alpha = 0.2f) else Color(0xFF202020))
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) accentColor else Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelectBorder(border.id) }
                        .padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(border.defaultColor.toLong())),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(border.id.toString(), color = Color.Gray, fontFamily = IbmPlexSansCondensed, fontSize = 10.sp)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = border.name,
                        color = Color(0xFFF4F0E8),
                        fontFamily = IbmPlexSansCondensed,
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (activeBorderId != null) {
            AdjustmentSliderItem("Thickness", config.thickness, 0.01f..0.18f, accentColor, icon = Icons.Outlined.LineWeight, defaultValue = 0.05f) {
                onConfigChange(config.copy(thickness = it))
            }
            AdjustmentSliderItem("Opacity", config.opacity, 0.1f..1.0f, accentColor, icon = Icons.Outlined.Opacity, defaultValue = 1.0f) {
                onConfigChange(config.copy(opacity = it))
            }
            AdjustmentSliderItem("Corner Radius", config.cornerRadius, 0f..16f, accentColor, icon = Icons.Outlined.RoundedCorner, defaultValue = 0f) {
                onConfigChange(config.copy(cornerRadius = it))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Show Sprockets", color = Color(0xFFF4F0E8), fontFamily = IbmPlexSansCondensed, fontSize = 12.sp)
                Switch(
                    checked = config.showSprockets,
                    onCheckedChange = { onConfigChange(config.copy(showSprockets = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = accentColor, checkedTrackColor = accentColor.copy(alpha = 0.4f))
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Show Edge Markings", color = Color(0xFFF4F0E8), fontFamily = IbmPlexSansCondensed, fontSize = 12.sp)
                Switch(
                    checked = config.showEdgeText,
                    onCheckedChange = { onConfigChange(config.copy(showEdgeText = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = accentColor, checkedTrackColor = accentColor.copy(alpha = 0.4f))
                )
            }
        }
    }
}

@Composable
fun DateStampStudioTab(
    config: DateStampConfig,
    accentColor: Color,
    onConfigChange: (DateStampConfig) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Enable Vintage Date Stamp", color = Color(0xFFF4F0E8), fontFamily = IbmPlexSansCondensed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Switch(
                checked = config.enabled,
                onCheckedChange = { onConfigChange(config.copy(enabled = it)) },
                colors = SwitchDefaults.colors(checkedThumbColor = accentColor, checkedTrackColor = accentColor.copy(alpha = 0.4f))
            )
        }

        if (config.enabled) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Format", color = Color(0xFF888888), fontFamily = IbmPlexSansCondensed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(DateStampFormat.entries) { fmt ->
                    val isSel = config.format == fmt
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSel) accentColor else Color(0xFF222222))
                            .clickable { onConfigChange(config.copy(format = fmt)) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(fmt.example, color = if (isSel) Color.Black else Color.White, fontFamily = IbmPlexSansCondensed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text("Color Style", color = Color(0xFF888888), fontFamily = IbmPlexSansCondensed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(DateStampStyle.entries) { style ->
                    val isSel = config.style == style
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSel) accentColor else Color(0xFF222222))
                            .clickable { onConfigChange(config.copy(style = style)) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(style.displayName, color = if (isSel) Color.Black else Color.White, fontFamily = IbmPlexSansCondensed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            AdjustmentSliderItem("Font Size", config.fontSize, 10f..32f, accentColor, icon = Icons.Outlined.FormatSize, defaultValue = 18f) {
                onConfigChange(config.copy(fontSize = it))
            }
            AdjustmentSliderItem("Opacity", config.opacity, 0.2f..1.0f, accentColor, icon = Icons.Outlined.Opacity, defaultValue = 0.9f) {
                onConfigChange(config.copy(opacity = it))
            }
            AdjustmentSliderItem("Pos X", config.positionX, 0.05f..0.95f, accentColor, icon = Icons.Outlined.OpenWith, defaultValue = 0.92f) {
                onConfigChange(config.copy(positionX = it))
            }
            AdjustmentSliderItem("Pos Y", config.positionY, 0.05f..0.95f, accentColor, icon = Icons.Outlined.OpenWith, defaultValue = 0.94f) {
                onConfigChange(config.copy(positionY = it))
            }
        }
    }
}

@Composable
fun CropStudioTab(
    currentCrop: Float?,
    currentDegrees: Float,
    accentColor: Color,
    onSelectAspect: (Float?) -> Unit,
    onRotateClick: () -> Unit
) {
    val presets = listOf(
        "Free" to null,
        "1:1" to 1.0f,
        "4:5" to (4f / 5f),
        "3:4" to (3f / 4f),
        "16:9" to (16f / 9f),
        "9:16" to (9f / 16f)
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Text("ASPECT RATIO CROP", color = Color(0xFF888888), fontFamily = IbmPlexSansCondensed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(presets) { (label, ratio) ->
                val isSelected = currentCrop == ratio
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) accentColor else Color(0xFF222222))
                        .clickable { onSelectAspect(ratio) }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.Black else Color(0xFFF4F0E8),
                        fontFamily = IbmPlexSansCondensed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF222222))
                    .clickable { onRotateClick() }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Outlined.RotateRight, contentDescription = "Rotate 90°", tint = accentColor)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Rotate 90° (${currentDegrees.toInt()}°)", color = Color(0xFFF4F0E8), fontFamily = IbmPlexSansCondensed, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun SavePresetDialog(
    accentColor: Color,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var presetName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Custom Preset", color = Color(0xFFF4F0E8), fontFamily = IbmPlexSansCondensed, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Enter a name for your custom photo preset:", color = Color(0xFFCCCCCC), fontFamily = IbmPlexSansCondensed, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = presetName,
                    onValueChange = { presetName = it },
                    singleLine = true,
                    placeholder = { Text("e.g., Warm Golden Grain") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (presetName.isNotBlank()) {
                        onSave(presetName.trim())
                    }
                }
            ) {
                Text("Save", color = accentColor, fontFamily = IbmPlexSansCondensed, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray, fontFamily = IbmPlexSansCondensed)
            }
        },
        containerColor = Color(0xFF222222)
    )
}

private fun getCategoryColor(category: com.example.lumora.data.model.FilterCategory): Color {
    return when (category) {
        com.example.lumora.data.model.FilterCategory.RETRO_NOSTALGIA -> Color(0xFFD48A42)
        com.example.lumora.data.model.FilterCategory.WARM_GOLDEN -> Color(0xFFE6A100)
        com.example.lumora.data.model.FilterCategory.GLOW_DREAMY -> Color(0xFFD896C6)
        com.example.lumora.data.model.FilterCategory.CINEMATIC -> Color(0xFF2E86AB)
        com.example.lumora.data.model.FilterCategory.ANALOG_FILM -> Color(0xFFC76D46)
        com.example.lumora.data.model.FilterCategory.MODERN_EDITORIAL -> Color(0xFF7A8B99)
        com.example.lumora.data.model.FilterCategory.CREATIVE_EXPERIMENTAL -> Color(0xFF8A5AE2)
    }
}
