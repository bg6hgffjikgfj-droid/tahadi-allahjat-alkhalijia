package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CorrectEmerald
import com.example.ui.theme.GulfTeal
import com.example.ui.theme.GulfTealLight
import com.example.ui.theme.HennaTerracotta
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SaffronGoldBright
import kotlin.random.Random

private data class ConfettiParticle(
    val xFraction: Float,
    val startYFraction: Float,
    val speedFactor: Float,
    val drift: Float,
    val sizeDp: Float,
    val color: Color,
    val initialRotation: Float,
    val spinSpeed: Float
)

@Composable
fun ConfettiCanvas(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true
) {
    if (!isPlaying) return

    val progress = remember { Animatable(0f) }
    val particles = remember {
        val palette = listOf(
            SaffronGoldBright,
            GulfTeal,
            SaffronGold,
            CorrectEmerald,
            HennaTerracotta,
            GulfTealLight
        )
        List(56) {
            ConfettiParticle(
                xFraction = Random.nextFloat(),
                startYFraction = -Random.nextFloat() * 0.45f,
                speedFactor = 0.7f + Random.nextFloat() * 0.9f,
                drift = (Random.nextFloat() - 0.5f) * 0.16f,
                sizeDp = 7f + Random.nextFloat() * 7f,
                color = palette[it % palette.size],
                initialRotation = Random.nextFloat() * 360f,
                spinSpeed = (Random.nextFloat() - 0.5f) * 540f
            )
        }
    }

    LaunchedEffect(isPlaying) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 3200, easing = LinearEasing)
        )
    }

    val t = progress.value
    if (t >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val alpha = (1f - (t * t)).coerceIn(0f, 1f)
        particles.forEach { p ->
            val x = (p.xFraction + p.drift * t) * size.width
            val y = (p.startYFraction + p.speedFactor * t * 1.35f) * size.height
            if (y in -40f..(size.height + 40f)) {
                val pxSize = p.sizeDp.dp.toPx()
                val angle = p.initialRotation + p.spinSpeed * t
                rotate(degrees = angle, pivot = Offset(x, y)) {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(x - pxSize / 2f, y - pxSize / 3f),
                        size = Size(pxSize, pxSize * 0.6f)
                    )
                }
            }
        }
    }
}
