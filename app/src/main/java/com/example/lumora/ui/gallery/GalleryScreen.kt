package com.example.lumora.ui.gallery

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.lumora.data.model.EditDocument
import com.example.lumora.ui.theme.LumoraBorder
import com.example.lumora.ui.theme.LumoraDarkBg
import com.example.lumora.ui.theme.LumoraGold
import com.example.lumora.ui.theme.LumoraSurface
import com.example.lumora.ui.theme.LumoraTextLight
import com.example.lumora.ui.theme.LumoraTextMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    viewModel: GalleryViewModel,
    onOpenInEditor: (String, EditDocument?) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val photos by viewModel.filteredPhotos.collectAsState()
    val context = LocalContext.current

    var isSearchVisible by remember { mutableStateOf(false) }
    var isSortMenuExpanded by remember { mutableStateOf(false) }

    val requiredStoragePermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var hasMediaPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, requiredStoragePermission) == PackageManager.PERMISSION_GRANTED
        )
    }

    val mediaPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasMediaPermission = isGranted
        if (isGranted) {
            viewModel.loadPhotos()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = ContextCompat.checkSelfPermission(context, requiredStoragePermission) == PackageManager.PERMISSION_GRANTED
                if (granted != hasMediaPermission) {
                    hasMediaPermission = granted
                    if (granted) {
                        viewModel.loadPhotos()
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris: List<Uri> ->
        val uriStrings = uris.map { it.toString() }
        if (uriStrings.isNotEmpty()) {
            viewModel.addPhotosFromPicker(uriStrings)
        }
    }

    val getContentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.addPhotosFromPicker(listOf(it.toString())) }
    }

    val launchPhotoPicker = {
        if (ActivityResultContracts.PickVisualMedia.isPhotoPickerAvailable(context)) {
            photoPickerLauncher.launch(
                androidx.activity.result.PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        } else {
            getContentLauncher.launch("image/*")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LumoraDarkBg)
    ) {
        // Top Bar
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = LumoraSurface,
                titleContentColor = LumoraTextLight
            ),
            title = {
                if (uiState.isMultiSelecting) {
                    Text(
                        text = "${uiState.selectedPhotoUris.size} Selected",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = LumoraGold
                    )
                } else {
                    Text(
                        text = "LUMORA Gallery",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = LumoraTextLight
                    )
                }
            },
            actions = {
                if (uiState.isMultiSelecting) {
                    IconButton(onClick = { viewModel.selectAll() }) {
                        Icon(Icons.Rounded.SelectAll, contentDescription = "Select All", tint = LumoraTextLight)
                    }
                    IconButton(onClick = { viewModel.shareSelectedPhotos(context) }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share", tint = LumoraGold)
                    }
                    IconButton(onClick = { viewModel.deleteSelectedPhotos() }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color.Red)
                    }
                    IconButton(onClick = { viewModel.clearSelection() }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear Selection", tint = LumoraTextLight)
                    }
                } else {
                    IconButton(onClick = { isSearchVisible = !isSearchVisible }) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search", tint = LumoraTextLight)
                    }
                    IconButton(onClick = { launchPhotoPicker() }) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Import Photo", tint = LumoraGold)
                    }
                    Box {
                        IconButton(onClick = { isSortMenuExpanded = true }) {
                            Icon(Icons.Rounded.FilterList, contentDescription = "Sort", tint = LumoraTextLight)
                        }
                        DropdownMenu(
                            expanded = isSortMenuExpanded,
                            onDismissRequest = { isSortMenuExpanded = false },
                            modifier = Modifier.background(LumoraSurface)
                        ) {
                            GallerySortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = option.label,
                                            color = if (uiState.sortOption == option) LumoraGold else LumoraTextLight
                                        )
                                    },
                                    onClick = {
                                        viewModel.setSortOption(option)
                                        isSortMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        )

        // Animated Search Input
        AnimatedVisibility(visible = isSearchVisible && !uiState.isMultiSelecting) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search by photo title or filter name...", color = LumoraTextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = LumoraSurface,
                        unfocusedContainerColor = LumoraSurface,
                        focusedBorderColor = LumoraGold,
                        unfocusedBorderColor = LumoraBorder,
                        focusedTextColor = LumoraTextLight,
                        unfocusedTextColor = LumoraTextLight
                    ),
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = LumoraTextMuted)
                            }
                        }
                    }
                )
            }
        }

        // Category Tabs
        ScrollableTabRow(
            selectedTabIndex = uiState.categoryTab.ordinal,
            containerColor = LumoraSurface,
            contentColor = LumoraGold,
            edgePadding = 16.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[uiState.categoryTab.ordinal]),
                    color = LumoraGold
                )
            }
        ) {
            GalleryCategoryTab.entries.forEach { tab ->
                val isSelected = uiState.categoryTab == tab
                Tab(
                    selected = isSelected,
                    onClick = { viewModel.setCategoryTab(tab) },
                    text = {
                        Text(
                            text = tab.label,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) LumoraGold else LumoraTextMuted,
                            fontSize = 13.sp
                        )
                    }
                )
            }
        }

        // Media Permission Banner if storage permission is missing
        if (!hasMediaPermission) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = LumoraSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, LumoraGold.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Media Permission Required",
                            color = LumoraTextLight,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Grant media permission to view and import local device photos in LUMORA.",
                            color = LumoraTextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = { mediaPermissionLauncher.launch(requiredStoragePermission) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LumoraGold,
                            contentColor = LumoraDarkBg
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Grant Media Permission",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Photo Grid
        if (photos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = null,
                        tint = LumoraTextMuted,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Photos Found",
                        color = LumoraTextLight,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Capture photos with camera or import photos to build your gallery.",
                        color = LumoraTextMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    if (!hasMediaPermission) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { mediaPermissionLauncher.launch(requiredStoragePermission) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LumoraGold,
                                contentColor = LumoraDarkBg
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Grant Media Permission", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 120.dp),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(photos, key = { it.uri }) { photo ->
                    val isSelected = uiState.selectedPhotoUris.contains(photo.uri)
                    GalleryPhotoCard(
                        photo = photo,
                        isSelected = isSelected,
                        isMultiSelecting = uiState.isMultiSelecting,
                        onPhotoClick = {
                            if (uiState.isMultiSelecting) {
                                viewModel.toggleSelection(photo.uri)
                            } else {
                                viewModel.showDetailDialog(photo)
                            }
                        },
                        onPhotoLongClick = {
                            viewModel.toggleSelection(photo.uri)
                        },
                        onToggleFavorite = {
                            viewModel.toggleFavorite(photo.uri)
                        }
                    )
                }
            }
        }
    }

    // Photo Detail Dialog
    uiState.selectedPhotoForDetail?.let { photo ->
        PhotoDetailDialog(
            photo = photo,
            onDismiss = { viewModel.dismissDetailDialog() },
            onOpenInEditor = {
                viewModel.dismissDetailDialog()
                onOpenInEditor(photo.uri, photo.editDocument)
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GalleryPhotoCard(
    photo: GalleryPhoto,
    isSelected: Boolean,
    isMultiSelecting: Boolean,
    onPhotoClick: () -> Unit,
    onPhotoLongClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = LumoraSurface),
        modifier = modifier
            .aspectRatio(1f)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) LumoraGold else LumoraBorder,
                shape = RoundedCornerShape(8.dp)
            )
            .combinedClickable(
                onClick = onPhotoClick,
                onLongClick = onPhotoLongClick
            )
    ) {
        val context = LocalContext.current
        val imageRequest = remember(photo.uri) {
            ImageRequest.Builder(context)
                .data(photo.uri)
                .size(240, 240)
                .crossfade(true)
                .build()
        }

        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = imageRequest,
                contentDescription = photo.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Filter indicator badge
            if (!photo.filterName.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.75f), shape = RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = photo.filterName,
                        color = LumoraGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Favorite button
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            ) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (photo.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (photo.isFavorite) Color.Red else Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            // Multi-selection checkmark indicator
            if (isMultiSelecting) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .size(22.dp)
                        .background(Color.Black.copy(alpha = 0.6f), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = "Selection",
                        tint = if (isSelected) LumoraGold else LumoraTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PhotoDetailDialog(
    photo: GalleryPhoto,
    onDismiss: () -> Unit,
    onOpenInEditor: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()) }
    val formattedDate = remember(photo.dateTaken) { dateFormat.format(Date(photo.dateTaken)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LumoraSurface,
        title = {
            Text(
                text = photo.title,
                color = LumoraTextLight,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(LumoraDarkBg)
                ) {
                    AsyncImage(
                        model = photo.uri,
                        contentDescription = photo.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))

                DetailRow(label = "Date Taken", value = formattedDate)
                DetailRow(label = "Resolution", value = photo.resolution)
                if (!photo.filterName.isNullOrEmpty()) {
                    DetailRow(label = "Filter Preset", value = photo.filterName)
                }
                DetailRow(label = "Camera", value = photo.exifCameraModel)
                DetailRow(label = "EXIF Info", value = "${photo.exifIso} | ${photo.exifAperture} | ${photo.exifShutterSpeed}")
            }
        },
        confirmButton = {
            Button(
                onClick = onOpenInEditor,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LumoraGold,
                    contentColor = LumoraDarkBg
                )
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open in Editor", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = LumoraTextMuted)
            }
        }
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 12.sp, color = LumoraTextMuted)
        Text(text = value, fontSize = 12.sp, color = LumoraTextLight, fontWeight = FontWeight.SemiBold)
    }
}
