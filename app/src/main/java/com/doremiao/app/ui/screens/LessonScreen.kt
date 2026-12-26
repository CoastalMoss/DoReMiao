package com.doremiao.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.doremiao.app.data.preferences.UserSettings
import com.doremiao.app.domain.engine.LessonState
import com.doremiao.app.domain.engine.LessonSummary
import com.doremiao.app.domain.model.Instrument
import com.doremiao.app.domain.model.NoteName
import com.doremiao.app.domain.model.Pitch
import com.doremiao.app.domain.model.PracticeMode
import com.doremiao.app.domain.model.ReferenceToneMode
import com.doremiao.app.ui.components.CatMood
import com.doremiao.app.ui.components.CatSpeechRow
import com.doremiao.app.ui.components.ChunkyButton
import com.doremiao.app.ui.components.ConfettiOverlay
import com.doremiao.app.ui.components.MiaoMascot
import com.doremiao.app.ui.components.NotePickerGrid
import com.doremiao.app.ui.components.TreblePentagramCard
import com.doremiao.app.ui.theme.DoReMiaoColors
import com.doremiao.app.ui.theme.LocalDoReMiaoColors

@Composable
fun LessonScreen(
    state: LessonState,
    settings: UserSettings,
    activeInstrument: Instrument,
    isPlayingAudio: Boolean,
    onSelectNote: (NoteName) -> Unit,
    onAdvance: () -> Unit,
    onReplayTarget: () -> Unit,
    onPlayReferenceDo: () -> Unit,
    onSwitchInstrument: (Instrument) -> Unit,
    onClose: () -> Unit
) {
    if (state.isFinished && state.summary != null) {
        LessonSummaryScreen(
            summary = state.summary,
            onDone = onClose
        )
        return
    }

    val extra = LocalDoReMiaoColors.current
    val question = state.currentQuestion ?: return
    val feedback = state.feedback
    val animatedProgress by animateFloatAsState(
        targetValue = state.progressFraction,
        animationSpec = tween(320),
        label = "lessonProgress"
    )

    val isEarMode = state.config.mode == PracticeMode.EAR_TRAINING
    val noteTint: Color? = when {
        feedback == null -> null
        feedback.isCorrect -> DoReMiaoColors.SuccessGreen
        else -> DoReMiaoColors.ErrorCoral
    }

    val catMood = when {
        feedback != null && feedback.isCorrect && feedback.comboAfter >= 3 -> CatMood.EXCITED
        feedback != null && feedback.isCorrect -> CatMood.HAPPY
        feedback != null && !feedback.isCorrect -> CatMood.ENCOURAGING
        isEarMode -> CatMood.LISTENING
        else -> CatMood.READING
    }

    val catMessage = when {
        feedback != null && feedback.isCorrect && feedback.comboAfter >= 5 ->
            "Fusa leggendarie! Combo x${feedback.comboAfter}!"
        feedback != null && feedback.isCorrect && feedback.comboAfter >= 3 ->
            "Miao che ritmo! Combo x${feedback.comboAfter}!"
        feedback != null && feedback.isCorrect ->
            "Bravissimo! È proprio ${question.pitch.noteName.label(settings.notationSystem)}!"
        feedback != null && !feedback.isCorrect ->
            "Quasi! Era ${question.pitch.noteName.label(settings.notationSystem)}. La riproveremo tra poco!"
        state.inReviewMistakesPhase ->
            "Ripassiamo gli errori insieme: stavolta la prendi al volo!"
        isEarMode -> when (state.config.referenceToneMode) {
            ReferenceToneMode.AUTO -> "Ascolta prima il Do, poi indovina la nota misteriosa!"
            ReferenceToneMode.ON_DEMAND -> "Che nota hai sentito? Usa «Ascolta Do» se vuoi un aiuto!"
            ReferenceToneMode.NONE -> "Orecchie dritte! Riconosci la nota senza riferimento!"
        }
        else -> "Che nota vedi sul pentagramma?"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Top bar: Close + Progress bar + Combo badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Chiudi lezione",
                    tint = extra.mutedText
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(extra.subtleSurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceAtLeast(0.05f))
                        .height(14.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (state.inReviewMistakesPhase) DoReMiaoColors.GoldStar
                            else DoReMiaoColors.SuccessGreen
                        )
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            if (state.currentCombo >= 2) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(DoReMiaoColors.GingerPrimary.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = DoReMiaoColors.GingerPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "x${state.currentCombo}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = DoReMiaoColors.GingerPrimary
                    )
                }
            } else {
                Text(
                    text = "${state.answeredOriginalCount}/${state.totalOriginalCount}",
                    style = MaterialTheme.typography.labelLarge,
                    color = extra.mutedText
                )
            }
        }

        // Mistake review banner
        AnimatedVisibility(visible = state.inReviewMistakesPhase) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DoReMiaoColors.GoldStar.copy(alpha = 0.18f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Replay,
                    contentDescription = null,
                    tint = DoReMiaoColors.GoldDark,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Ripassiamo gli errori! (${state.remainingReviewCount} rimast${if (state.remainingReviewCount == 1) "a" else "e"})",
                    style = MaterialTheme.typography.labelLarge,
                    color = DoReMiaoColors.GoldDark
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Cat mascot prompt/reaction
        CatSpeechRow(
            mood = catMood,
            message = catMessage,
            mascotSize = 62.dp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Mode 2 instrument switcher row
        if (isEarMode) {
            EarInstrumentBar(
                mixInstruments = state.config.mixInstruments,
                activeInstrument = if (state.config.mixInstruments) question.instrument else activeInstrument,
                canSwitch = !state.config.mixInstruments && feedback == null,
                onSwitch = onSwitchInstrument
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Pentagram Card (always visible in Mode 1; shows "?" until answered in Mode 2, then reveals!)
        val canRenderOnTrebleStaff = question.pitch >= Pitch.C4 && question.pitch <= Pitch.A5
        val showMystery = isEarMode && feedback == null

        if (isEarMode && feedback != null && !canRenderOnTrebleStaff) {
            // Pitch in octave 3 (C3..B3): show clean bass-register reveal card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(extra.staffPaper)
                    .border(BorderStroke(2.dp, noteTint ?: extra.cardBorder), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = question.pitch.labelWithOctave(settings.notationSystem),
                        fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = noteTint ?: MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Registro grave (ottava 3) · ${question.instrument.displayName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.mutedText
                    )
                }
            }
        } else {
            TreblePentagramCard(
                pitch = if (showMystery) null else question.pitch,
                height = if (isEarMode) 172.dp else 212.dp,
                noteColor = noteTint,
                revealLabel = if (feedback != null) {
                    question.pitch.labelWithOctave(settings.notationSystem)
                } else null,
                showMysteryPlaceholder = showMystery
            )
        }

        // Ear-training audio controls
        if (isEarMode) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChunkyButton(
                    onClick = onReplayTarget,
                    containerColor = DoReMiaoColors.TealSecondary,
                    shadowColor = DoReMiaoColors.TealDark,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier.weight(1.3f)
                ) {
                    Icon(
                        imageVector = if (isPlayingAudio) Icons.Rounded.GraphicEq else Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Riascolta nota",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }

                val refLabel = when (state.config.referenceToneMode) {
                    ReferenceToneMode.NONE -> "Aiuto: ${NoteName.DO.label(settings.notationSystem)}"
                    else -> "Ascolta ${NoteName.DO.label(settings.notationSystem)}"
                }
                ChunkyButton(
                    onClick = onPlayReferenceDo,
                    containerColor = MaterialTheme.colorScheme.surface,
                    shadowColor = extra.cardBorder,
                    borderColor = extra.cardBorder,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = DoReMiaoColors.GingerPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = refLabel,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // 7-Note Multiple Choice Picker
        NotePickerGrid(
            notationSystem = settings.notationSystem,
            feedback = feedback,
            enabled = feedback == null,
            onNoteSelected = onSelectNote
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Animated feedback banner + Continue button
        AnimatedVisibility(
            visible = feedback != null,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn()
        ) {
            if (feedback != null) {
                val bg = if (feedback.isCorrect) DoReMiaoColors.SuccessSoft else DoReMiaoColors.ErrorSoft
                val accent = if (feedback.isCorrect) DoReMiaoColors.SuccessGreen else DoReMiaoColors.ErrorCoral
                val dark = if (feedback.isCorrect) DoReMiaoColors.SuccessDark else DoReMiaoColors.ErrorDark
                val titleText = if (feedback.isCorrect) {
                    "Corretto! +${feedback.xpGained} XP"
                } else {
                    "Nota corretta: ${feedback.correctNote.label(settings.notationSystem)}"
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (extra.isDark) accent.copy(alpha = 0.2f) else bg)
                        .border(BorderStroke(1.5.dp, accent.copy(alpha = 0.45f)), RoundedCornerShape(20.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (extra.isDark) Color.White else dark
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ChunkyButton(
                        onClick = onAdvance,
                        containerColor = accent,
                        shadowColor = dark,
                        contentPadding = PaddingValues(vertical = 13.dp)
                    ) {
                        Text(
                            text = "CONTINUA",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }

        if (feedback == null) {
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun EarInstrumentBar(
    mixInstruments: Boolean,
    activeInstrument: Instrument,
    canSwitch: Boolean,
    onSwitch: (Instrument) -> Unit
) {
    val extra = LocalDoReMiaoColors.current
    if (mixInstruments) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(extra.subtleSurface)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val emoji = if (activeInstrument == Instrument.PIANO) "🎹" else "🎸"
            Text(
                text = "Strumento misto · Ora suona: $emoji ${activeInstrument.displayName}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Instrument.entries.forEach { inst ->
                val selected = inst == activeInstrument
                val shape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(shape)
                        .background(
                            if (selected) DoReMiaoColors.TealSecondary.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surface
                        )
                        .border(
                            BorderStroke(
                                1.5.dp,
                                if (selected) DoReMiaoColors.TealSecondary else extra.cardBorder
                            ),
                            shape
                        )
                        .clickable(enabled = canSwitch) { onSwitch(inst) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (inst == Instrument.PIANO) "🎹 Pianoforte" else "🎸 Chitarra",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) DoReMiaoColors.TealDark else extra.mutedText
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonSummaryScreen(
    summary: LessonSummary,
    onDone: () -> Unit
) {
    val extra = LocalDoReMiaoColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ConfettiOverlay()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            MiaoMascot(mood = CatMood.CELEBRATING, size = 132.dp)

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = when (summary.stars) {
                    3 -> "Miao-gnifico!!"
                    2 -> "Ottimo lavoro!"
                    else -> "Lezione completata!"
                },
                style = MaterialTheme.typography.displaySmall,
                color = DoReMiaoColors.GingerPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = summary.title,
                style = MaterialTheme.typography.titleMedium,
                color = extra.mutedText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 3 Stars Display
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(3) { i ->
                    val earned = i < summary.stars
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (earned) DoReMiaoColors.GoldStar else extra.cardBorder,
                        modifier = Modifier.size(50.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Stat Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryStatCard(
                    title = "XP GUADAGNATI",
                    value = "+${summary.xpEarned}",
                    accent = DoReMiaoColors.GoldDark,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    title = "PRECISIONE",
                    value = "${summary.accuracyPercent}%",
                    accent = DoReMiaoColors.SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    title = "COMBO MAX",
                    value = "x${summary.maxCombo}",
                    accent = DoReMiaoColors.GingerPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            if (summary.accuracyPercent == 100) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(DoReMiaoColors.GoldStar.copy(alpha = 0.2f))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = DoReMiaoColors.GoldDark, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Bonus perfezione: +25 XP inclusi!",
                        style = MaterialTheme.typography.labelLarge,
                        color = DoReMiaoColors.GoldDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            ChunkyButton(
                onClick = onDone,
                containerColor = DoReMiaoColors.GingerPrimary,
                shadowColor = DoReMiaoColors.GingerDark
            ) {
                Text(
                    text = "CONTINUA",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                )
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val extra = LocalDoReMiaoColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(BorderStroke(2.dp, extra.cardBorder), RoundedCornerShape(18.dp))
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = extra.mutedText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent
        )
    }
}
