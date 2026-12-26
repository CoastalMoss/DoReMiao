package com.doremiao.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.doremiao.app.ui.theme.DoReMiaoColors
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    val xFraction: Float,
    val startYOffset: Float,
    val speed: Float,
    val sizePx: Float,
    val color: Color,
    val swayAmplitude: Float,
    val spinSpeed: Float
)

@Composable
fun ConfettiOverlay(modifier: Modifier = Modifier) {
    val palette = listOf(
        DoReMiaoColors.GingerPrimary,
        DoReMiaoColors.TealSecondary,
        DoReMiaoColors.GoldStar,
        DoReMiaoColors.SuccessGreen,
        DoReMiaoColors.BerryPurple,
        Color(0xFFFF7597)
    )

    val pieces = remember {
        val rng = Random(42)
        List(36) {
            ConfettiPiece(
                xFraction = rng.nextFloat(),
                startYOffset = rng.nextFloat(),
                speed = 0.45f + rng.nextFloat() * 0.55f,
                sizePx = 10f + rng.nextFloat() * 12f,
                color = palette[it % palette.size],
                swayAmplitude = 18f + rng.nextFloat() * 32f,
                spinSpeed = 120f + rng.nextFloat() * 240f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing)
        ),
        label = "confettiFall"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        pieces.forEach { p ->
            val yFrac = (p.startYOffset + progress * p.speed) % 1.15f - 0.1f
            val y = yFrac * h
            val x = p.xFraction * w + sin((progress * 6.28f + p.startYOffset * 10f).toDouble()).toFloat() * p.swayAmplitude
            val angle = (progress * p.spinSpeed + p.startYOffset * 360f) % 360f
            rotate(angle, pivot = Offset(x, y)) {
                drawRect(
                    color = p.color.copy(alpha = 0.85f),
                    topLeft = Offset(x - p.sizePx / 2f, y - p.sizePx * 0.35f),
                    size = Size(p.sizePx, p.sizePx * 0.65f)
                )
            }
        }
    }
}
