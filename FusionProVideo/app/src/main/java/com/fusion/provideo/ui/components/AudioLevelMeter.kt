package com.fusion.provideo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.fusion.provideo.ui.theme.FusionSuccess
import com.fusion.provideo.ui.theme.FusionWarning

/**
 * Real-time audio level meter with dual channel display
 */
@Composable
fun AudioLevelMeter(
    modifier: Modifier = Modifier,
    showPeaks: Boolean = true
) {
    // Simulated audio levels - in full implementation would connect to AudioMeter
    val leftLevel by remember { mutableStateOf(0.3f) }
    val rightLevel by remember { mutableStateOf(0.4f) }
    val leftPeak by remember { mutableStateOf(0.35f) }
    val rightPeak by remember { mutableStateOf(0.45f) }

    Row(
        modifier = modifier
            .fillMaxHeight()
            .width(40.dp)
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(2.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // Left Channel
        LevelBar(
            level = leftLevel,
            peak = if (showPeaks) leftPeak else 0f,
            color = FusionSuccess
        )

        // Right Channel
        LevelBar(
            level = rightLevel,
            peak = if (showPeaks) rightPeak else 0f,
            color = FusionSuccess
        )
    }
}

@Composable
private fun LevelBar(
    level: Float,
    peak: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val normalizedLevel = level.coerceIn(0f, 1f)
    val normalizedPeak = peak.coerceIn(0f, 1f)

    Canvas(modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Draw background
        drawRoundRect(
            color = Color.DarkGray.copy(alpha = 0.3f),
            topLeft = Offset.Zero,
            size = Size(width, height),
            cornerRadius = CornerRadius(2.dp.toPx())
        )

        // Calculate level height (inverted - grows from bottom)
        val levelHeight = height * normalizedLevel
        val peakY = height * (1 - normalizedPeak)

        // Determine color based on level
        val barColor = when {
            normalizedLevel > 0.9f -> FusionWarning
            normalizedLevel > 0.7f -> color.copy(green = 0.8f)
            else -> color
        }

        // Draw level bar
        drawRoundRect(
            color = barColor,
            topLeft = Offset(0f, height - levelHeight),
            size = Size(width, levelHeight),
            cornerRadius = CornerRadius(2.dp.toPx())
        )

        // Draw peak indicator
        if (peak > 0.01f) {
            drawLine(
                color = Color.White,
                start = Offset(0f, peakY),
                end = Offset(width, peakY),
                strokeWidth = 2.dp.toPx()
            )
        }

        // Draw threshold markers
        val warningY = height * 0.7f
        val clipY = height * 0.9f

        drawLine(
            color = Color.Yellow.copy(alpha = 0.5f),
            start = Offset(0f, warningY),
            end = Offset(width, warningY),
            strokeWidth = 1.dp.toPx()
        )

        drawLine(
            color = Color.Red.copy(alpha = 0.5f),
            start = Offset(0f, clipY),
            end = Offset(width, clipY),
            strokeWidth = 1.dp.toPx()
        )
    }
}
