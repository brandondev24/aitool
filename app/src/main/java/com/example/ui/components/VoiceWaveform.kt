package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArcCyan

@Composable
fun VoiceWaveform(
    isSpeaking: Boolean,
    modifier: Modifier = Modifier,
    waveColor: Color = ArcCyan
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(modifier = modifier.fillMaxWidth().height(24.dp)) {
        val width = size.width
        val height = size.height
        val midY = height / 2f
        val numBars = 24
        val step = width / numBars

        for (i in 0 until numBars) {
            val x = i * step + step / 2f
            val amplitude = if (isSpeaking) {
                (Math.sin((i.toFloat() * 0.4f + phase).toDouble()).toFloat() * 0.5f + 0.5f) * (height / 2.5f) + 4.dp.toPx()
            } else {
                4.dp.toPx()
            }

            drawLine(
                color = waveColor.copy(alpha = if (isSpeaking) 0.9f else 0.4f),
                start = Offset(x, midY - amplitude),
                end = Offset(x, midY + amplitude),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
