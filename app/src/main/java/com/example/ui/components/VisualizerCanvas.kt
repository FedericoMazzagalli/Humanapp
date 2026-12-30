package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.OrangeGlow
import com.example.ui.theme.VibrantOrange
import com.example.ui.theme.VibrantOrangeLight
import kotlin.math.sin

@Composable
fun VisualizerCanvas(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 80.dp,
    barCount: Int = 24
) {
    val infiniteTransition = rememberInfiniteTransition(label = "visualizer")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val width = size.width
        val canvasHeight = size.height
        val totalSpacing = width * 0.2f
        val barWidth = (width - totalSpacing) / barCount
        val gap = totalSpacing / (barCount - 1).coerceAtLeast(1)

        val gradient = Brush.verticalGradient(
            colors = listOf(
                VibrantOrangeLight,
                VibrantOrange,
                OrangeGlow
            )
        )

        for (i in 0 until barCount) {
            val x = i * (barWidth + gap)
            val normalizedIndex = i.toFloat() / barCount
            
            val factor = if (isPlaying) {
                val wave1 = sin(phase + normalizedIndex * Math.PI * 3).toFloat()
                val wave2 = sin(phase * 1.5f + normalizedIndex * Math.PI * 5).toFloat()
                ((wave1 * 0.5f + wave2 * 0.5f) + 1f) / 2f
            } else {
                0.15f + 0.1f * sin(normalizedIndex * Math.PI * 2).toFloat()
            }

            val currentBarHeight = (canvasHeight * 0.15f) + (canvasHeight * 0.8f * factor)
            val y = canvasHeight - currentBarHeight

            drawRoundRect(
                brush = gradient,
                topLeft = Offset(x, y),
                size = Size(barWidth, currentBarHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
