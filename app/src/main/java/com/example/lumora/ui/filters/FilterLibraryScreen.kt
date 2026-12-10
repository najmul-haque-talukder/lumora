package com.example.lumora.ui.filters

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lumora.core.filter.FilterEngine
import com.example.lumora.core.filter.FilterSampleGenerator
import com.example.lumora.data.model.FilterPreset
import com.example.lumora.ui.theme.LumoraBorder
import com.example.lumora.ui.theme.LumoraDarkBg
import com.example.lumora.ui.theme.LumoraGold
import com.example.lumora.ui.theme.LumoraSurface
import com.example.lumora.ui.theme.LumoraTextLight
import com.example.lumora.ui.theme.LumoraTextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterLibraryScreen(
    viewModel: FilterLibraryViewModel,
    onUseInCamera: (FilterPreset) -> Unit,
    onApplyInEditor: (FilterPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val filters by viewModel.displayedFilters.collectAsState()
    val filterEngine = remember { FilterEngine() }

    var isSearchVisible by remember { mutableStateOf(false) }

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
                Text(
                    text = "LUMORA Filter Library",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = LumoraTextLight
                )
            },
            actions = {
                IconButton(onClick = { isSearchVisible = !isSearchVisible }) {
                    Icon(Icons.Rounded.Search, contentDescription = "Search Filters", tint = LumoraTextLight)
                }
            }
        )

        // Animated Search Box
        AnimatedVisibility(visible = isSearchVisible) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search preset by name or style...", color = LumoraTextMuted) },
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
            selectedTabIndex = uiState.activeTab.ordinal,
            containerColor = LumoraSurface,
            contentColor = LumoraGold,
            edgePadding = 16.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[uiState.activeTab.ordinal]),
                    color = LumoraGold
                )
            }
        ) {
            FilterLibraryTab.entries.forEach { tab ->
                val isSelected = uiState.activeTab == tab
                Tab(
                    selected = isSelected,
                    onClick = { viewModel.setActiveTab(tab) },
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

        // Filter Grid
        if (filters.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = LumoraTextMuted, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "No Filters Found", color = LumoraTextLight, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Try another category tab or clear search query.", color = LumoraTextMuted, fontSize = 13.sp, textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 140.dp),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filters, key = { it.id }) { filter ->
                    val isFavorite = uiState.favoriteFilterIds.contains(filter.id)
                    FilterCardItem(
                        filter = filter,
                        filterEngine = filterEngine,
                        isFavorite = isFavorite,
                        onClick = { viewModel.showFilterDetail(filter) },
                        onToggleFavorite = { viewModel.toggleFavorite(filter.id) }
                    )
                }
            }
        }
    }

    // Filter Detail Modal
    uiState.selectedFilterDetail?.let { detail ->
        FilterDetailModal(
            detailState = detail,
            filterEngine = filterEngine,
            onIntensityChange = { viewModel.updateDetailIntensity(it) },
            onBeforeAfterToggle = { viewModel.toggleDetailBeforeAfter(it) },
            onDismiss = { viewModel.dismissDetailModal() },
            onUseInCamera = {
                viewModel.dismissDetailModal()
                onUseInCamera(detail.filter)
            },
            onApplyInEditor = {
                viewModel.dismissDetailModal()
                onApplyInEditor(detail.filter)
            }
        )
    }
}

@Composable
fun FilterCardItem(
    filter: FilterPreset,
    filterEngine: FilterEngine,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val baseBitmap = remember { FilterSampleGenerator.getBaseSampleBitmap().asImageBitmap() }
    val samplePreviewBitmap by produceState(initialValue = baseBitmap, key1 = filter.id) {
        val bitmap = FilterSampleGenerator.getFilteredThumbnail(filterEngine, filter, 1.0f)
        value = bitmap.asImageBitmap()
    }

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = LumoraSurface),
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.85f)
            .border(1.dp, LumoraBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Live Filtered Sample Image Bitmap Preview
            Image(
                bitmap = samplePreviewBitmap,
                contentDescription = filter.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Category tag overlay
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = filter.category.displayName,
                    fontSize = 8.sp,
                    color = LumoraGold,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Favorite button overlay
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(32.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Color.Red else Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp)
                )
            }

            // Bottom Translucent Dark Name & Description Panel
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.8f))
                    .padding(8.dp)
            ) {
                Text(
                    text = filter.name,
                    color = LumoraGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = filter.description,
                    color = LumoraTextLight.copy(alpha = 0.85f),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun FilterDetailModal(
    detailState: FilterDetailState,
    filterEngine: FilterEngine,
    onIntensityChange: (Float) -> Unit,
    onBeforeAfterToggle: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onUseInCamera: () -> Unit,
    onApplyInEditor: () -> Unit
) {
    val filter = detailState.filter

    val baseBitmap = remember { FilterSampleGenerator.getBaseSampleBitmap().asImageBitmap() }
    val samplePreviewBitmap by produceState(
        initialValue = baseBitmap,
        key1 = filter.id,
        key2 = detailState.intensity,
        key3 = detailState.showOriginal
    ) {
        if (detailState.showOriginal) {
            value = baseBitmap
        } else {
            val bitmap = FilterSampleGenerator.getFilteredThumbnail(filterEngine, filter, detailState.intensity)
            value = bitmap.asImageBitmap()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LumoraSurface,
        title = {
            Column {
                Text(
                    text = filter.name,
                    color = LumoraGold,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = filter.category.displayName,
                    color = LumoraTextMuted,
                    fontSize = 12.sp
                )
            }
        },
        text = {
            Column {
                Text(
                    text = filter.description,
                    color = LumoraTextLight,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Sample Preview Box with Live Filtered Image & Hold Before / After
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    onBeforeAfterToggle(true)
                                    tryAwaitRelease()
                                    onBeforeAfterToggle(false)
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = samplePreviewBitmap,
                        contentDescription = filter.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Overlay indicator badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                            .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Compare,
                                contentDescription = null,
                                tint = LumoraGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (detailState.showOriginal) "ORIGINAL (BEFORE)" else "FILTERED (${(detailState.intensity * 100).toInt()}%)",
                                color = LumoraTextLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Intensity Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Filter Intensity", color = LumoraTextLight, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = "${(detailState.intensity * 100).toInt()}%", color = LumoraGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = detailState.intensity,
                    onValueChange = onIntensityChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = LumoraGold,
                        activeTrackColor = LumoraGold,
                        inactiveTrackColor = LumoraBorder
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onUseInCamera,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = LumoraGold, contentColor = LumoraDarkBg)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Use in Camera", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onApplyInEditor,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = LumoraBorder, contentColor = LumoraTextLight)
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Apply in Editor", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = LumoraTextMuted)
            }
        }
    )
}
