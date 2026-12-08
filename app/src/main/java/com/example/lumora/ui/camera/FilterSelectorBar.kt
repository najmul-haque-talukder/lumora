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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

@Composable
fun FilterSelectorBar(
    filters: List<FilterPreset>,
    activeFilter: FilterPreset,
    intensity: Float,
    isIntensitySliderVisible: Boolean,
    onFilterSelected: (FilterPreset) -> Unit,
    onIntensityChanged: (Float) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = Color(0xFFD6A15D)
) {
    val listState = rememberLazyListState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xCC101010))
            .padding(vertical = 8.dp)
    ) {
        // Filter Intensity Slider (Animated visibility)
        AnimatedVisibility(
            visible = isIntensitySliderVisible,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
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
        }

        // Horizontal Filter Preset Carousel
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(filters, key = { it.id }) { filter ->
                val isSelected = (filter.id == activeFilter.id)
                FilterPresetItem(
                    filter = filter,
                    isSelected = isSelected,
                    accentColor = accentColor,
                    onClick = { onFilterSelected(filter) }
                )
            }
        }
    }
}

@Composable
fun FilterPresetItem(
    filter: FilterPreset,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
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

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                        .align(Alignment.TopEnd)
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
