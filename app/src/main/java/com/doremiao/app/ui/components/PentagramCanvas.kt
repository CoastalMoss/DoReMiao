package com.doremiao.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.doremiao.app.domain.model.Pitch
import com.doremiao.app.ui.theme.DoReMiaoColors
import com.doremiao.app.ui.theme.LocalDoReMiaoColors

@Composable
fun TreblePentagramCard(
    pitch: Pitch?,
    modifier: Modifier = Modifier,
    height: Dp = 205.dp,
    noteColor: Color? = null,
    revealLabel: String? = null,
    showMysteryPlaceholder: Boolean = false
) {
    val extra = LocalDoReMiaoColors.current
    val ink = extra.staffInk
    val resolvedNoteColor = noteColor ?: ink

    val animatedStep by animateFloatAsState(
        targetValue = (pitch?.staffStepFromE4 ?: 4).toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "noteStepAnim"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(24.dp))
            .background(extra.staffPaper)
            .border(BorderStroke(2.dp, extra.cardBorder), RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            // 5 staff lines span 4 spaces. Leave generous top/bottom margin for A5/C4 ledger lines & clef.
            val space = (h / 9.2f).coerceIn(14f, 38f)
            val halfSpace = space / 2f
            val bottomLineY = h * 0.67f // Line 1 = E4 (step 0)
            val leftMargin = w * 0.06f
            val rightMargin = w * 0.94f

            // Draw 5 staff lines (steps 0, 2, 4, 6, 8)
            val lineStroke = (space * 0.095f).coerceIn(1.6f, 3.2f)
            for (lineIndex in 0..4) {
                val y = bottomLineY - lineIndex * space
                drawLine(
                    color = ink.copy(alpha = 0.78f),
                    start = Offset(leftMargin, y),
                    end = Offset(rightMargin, y),
                    strokeWidth = lineStroke,
                    cap = StrokeCap.Round
                )
            }

            // Draw barline caps at left and right ends
            drawLine(
                color = ink.copy(alpha = 0.75f),
                start = Offset(leftMargin, bottomLineY - 4f * space),
                end = Offset(leftMargin, bottomLineY),
                strokeWidth = lineStroke * 1.4f
            )
            drawLine(
                color = ink.copy(alpha = 0.75f),
                start = Offset(rightMargin, bottomLineY - 4f * space),
                end = Offset(rightMargin, bottomLineY),
                strokeWidth = lineStroke * 1.4f
            )

            // Draw Treble Clef (Chiave di violino) centered on G4 (Line 2 = bottomLineY - space)
            drawTrebleClef(
                centerX = leftMargin + space * 2.0f,
                gLineY = bottomLineY - space,
                space = space,
                color = ink
            )

            // Draw note if visible
            if (pitch != null && !showMysteryPlaceholder) {
                val noteX = w * 0.59f
                val noteY = bottomLineY - animatedStep * halfSpace

                // Draw ledger lines for the target pitch
                val ledgerHalfWidth = space * 1.15f
                for (ledgerStep in pitch.ledgerLineSteps) {
                    val ly = bottomLineY - ledgerStep * halfSpace
                    drawLine(
                        color = ink.copy(alpha = 0.85f),
                        start = Offset(noteX - ledgerHalfWidth, ly),
                        end = Offset(noteX + ledgerHalfWidth, ly),
                        strokeWidth = lineStroke * 1.15f,
                        cap = StrokeCap.Round
                    )
                }

                // Soft highlight halo behind note when tinted with feedback color
                if (noteColor != null && noteColor != ink) {
                    drawCircle(
                        color = noteColor.copy(alpha = 0.22f),
                        radius = space * 1.05f,
                        center = Offset(noteX, noteY)
                    )
                }

                // Draw quarter-note stem (up below B4, down on B4 and above)
                val noteRx = space * 0.66f
                val noteRy = space * 0.48f
                val stemLength = space * 3.15f
                val stemStroke = (space * 0.145f).coerceIn(2.4f, 4.8f)

                if (pitch.stemUp) {
                    val stemX = noteX + noteRx * 0.88f
                    drawLine(
                        color = resolvedNoteColor,
                        start = Offset(stemX, noteY - noteRy * 0.15f),
                        end = Offset(stemX, noteY - stemLength),
                        strokeWidth = stemStroke,
                        cap = StrokeCap.Round
                    )
                } else {
                    val stemX = noteX - noteRx * 0.88f
                    drawLine(
                        color = resolvedNoteColor,
                        start = Offset(stemX, noteY + noteRy * 0.15f),
                        end = Offset(stemX, noteY + stemLength),
                        strokeWidth = stemStroke,
                        cap = StrokeCap.Round
                    )
                }

                // Tilted filled oval notehead
                rotate(degrees = -18f, pivot = Offset(noteX, noteY)) {
                    drawOval(
                        color = resolvedNoteColor,
                        topLeft = Offset(noteX - noteRx, noteY - noteRy),
                        size = Size(noteRx * 2f, noteRy * 2f)
                    )
                }
            }
        }

        // Mystery badge overlay for Ear-Training before reveal
        if (showMysteryPlaceholder) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(start = 42.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(DoReMiaoColors.TealSecondary.copy(alpha = 0.16f))
                    .border(
                        BorderStroke(1.5.dp, DoReMiaoColors.TealSecondary.copy(alpha = 0.55f)),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "?",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DoReMiaoColors.TealSecondary
                )
            }
        }

        // Reveal label pill in top-right corner when feedback is shown
        if (revealLabel != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(12.dp))
                    .background((noteColor ?: DoReMiaoColors.GingerPrimary).copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = revealLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = noteColor ?: DoReMiaoColors.GingerPrimary
                )
            }
        }
    }
}

/**
 * Draws a balanced, stylized Treble Clef (Chiave di violino) anchored so its inner spiral
 * wraps directly around the G4 line (Line 2).
 */
private fun DrawScope.drawTrebleClef(
    centerX: Float,
    gLineY: Float,
    space: Float,
    color: Color
) {
    val s = space
    val strokeW = (s * 0.18f).coerceIn(2.6f, 6.2f)

    // Main graceful S-curve + top loop + spiral around G4 line
    val clefPath = Path().apply {
        // Start at the spiral center just below/right of G4
        moveTo(centerX + 0.08f * s, gLineY + 0.35f * s)
        // Inner spiral curling around G4
        cubicTo(
            centerX - 0.55f * s, gLineY + 0.25f * s,
            centerX - 0.52f * s, gLineY - 0.62f * s,
            centerX + 0.12f * s, gLineY - 0.58f * s
        )
        cubicTo(
            centerX + 0.85f * s, gLineY - 0.52f * s,
            centerX + 0.92f * s, gLineY + 0.82f * s,
            centerX - 0.05f * s, gLineY + 0.95f * s
        )
        // Outer belly curving left and sweeping upward through the staff
        cubicTo(
            centerX - 1.15f * s, gLineY + 1.05f * s,
            centerX - 1.25f * s, gLineY - 0.85f * s,
            centerX + 0.15f * s, gLineY - 2.15f * s
        )
        // Upper loop arching above the 5th line
        cubicTo(
            centerX + 0.82f * s, gLineY - 2.85f * s,
            centerX + 0.65f * s, gLineY - 4.35f * s,
            centerX + 0.05f * s, gLineY - 4.25f * s
        )
        // Descending central spine straight down through the staff
        cubicTo(
            centerX - 0.45f * s, gLineY - 4.15f * s,
            centerX - 0.30f * s, gLineY - 2.55f * s,
            centerX - 0.02f * s, gLineY - 0.80f * s
        )
        lineTo(centerX + 0.22f * s, gLineY + 1.80f * s)
        // Bottom tail hook below the 1st line
        cubicTo(
            centerX + 0.30f * s, gLineY + 2.48f * s,
            centerX - 0.45f * s, gLineY + 2.65f * s,
            centerX - 0.62f * s, gLineY + 2.12f * s
        )
    }

    drawPath(
        path = clefPath,
        color = color,
        style = Stroke(
            width = strokeW,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )

    // Small decorative dot at the bottom hook tip
    drawCircle(
        color = color,
        radius = strokeW * 0.85f,
        center = Offset(centerX - 0.58f * s, gLineY + 2.08f * s)
    )
}
