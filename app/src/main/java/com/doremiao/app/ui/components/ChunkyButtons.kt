package com.doremiao.app.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.doremiao.app.domain.engine.AnswerFeedback
import com.doremiao.app.domain.model.NotationSystem
import com.doremiao.app.domain.model.NoteName
import com.doremiao.app.ui.theme.DoReMiaoColors
import com.doremiao.app.ui.theme.LocalDoReMiaoColors

@Composable
fun ChunkyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = DoReMiaoColors.GingerPrimary,
    shadowColor: Color = DoReMiaoColors.GingerDark,
    contentColor: Color = Color.White,
    borderColor: Color? = null,
    enabled: Boolean = true,
    cornerRadius: Dp = 18.dp,
    depth: Dp = 5.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled) depth else 0.dp,
        animationSpec = tween(durationMillis = 70),
        label = "chunkyPress"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.55f)
            .padding(bottom = depth)
    ) {
        // Bottom 3D lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = depth)
                .clip(shape)
                .background(shadowColor)
        )
        // Top pressable face
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = pressOffset)
                .clip(shape)
                .background(containerColor)
                .then(
                    if (borderColor != null) Modifier.border(BorderStroke(2.dp, borderColor), shape)
                    else Modifier
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun NotePickerGrid(
    notationSystem: NotationSystem,
    feedback: AnswerFeedback?,
    enabled: Boolean,
    onNoteSelected: (NoteName) -> Unit,
    modifier: Modifier = Modifier
) {
    val row1 = listOf(NoteName.DO, NoteName.RE, NoteName.MI, NoteName.FA)
    val row2 = listOf(NoteName.SOL, NoteName.LA, NoteName.SI)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            row1.forEach { note ->
                NoteChoiceButton(
                    note = note,
                    notationSystem = notationSystem,
                    feedback = feedback,
                    enabled = enabled,
                    onClick = { onNoteSelected(note) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(0.78f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            row2.forEach { note ->
                NoteChoiceButton(
                    note = note,
                    notationSystem = notationSystem,
                    feedback = feedback,
                    enabled = enabled,
                    onClick = { onNoteSelected(note) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun NoteChoiceButton(
    note: NoteName,
    notationSystem: NotationSystem,
    feedback: AnswerFeedback?,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalDoReMiaoColors.current
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val noteAccent = Color(note.colorHex)

    val (bg, shadow, fg, border, alphaVal) = when {
        feedback == null -> Quintuple(
            surfaceColor,
            extra.cardBorder,
            onSurfaceColor,
            extra.cardBorder,
            1f
        )
        note == feedback.correctNote -> Quintuple(
            DoReMiaoColors.SuccessGreen,
            DoReMiaoColors.SuccessDark,
            Color.White,
            DoReMiaoColors.SuccessDark,
            1f
        )
        note == feedback.selectedNote && !feedback.isCorrect -> Quintuple(
            DoReMiaoColors.ErrorCoral,
            DoReMiaoColors.ErrorDark,
            Color.White,
            DoReMiaoColors.ErrorDark,
            1f
        )
        else -> Quintuple(
            surfaceColor,
            extra.cardBorder,
            onSurfaceColor,
            extra.cardBorder,
            0.42f
        )
    }

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val depth = 4.dp
    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled && feedback == null) depth else 0.dp,
        animationSpec = tween(65),
        label = "notePress"
    )
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .alpha(alphaVal)
            .padding(bottom = depth)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = depth)
                .clip(shape)
                .background(shadow)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = pressOffset)
                .clip(shape)
                .background(bg)
                .border(BorderStroke(2.dp, border), shape)
                .clickable(
                    enabled = enabled && feedback == null,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Small color dot showing note family when unanswered
            if (feedback == null) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(noteAccent)
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            Text(
                text = note.label(notationSystem),
                color = fg,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)
