package com.example.lumora.ui.camera

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lumora.ui.theme.IbmPlexSansCondensed
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun FocusIndicator(
    focusPoint: Offset?,
    exposureEV: Float,
    focusAlpha: Float,
    isFocusing: Boolean,
    previewSize: IntSize,
    modifier: Modifier = Modifier,
    accentColor: Color = Color(0xFFD6A15D)
) {
    if (focusPoint == null) return

    val density = LocalDensity.current

    // Scale animation on tap
    val scaleAnim = remember { Animatable(1.4f) }
    LaunchedEffect(focusPoint) {
        scaleAnim.snapTo(1.4f)
        scaleAnim.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
        )
    }

    // Smooth overall alpha animation for auto-fade out
    val currentAlpha by animateFloatAsState(
        targetValue = focusAlpha,
        animationSpec = tween(durationMillis = 350),
        label = "FocusAlphaAnim"
    )

    // Pulsing glow infinite transition
    val infiniteTransition = rememberInfiniteTransition(label = "FocusGlowTransition")
    val pulsingGlowRadiusFraction by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulsingGlowRadius"
    )
    val pulsingGlowAlphaFraction by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulsingGlowAlpha"
    )

    if (currentAlpha > 0.01f) {
        val eightyDpPx = with(density) { 80.dp.toPx() }
        val fiftyTwoDpPx = with(density) { 52.dp.toPx() }
        val twentyFourDpPx = with(density) { 24.dp.toPx() }
        val trackHeightPx = with(density) { 110.dp.toPx() }

        val trackOffsetX = if (focusPoint.x + eightyDpPx > previewSize.width) {
            focusPoint.x - fiftyTwoDpPx
        } else {
            focusPoint.x + fiftyTwoDpPx
        }

        val minY = twentyFourDpPx
        val maxY = (previewSize.height.toFloat() - trackHeightPx - twentyFourDpPx).coerceAtLeast(minY)
        val trackStartY = (focusPoint.y - trackHeightPx / 2f).coerceIn(minY, maxY)
        val trackEndY = trackStartY + trackHeightPx

        val evClamped = exposureEV.coerceIn(-2.0f, 2.0f)
        val thumbFraction = (evClamped - (-2.0f)) / 4.0f
        val thumbY = trackEndY - thumbFraction * trackHeightPx

        Box(modifier = modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val baseRadius = 34.dp.toPx()
                val radius = baseRadius * scaleAnim.value

                // 1. Draw Outer Pulsing Glow Aura
                drawCircle(
                    color = accentColor.copy(alpha = pulsingGlowAlphaFraction * currentAlpha),
                    center = focusPoint,
                    radius = radius * pulsingGlowRadiusFraction,
                    style = Stroke(width = 4.dp.toPx())
                )

                // 2. Draw Main Outer Focus Ring
                drawCircle(
                    color = accentColor.copy(alpha = currentAlpha),
                    center = focusPoint,
                    radius = radius,
                    style = Stroke(width = 2.dp.toPx())
                )

                // 3. Draw Inner Target Center Dot
                drawCircle(
                    color = accentColor.copy(alpha = currentAlpha),
                    center = focusPoint,
                    radius = 3.dp.toPx()
                )

                // 4. Draw Precision Crosshair Ticks
                val tickLength = 7.dp.toPx()
                val gap = 4.dp.toPx()

                // Top Tick
                drawLine(
                    color = accentColor.copy(alpha = currentAlpha),
                    start = Offset(focusPoint.x, focusPoint.y - radius - tickLength - gap),
                    end = Offset(focusPoint.x, focusPoint.y - radius - gap),
                    strokeWidth = 2.dp.toPx()
                )
                // Bottom Tick
                drawLine(
                    color = accentColor.copy(alpha = currentAlpha),
                    start = Offset(focusPoint.x, focusPoint.y + radius + gap),
                    end = Offset(focusPoint.x, focusPoint.y + radius + tickLength + gap),
                    strokeWidth = 2.dp.toPx()
                )
                // Left Tick
                drawLine(
                    color = accentColor.copy(alpha = currentAlpha),
                    start = Offset(focusPoint.x - radius - tickLength - gap, focusPoint.y),
                    end = Offset(focusPoint.x - radius - gap, focusPoint.y),
                    strokeWidth = 2.dp.toPx()
                )
                // Right Tick
                drawLine(
                    color = accentColor.copy(alpha = currentAlpha),
                    start = Offset(focusPoint.x + radius + gap, focusPoint.y),
                    end = Offset(focusPoint.x + radius + tickLength + gap, focusPoint.y),
                    strokeWidth = 2.dp.toPx()
                )

                // 5. Vertical Brightness / Exposure Slider Track
                // Vertical track line
                drawLine(
                    color = Color.White.copy(alpha = 0.35f * currentAlpha),
                    start = Offset(trackOffsetX, trackStartY),
                    end = Offset(trackOffsetX, trackEndY),
                    strokeWidth = 2.dp.toPx()
                )

                // EV Step Ticks (-2, -1, 0, +1, +2)
                for (evStep in -2..2) {
                    val stepFraction = (evStep - (-2f)) / 4f
                    val stepY = trackEndY - stepFraction * trackHeightPx
                    drawLine(
                        color = accentColor.copy(alpha = 0.6f * currentAlpha),
                        start = Offset(trackOffsetX - 4.dp.toPx(), stepY),
                        end = Offset(trackOffsetX + 4.dp.toPx(), stepY),
                        strokeWidth = (if (evStep == 0) 2.dp.toPx() else 1.dp.toPx())
                    )
                }

                // Draw Golden Sun Thumb Circle Backdrop
                drawCircle(
                    color = accentColor.copy(alpha = currentAlpha),
                    center = Offset(trackOffsetX, thumbY),
                    radius = 12.dp.toPx()
                )
            }

            // Sun Icon centered over Golden Sun Thumb
            val sunSizePx = with(density) { 16.dp.toPx() }
            Box(
                modifier = Modifier.offset {
                    IntOffset(
                        (trackOffsetX - sunSizePx / 2f).roundToInt(),
                        (thumbY - sunSizePx / 2f).roundToInt()
                    )
                }
            ) {
                Icon(
                    imageVector = Icons.Outlined.WbSunny,
                    contentDescription = "Exposure Compensation",
                    tint = Color.Black.copy(alpha = currentAlpha),
                    modifier = Modifier.size(16.dp)
                )
            }

            // Live EV Value Text Badge
            val formattedEv = String.format(Locale.US, "%+.1f EV", exposureEV)
            val isRightAligned = focusPoint.x + eightyDpPx > previewSize.width
            val badgeX = if (isRightAligned) {
                trackOffsetX - with(density) { 68.dp.toPx() }
            } else {
                trackOffsetX + with(density) { 16.dp.toPx() }
            }

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            badgeX.roundToInt(),
                            (thumbY - with(density) { 10.dp.toPx() }).roundToInt()
                        )
                    }
                    .background(
                        color = Color.Black.copy(alpha = 0.75f * currentAlpha),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = formattedEv,
                    color = accentColor.copy(alpha = currentAlpha),
                    fontFamily = IbmPlexSansCondensed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
