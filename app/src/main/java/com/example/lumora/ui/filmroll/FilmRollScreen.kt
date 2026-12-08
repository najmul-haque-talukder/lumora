package com.example.lumora.ui.filmroll

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.lumora.data.model.EditDocument
import com.example.lumora.ui.theme.LumoraBorder
import com.example.lumora.ui.theme.LumoraDarkBg
import com.example.lumora.ui.theme.LumoraGold
import com.example.lumora.ui.theme.LumoraSurface
import com.example.lumora.ui.theme.LumoraTextLight
import com.example.lumora.ui.theme.LumoraTextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilmRollScreen(
    viewModel: FilmRollViewModel,
    onOpenInEditor: (String, EditDocument?) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var isFilterMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LumoraDarkBg)
    ) {
        // Header TopBar
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = LumoraSurface,
                titleContentColor = LumoraTextLight
            ),
            title = {
                Text(
                    text = "ROLL #${String.format("%02d", uiState.rollNumber)} • ${uiState.capturedFrames.size}/${uiState.rollCapacity}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = LumoraGold,
                    fontFamily = FontFamily.Monospace
                )
            },
            actions = {
                if (uiState.isRollComplete) {
                    IconButton(onClick = { viewModel.startNewRoll() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "New Roll", tint = LumoraGold)
                    }
                }
            }
        )

        // Vintage Mechanical Counter Display Widget
        VintageFilmCounterWidget(
            rollNumber = uiState.rollNumber,
            currentCount = uiState.capturedFrames.size,
            totalCapacity = uiState.rollCapacity,
            filterName = uiState.selectedFilter.name,
            isComplete = uiState.isRollComplete
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Main content area: Controls or Contact Sheet
        if (!uiState.isRollComplete) {
            // Shooting Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Roll Capacity Toggle (24 vs 36) & Filter Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Capacity Toggle
                    Row(
                        modifier = Modifier
                            .background(LumoraSurface, RoundedCornerShape(8.dp))
                            .border(1.dp, LumoraBorder, RoundedCornerShape(8.dp))
                            .padding(4.dp)
                    ) {
                        listOf(24, 36).forEach { cap ->
                            val isSelected = uiState.rollCapacity == cap
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) LumoraGold else Color.Transparent)
                                    .clickable(enabled = uiState.capturedFrames.isEmpty()) {
                                        viewModel.setRollCapacity(cap)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${cap} exp",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) LumoraDarkBg else LumoraTextMuted
                                )
                            }
                        }
                    }

                    // Single Filter for Roll Selector
                    Box {
                        OutlinedButton(
                            onClick = { if (uiState.capturedFrames.isEmpty()) isFilterMenuExpanded = true },
                            border = androidx.compose.foundation.BorderStroke(1.dp, LumoraGold),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Rounded.FilterList, contentDescription = null, tint = LumoraGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = uiState.selectedFilter.name,
                                color = LumoraGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        DropdownMenu(
                            expanded = isFilterMenuExpanded,
                            onDismissRequest = { isFilterMenuExpanded = false },
                            modifier = Modifier.background(LumoraSurface)
                        ) {
                            uiState.availableFilters.forEach { filter ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = filter.name,
                                            color = if (uiState.selectedFilter.id == filter.id) LumoraGold else LumoraTextLight
                                        )
                                    },
                                    onClick = {
                                        viewModel.setFilter(filter)
                                        isFilterMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Expose Frame Button
                Button(
                    onClick = { viewModel.captureFrame() },
                    enabled = !uiState.isCapturingFrame && uiState.capturedFrames.size < uiState.rollCapacity,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LumoraGold,
                        contentColor = LumoraDarkBg
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (uiState.isCapturingFrame) "Exposing Frame..." else "Expose Frame (${uiState.capturedFrames.size + 1}/${uiState.rollCapacity})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (uiState.capturedFrames.isNotEmpty()) {
                    TextButton(onClick = { viewModel.completeRollManually() }) {
                        Text(text = "Finish & Develop Roll Early", color = LumoraGold, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Contact Sheet Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (uiState.isRollComplete) "35mm Contact Sheet Grid" else "Captured Exposures (${uiState.capturedFrames.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = LumoraTextLight
            )
            if (uiState.isRollComplete) {
                Button(
                    onClick = { viewModel.startNewRoll() },
                    colors = ButtonDefaults.buttonColors(containerColor = LumoraGold, contentColor = LumoraDarkBg),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Roll", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Contact Sheet Film Strip Grid
        if (uiState.capturedFrames.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Movie, contentDescription = null, tint = LumoraTextMuted, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Empty Film Roll", color = LumoraTextLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Press 'Expose Frame' to capture photos into this roll.",
                        color = LumoraTextMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF080808))
            ) {
                items(uiState.capturedFrames, key = { it.id }) { frame ->
                    FilmFrameCard(
                        frame = frame,
                        onClick = { viewModel.selectFrameForReview(frame) }
                    )
                }
            }
        }
    }

    // Frame Review Modal
    uiState.selectedFrameForReview?.let { frame ->
        AlertDialog(
            onDismissRequest = { viewModel.selectFrameForReview(null) },
            containerColor = LumoraSurface,
            title = {
                Text(
                    text = "Frame #${frame.frameIndex} • ${frame.filterName}",
                    color = LumoraTextLight,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(LumoraDarkBg)
                ) {
                    AsyncImage(
                        model = frame.imageUri,
                        contentDescription = "Frame preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.selectFrameForReview(null)
                        onOpenInEditor(frame.imageUri, null)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LumoraGold, contentColor = LumoraDarkBg)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit Frame", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.selectFrameForReview(null) }) {
                    Text("Close", color = LumoraTextMuted)
                }
            }
        )
    }
}

@Composable
fun VintageFilmCounterWidget(
    rollNumber: Int,
    currentCount: Int,
    totalCapacity: Int,
    filterName: String,
    isComplete: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        color = LumoraSurface,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, LumoraBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mechanical Circular Dial
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(Color(0xFF141210), CircleShape)
                    .border(2.dp, LumoraGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$currentCount",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = LumoraGold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "EXP",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = LumoraTextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Information details
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "ROLL #${String.format("%02d", rollNumber)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = LumoraTextLight,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .background(
                                if (isComplete) Color(0xFF2E7D32) else Color(0xFFD84315),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isComplete) "READY" else "SHOOTING",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Film Stock: $filterName",
                    fontSize = 12.sp,
                    color = LumoraGold,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Capacity: $totalCapacity Exposures",
                    fontSize = 11.sp,
                    color = LumoraTextMuted
                )
            }
        }
    }
}

@Composable
fun FilmFrameCard(
    frame: FilmRollFrame,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(0.85f)
            .background(Color.Black, RoundedCornerShape(4.dp))
            .border(1.dp, LumoraBorder, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Sprocket Holes
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .background(Color(0xFF101010)),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(4) {
                    Box(
                        modifier = Modifier
                            .size(6.dp, 4.dp)
                            .background(Color(0xFF222222), RoundedCornerShape(1.dp))
                    )
                }
            }

            // Photo image
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            ) {
                AsyncImage(
                    model = frame.imageUri,
                    contentDescription = "Frame #${frame.frameIndex}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = "${frame.frameIndex}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = LumoraGold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }

            // Bottom Sprocket Holes
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .background(Color(0xFF101010)),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(4) {
                    Box(
                        modifier = Modifier
                            .size(6.dp, 4.dp)
                            .background(Color(0xFF222222), RoundedCornerShape(1.dp))
                    )
                }
            }
        }
    }
}
