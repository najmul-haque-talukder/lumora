package com.example.lumora.ui.camera

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lumora.data.model.FilterCategory
import com.example.lumora.data.model.FilterPreset
import com.example.lumora.ui.theme.IbmPlexSansCondensed
import kotlin.math.roundToInt

enum class CameraFilterCategoryTab(val label: String) {
    ALL("All"),
    FAVORITES("❤️ Favorites"),
    CINEMATIC("Cinematic"),
    GLOW("Glow"),
    RETRO("Retro"),
    WARM("Warm"),
    ANALOG("Analog"),
    EDITORIAL("Editorial"),
    CREATIVE("Creative")
}

@Composable
fun FilterSelectorBar(
    filters: List<FilterPreset>,
    activeFilter: FilterPreset,
    intensity: Float,
    isIntensitySliderVisible: Boolean,
    favoriteFilterIds: Set<Int>,
    onFilterSelected: (FilterPreset) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onIntensityChanged: (Float) -> Unit,
    modifier: Modifier = Modifier,
    glowIntensity: Float = 0f,
    onGlowChanged: (Float) -> Unit = {},
    accentColor: Color = Color(0xFFD6A15D)
) {
    val listState = rememberLazyListState()
    var selectedTab by remember { mutableStateOf(CameraFilterCategoryTab.ALL) }

    val displayedFilters = remember(filters, favoriteFilterIds, selectedTab) {
        when (selectedTab) {
            CameraFilterCategoryTab.ALL -> filters
            CameraFilterCategoryTab.FAVORITES -> filters.filter { favoriteFilterIds.contains(it.id) }
            CameraFilterCategoryTab.CINEMATIC -> filters.filter { it.category == FilterCategory.CINEMATIC }
            CameraFilterCategoryTab.GLOW -> filters.filter { it.category == FilterCategory.GLOW_DREAMY }
            CameraFilterCategoryTab.RETRO -> filters.filter { it.category == FilterCategory.RETRO_NOSTALGIA }
            CameraFilterCategoryTab.WARM -> filters.filter { it.category == FilterCategory.WARM_GOLDEN }
            CameraFilterCategoryTab.ANALOG -> filters.filter { it.category == FilterCategory.ANALOG_FILM }
            CameraFilterCategoryTab.EDITORIAL -> filters.filter { it.category == FilterCategory.MODERN_EDITORIAL }
            CameraFilterCategoryTab.CREATIVE -> filters.filter { it.category == FilterCategory.CREATIVE_EXPERIMENTAL }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xCC101010))
            .padding(vertical = 6.dp)
    ) {
        // Category Pills (Top Strip)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
        ) {
            items(CameraFilterCategoryTab.entries.toTypedArray()) { tab ->
                val isSelected = selectedTab == tab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) accentColor else Color.White.copy(alpha = 0.1f))
                        .clickable { selectedTab = tab }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = tab.label,
                        color = if (isSelected) Color.Black else Color.White.copy(alpha = 0.85f),
                        fontFamily = IbmPlexSansCondensed,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        // Filter & Glow Intensity Sliders (Animated visibility)
        AnimatedVisibility(
            visible = isIntensitySliderVisible,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            ) {
                // Filter Intensity Row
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
                    Spacer(modifier = Modifier.width(12.dp))
                    Slider(
                        value = intensity,
                        onValueChange = onIntensityChanged,
                        valueRange = 0f..1f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = accentColor,
                            activeTrackColor = accentColor,
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "${(intensity * 100).roundToInt()}%",
                        color = accentColor,
                        fontFamily = IbmPlexSansCondensed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(40.dp),
                        textAlign = TextAlign.End
                    )
                }

                // Universal Glow Slider Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Glow Bloom",
                        color = Color(0xFFF4F0E8),
                        fontFamily = IbmPlexSansCondensed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Slider(
                        value = glowIntensity,
                        onValueChange = onGlowChanged,
                        valueRange = 0f..1f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFFFFD54F),
                            activeTrackColor = Color(0xFFFFD54F),
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "${(glowIntensity * 100).roundToInt()}%",
                        color = Color(0xFFFFD54F),
                        fontFamily = IbmPlexSansCondensed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(40.dp),
                        textAlign = TextAlign.End
                    )
                }
            }
        }

        // Horizontal Filter Preset Carousel
        if (displayedFilters.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No favorite filters yet. Tap ❤️ on any filter!",
                    color = Color.White.copy(alpha = 0.6f),
                    fontFamily = IbmPlexSansCondensed,
                    fontSize = 12.sp
                )
            }
        } else {
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(displayedFilters, key = { it.id }) { filter ->
                    val isSelected = (filter.id == activeFilter.id)
                    val isFavorite = favoriteFilterIds.contains(filter.id)
                    FilterPresetItem(
                        filter = filter,
                        isSelected = isSelected,
                        isFavorite = isFavorite,
                        accentColor = accentColor,
                        onClick = { onFilterSelected(filter) },
                        onToggleFavorite = { onToggleFavorite(filter.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun FilterPresetItem(
    filter: FilterPreset,
    isSelected: Boolean,
    isFavorite: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val categoryGradient = getCategoryGradient(filter.category)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(categoryGradient))
                .border(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    color = if (isSelected) accentColor else Color.White.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            // Category label / ID badge
            Text(
                text = filter.name.take(3).uppercase(),
                color = Color.White,
                fontFamily = IbmPlexSansCondensed,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            // Favorite Heart Icon Button (Top Right)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .clickable { onToggleFavorite() }
                    .padding(2.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite Filter",
                    tint = if (isFavorite) Color.Red else Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                        .align(Alignment.BottomEnd)
                        .padding(2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = filter.name,
            color = if (isSelected) accentColor else Color(0xFFF4F0E8).copy(alpha = 0.8f),
            fontFamily = IbmPlexSansCondensed,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

private fun getCategoryGradient(category: FilterCategory): List<Color> {
    return when (category) {
        FilterCategory.RETRO_NOSTALGIA -> listOf(Color(0xFF8E24AA), Color(0xFFD81B60))
        FilterCategory.WARM_GOLDEN -> listOf(Color(0xFFF57C00), Color(0xFFFFB300))
        FilterCategory.GLOW_DREAMY -> listOf(Color(0xFFEC407A), Color(0xFFAB47BC))
        FilterCategory.CINEMATIC -> listOf(Color(0xFF0288D1), Color(0xFF009688))
        FilterCategory.ANALOG_FILM -> listOf(Color(0xFF5D4037), Color(0xFF8D6E63))
        FilterCategory.MODERN_EDITORIAL -> listOf(Color(0xFF37474F), Color(0xFF78909C))
        FilterCategory.CREATIVE_EXPERIMENTAL -> listOf(Color(0xFF7C4DFF), Color(0xFF00BCD4))
    }
}
