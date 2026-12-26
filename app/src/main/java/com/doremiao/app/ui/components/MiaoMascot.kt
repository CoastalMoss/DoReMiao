package com.doremiao.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.doremiao.app.ui.theme.DoReMiaoColors
import com.doremiao.app.ui.theme.LocalDoReMiaoColors

enum class CatMood {
    IDLE,
    READING,
    LISTENING,
    HAPPY,
    EXCITED,
    ENCOURAGING,
    CELEBRATING
}

@Composable
fun MiaoMascot(
    mood: CatMood,
    modifier: Modifier = Modifier,
    size: Dp = 88.dp
) {
    val infinite = rememberInfiniteTransition(label = "miaoBob")
    val bob by infinite.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (mood == CatMood.EXCITED || mood == CatMood.CELEBRATING) 480 else 1350,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bobOffset"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val s = minOf(w, h) / 100f
        val dy = bob * s * 0.7f

        val furMain = Color(0xFFFFB870)
        val furCream = Color(0xFFFFF4E3)
        val furStripe = Color(0xFFD96D24)
        val earPink = Color(0xFFFFA9BC)
        val ink = Color(0xFF2B213A)
        val cheekPink = Color(0xFFFF8FAB)

        // Subtle warm backdrop circle
        val bgGlow = when (mood) {
            CatMood.HAPPY, CatMood.CELEBRATING -> DoReMiaoColors.SuccessGreen.copy(alpha = 0.16f)
            CatMood.EXCITED -> DoReMiaoColors.GoldStar.copy(alpha = 0.22f)
            CatMood.LISTENING -> DoReMiaoColors.TealSecondary.copy(alpha = 0.18f)
            CatMood.ENCOURAGING -> DoReMiaoColors.GingerPrimary.copy(alpha = 0.15f)
            else -> DoReMiaoColors.GingerPrimary.copy(alpha = 0.12f)
        }
        drawCircle(
            color = bgGlow,
            radius = 45f * s,
            center = Offset(50f * s, 54f * s)
        )

        // Headphone band behind ears in LISTENING mode
        if (mood == CatMood.LISTENING) {
            drawArc(
                color = DoReMiaoColors.TealDark,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(14f * s, 14f * s + dy),
                size = Size(72f * s, 64f * s),
                style = Stroke(width = 6.5f * s, cap = StrokeCap.Round)
            )
        }

        // Left Ear
        val leftEar = Path().apply {
            moveTo(22f * s, 44f * s + dy)
            lineTo(25f * s, 18f * s + dy)
            lineTo(44f * s, 32f * s + dy)
            close()
        }
        drawPath(leftEar, color = furMain)
        val leftInner = Path().apply {
            moveTo(26f * s, 40f * s + dy)
            lineTo(28f * s, 25f * s + dy)
            lineTo(39f * s, 33f * s + dy)
            close()
        }
        drawPath(leftInner, color = earPink)

        // Right Ear (slightly tilted in ENCOURAGING mood)
        val tiltY = if (mood == CatMood.ENCOURAGING) 4f * s else 0f
        val rightEar = Path().apply {
            moveTo(78f * s, 44f * s + dy)
            lineTo(75f * s, 18f * s + dy + tiltY)
            lineTo(56f * s, 32f * s + dy)
            close()
        }
        drawPath(rightEar, color = furMain)
        val rightInner = Path().apply {
            moveTo(74f * s, 40f * s + dy)
            lineTo(72f * s, 25f * s + dy + tiltY)
            lineTo(61f * s, 33f * s + dy)
            close()
        }
        drawPath(rightInner, color = earPink)

        // Head shape
        drawOval(
            color = furMain,
            topLeft = Offset(17f * s, 28f * s + dy),
            size = Size(66f * s, 56f * s)
        )
        // Cream muzzle area
        drawOval(
            color = furCream,
            topLeft = Offset(29f * s, 52f * s + dy),
            size = Size(42f * s, 28f * s)
        )

        // Tabby forehead stripes
        drawLine(
            color = furStripe,
            start = Offset(50f * s, 30f * s + dy),
            end = Offset(50f * s, 39f * s + dy),
            strokeWidth = 3.5f * s,
            cap = StrokeCap.Round
        )
        drawLine(
            color = furStripe,
            start = Offset(42f * s, 31f * s + dy),
            end = Offset(44f * s, 39f * s + dy),
            strokeWidth = 3f * s,
            cap = StrokeCap.Round
        )
        drawLine(
            color = furStripe,
            start = Offset(58f * s, 31f * s + dy),
            end = Offset(56f * s, 39f * s + dy),
            strokeWidth = 3f * s,
            cap = StrokeCap.Round
        )

        // Rosy cheeks
        drawOval(
            color = cheekPink.copy(alpha = 0.55f),
            topLeft = Offset(23f * s, 57f * s + dy),
            size = Size(11f * s, 7f * s)
        )
        drawOval(
            color = cheekPink.copy(alpha = 0.55f),
            topLeft = Offset(66f * s, 57f * s + dy),
            size = Size(11f * s, 7f * s)
        )

        // Eyes by mood
        when (mood) {
            CatMood.HAPPY, CatMood.CELEBRATING -> {
                val leftArc = Path().apply {
                    moveTo(31f * s, 53f * s + dy)
                    quadraticTo(37f * s, 45f * s + dy, 43f * s, 53f * s + dy)
                }
                val rightArc = Path().apply {
                    moveTo(57f * s, 53f * s + dy)
                    quadraticTo(63f * s, 45f * s + dy, 69f * s, 53f * s + dy)
                }
                drawPath(leftArc, ink, style = Stroke(3.4f * s, cap = StrokeCap.Round))
                drawPath(rightArc, ink, style = Stroke(3.4f * s, cap = StrokeCap.Round))
            }
            CatMood.EXCITED -> {
                // Big sparkling eyes
                drawCircle(ink, 5.5f * s, Offset(37f * s, 51f * s + dy))
                drawCircle(ink, 5.5f * s, Offset(63f * s, 51f * s + dy))
                drawCircle(DoReMiaoColors.GoldStar, 2.4f * s, Offset(38.8f * s, 49.2f * s + dy))
                drawCircle(DoReMiaoColors.GoldStar, 2.4f * s, Offset(64.8f * s, 49.2f * s + dy))
                drawCircle(Color.White, 1.3f * s, Offset(35f * s, 53f * s + dy))
                drawCircle(Color.White, 1.3f * s, Offset(61f * s, 53f * s + dy))
            }
            CatMood.ENCOURAGING -> {
                drawCircle(ink, 4.5f * s, Offset(37f * s, 52f * s + dy))
                drawCircle(ink, 4.5f * s, Offset(63f * s, 52f * s + dy))
                drawCircle(Color.White, 1.7f * s, Offset(38.5f * s, 50.5f * s + dy))
                drawCircle(Color.White, 1.7f * s, Offset(64.5f * s, 50.5f * s + dy))
                // Soft sympathetic eyebrows
                drawLine(
                    color = furStripe,
                    start = Offset(31f * s, 44f * s + dy),
                    end = Offset(40f * s, 42f * s + dy),
                    strokeWidth = 2.4f * s,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = furStripe,
                    start = Offset(69f * s, 44f * s + dy),
                    end = Offset(60f * s, 42f * s + dy),
                    strokeWidth = 2.4f * s,
                    cap = StrokeCap.Round
                )
            }
            else -> {
                drawCircle(ink, 4.8f * s, Offset(37f * s, 51f * s + dy))
                drawCircle(ink, 4.8f * s, Offset(63f * s, 51f * s + dy))
                drawCircle(Color.White, 1.8f * s, Offset(38.8f * s, 49.2f * s + dy))
                drawCircle(Color.White, 1.8f * s, Offset(64.8f * s, 49.2f * s + dy))
            }
        }

        // Cute pink nose
        val nose = Path().apply {
            moveTo(46.5f * s, 58f * s + dy)
            lineTo(53.5f * s, 58f * s + dy)
            lineTo(50f * s, 62.5f * s + dy)
            close()
        }
        drawPath(nose, color = Color(0xFFFF7597))

        // Mouth
        if (mood == CatMood.EXCITED || mood == CatMood.CELEBRATING) {
            drawArc(
                color = Color(0xFFE85D75),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(43f * s, 61f * s + dy),
                size = Size(14f * s, 11f * s)
            )
        }
        val mouth = Path().apply {
            moveTo(42f * s, 65f * s + dy)
            quadraticTo(46f * s, 70f * s + dy, 50f * s, 64.5f * s + dy)
            quadraticTo(54f * s, 70f * s + dy, 58f * s, 65f * s + dy)
        }
        drawPath(
            mouth,
            color = ink,
            style = Stroke(width = 2.4f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Whiskers
        val whiskerStroke = 2f * s
        drawLine(ink.copy(alpha = 0.65f), Offset(13f * s, 56f * s + dy), Offset(26f * s, 58f * s + dy), whiskerStroke, StrokeCap.Round)
        drawLine(ink.copy(alpha = 0.65f), Offset(12f * s, 63f * s + dy), Offset(26f * s, 63f * s + dy), whiskerStroke, StrokeCap.Round)
        drawLine(ink.copy(alpha = 0.65f), Offset(87f * s, 56f * s + dy), Offset(74f * s, 58f * s + dy), whiskerStroke, StrokeCap.Round)
        drawLine(ink.copy(alpha = 0.65f), Offset(88f * s, 63f * s + dy), Offset(74f * s, 63f * s + dy), whiskerStroke, StrokeCap.Round)

        // Ear cups for LISTENING headphones
        if (mood == CatMood.LISTENING) {
            drawRoundRect(
                color = DoReMiaoColors.TealSecondary,
                topLeft = Offset(10f * s, 44f * s + dy),
                size = Size(11f * s, 21f * s),
                cornerRadius = CornerRadius(6f * s, 6f * s)
            )
            drawRoundRect(
                color = DoReMiaoColors.TealSecondary,
                topLeft = Offset(79f * s, 44f * s + dy),
                size = Size(11f * s, 21f * s),
                cornerRadius = CornerRadius(6f * s, 6f * s)
            )
        }

        // Golden crown in CELEBRATING mood
        if (mood == CatMood.CELEBRATING) {
            val crown = Path().apply {
                moveTo(39f * s, 28f * s + dy)
                lineTo(41f * s, 15f * s + dy)
                lineTo(46f * s, 22f * s + dy)
                lineTo(50f * s, 13f * s + dy)
                lineTo(54f * s, 22f * s + dy)
                lineTo(59f * s, 15f * s + dy)
                lineTo(61f * s, 28f * s + dy)
                close()
            }
            drawPath(crown, color = DoReMiaoColors.GoldStar)
        }

        // Floating music note badge in READING / HAPPY / LISTENING
        if (mood == CatMood.READING || mood == CatMood.LISTENING || mood == CatMood.HAPPY) {
            val noteColor = if (mood == CatMood.LISTENING) DoReMiaoColors.TealSecondary else DoReMiaoColors.BerryPurple
            val nx = 82f * s
            val ny = 24f * s - dy * 0.8f
            drawCircle(noteColor, 3.8f * s, Offset(nx, ny + 7f * s))
            drawLine(noteColor, Offset(nx + 3f * s, ny + 7f * s), Offset(nx + 3f * s, ny - 6f * s), 2.5f * s, StrokeCap.Round)
            drawLine(noteColor, Offset(nx + 3f * s, ny - 6f * s), Offset(nx + 9f * s, ny - 3f * s), 2.5f * s, StrokeCap.Round)
        }
    }
}

@Composable
fun CatSpeechRow(
    mood: CatMood,
    message: String,
    modifier: Modifier = Modifier,
    mascotSize: Dp = 64.dp
) {
    val extra = LocalDoReMiaoColors.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        MiaoMascot(mood = mood, size = mascotSize)
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(BorderStroke(1.5.dp, extra.cardBorder), RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
