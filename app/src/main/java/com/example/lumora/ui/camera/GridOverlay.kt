package com.example.lumora.ui.camera

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.lumora.data.model.GridOverlayType

@Composable
fun GridOverlay(
    gridType: GridOverlayType,
    modifier: Modifier = Modifier,
    lineColor: Color = Color.White.copy(alpha = 0.4f)
) {
    if (gridType == GridOverlayType.NONE) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val strokeWidth = 1.dp.toPx()

        when (gridType) {
            GridOverlayType.RULE_OF_THIRDS -> {
                // Vertical lines at 1/3 and 2/3
                val x1 = width / 3f
                val x2 = width * 2f / 3f
                drawLine(lineColor, Offset(x1, 0f), Offset(x1, height), strokeWidth)
                drawLine(lineColor, Offset(x2, 0f), Offset(x2, height), strokeWidth)

                // Horizontal lines at 1/3 and 2/3
                val y1 = height / 3f
                val y2 = height * 2f / 3f
                drawLine(lineColor, Offset(0f, y1), Offset(width, y1), strokeWidth)
                drawLine(lineColor, Offset(0f, y2), Offset(width, y2), strokeWidth)
            }

            GridOverlayType.GOLDEN_RATIO -> {
                // Golden ratio constants ~0.382 and 0.618
                val x1 = width * 0.382f
                val x2 = width * 0.618f
                drawLine(lineColor, Offset(x1, 0f), Offset(x1, height), strokeWidth)
                drawLine(lineColor, Offset(x2, 0f), Offset(x2, height), strokeWidth)

                val y1 = height * 0.382f
                val y2 = height * 0.618f
                drawLine(lineColor, Offset(0f, y1), Offset(width, y1), strokeWidth)
                drawLine(lineColor, Offset(0f, y2), Offset(width, y2), strokeWidth)
            }

            GridOverlayType.SQUARE -> {
                // Draw 1:1 center square guide
                val side = minOf(width, height)
                val left = (width - side) / 2f
                val top = (height - side) / 2f

                drawRect(
                    color = lineColor,
                    topLeft = Offset(left, top),
                    size = Size(side, side),
                    style = Stroke(
                        width = strokeWidth * 1.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                    )
                )
            }

            GridOverlayType.NONE -> {}
        }
    }
}
