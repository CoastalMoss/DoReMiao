package com.doremiao.app.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Piano
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.doremiao.app.data.preferences.UserSettings
import com.doremiao.app.data.repository.LessonProgress
import com.doremiao.app.data.repository.UserProgressOverview
import com.doremiao.app.domain.model.Curriculum
import com.doremiao.app.domain.model.Instrument
import com.doremiao.app.domain.model.LessonDefinition
import com.doremiao.app.domain.model.PracticeMode
import com.doremiao.app.domain.model.SkillUnit
import com.doremiao.app.ui.components.CatMood
import com.doremiao.app.ui.components.ChunkyButton
import com.doremiao.app.ui.components.MiaoMascot
import com.doremiao.app.ui.theme.DoReMiaoColors
import com.doremiao.app.ui.theme.LocalDoReMiaoColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillPathScreen(
    mode: PracticeMode,
    overview: UserProgressOverview,
    settings: UserSettings,
    onStartLesson: (LessonDefinition, Instrument?) -> Unit,
    onDefaultInstrumentChange: (Instrument) -> Unit,
    modifier: Modifier = Modifier
) {
    val units = remember(mode) { Curriculum.unitsFor(mode) }
    val completedIds = overview.completedLessonIds
    val nextActiveLessonId = remember(units, completedIds) {
        units.flatMap { it.lessons }.firstOrNull { it.id !in completedIds }?.id
    }

    var previewLesson by remember { mutableStateOf<LessonDefinition?>(null) }
    var lockedNotice by remember { mutableStateOf<String?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        TopStatsHeader(
            mode = mode,
            overview = overview,
            settings = settings,
            onToggleInstrument = {
                val next = if (settings.defaultInstrument == Instrument.PIANO) {
                    Instrument.GUITAR
                } else {
                    Instrument.PIANO
                }
                onDefaultInstrumentChange(next)
            }
        )

        if (lockedNotice != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DoReMiaoColors.GingerPrimary.copy(alpha = 0.14f))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = lockedNotice!!,
                    style = MaterialTheme.typography.labelMedium,
                    color = DoReMiaoColors.GingerDark,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            units.forEach { unit ->
                item(key = unit.id) {
                    SkillUnitSection(
                        unit = unit,
                        overview = overview,
                        nextActiveLessonId = nextActiveLessonId,
                        onLessonClick = { lesson, unlocked ->
                            if (unlocked) {
                                lockedNotice = null
                                previewLesson = lesson
                            } else {
                                lockedNotice = "Completa prima la lezione precedente per sbloccare «${lesson.title}»!"
                            }
                        }
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    val selected = previewLesson
    if (selected != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var chosenInstrument by remember(selected.id) { mutableStateOf(settings.defaultInstrument) }
        val progress = overview.lessonProgressById[selected.id]

        ModalBottomSheet(
            onDismissRequest = { previewLesson = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            LessonPreviewSheet(
                lesson = selected,
                progress = progress,
                settings = settings,
                chosenInstrument = chosenInstrument,
                onChooseInstrument = { chosenInstrument = it },
                onStart = {
                    previewLesson = null
                    onStartLesson(selected, if (selected.mode == PracticeMode.EAR_TRAINING) chosenInstrument else null)
                }
            )
        }
    }
}

@Composable
private fun TopStatsHeader(
    mode: PracticeMode,
    overview: UserProgressOverview,
    settings: UserSettings,
    onToggleInstrument: () -> Unit
) {
    val extra = LocalDoReMiaoColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (mode == PracticeMode.SIGHT_READING) "Lettura" else "Orecchio",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (mode == PracticeMode.EAR_TRAINING) {
                Spacer(modifier = Modifier.width(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(DoReMiaoColors.TealSecondary.copy(alpha = 0.16f))
                        .border(BorderStroke(1.dp, DoReMiaoColors.TealSecondary.copy(alpha = 0.45f)), RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleInstrument)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (settings.defaultInstrument == Instrument.PIANO) Icons.Rounded.Piano else Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = DoReMiaoColors.TealDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = settings.defaultInstrument.shortName,
                        style = MaterialTheme.typography.labelMedium,
                        color = DoReMiaoColors.TealDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            StatBadgePill(
                icon = Icons.Rounded.LocalFireDepartment,
                text = "${overview.currentStreakDays}",
                tint = if (overview.practicedToday) DoReMiaoColors.GingerPrimary else extra.mutedText,
                bg = if (overview.practicedToday) DoReMiaoColors.GingerPrimary.copy(alpha = 0.15f) else extra.subtleSurface
            )
            StatBadgePill(
                icon = Icons.Rounded.Bolt,
                text = "${overview.totalXp} XP",
                tint = DoReMiaoColors.GoldDark,
                bg = DoReMiaoColors.GoldStar.copy(alpha = 0.18f)
            )
        }
    }
}

@Composable
private fun StatBadgePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color,
    bg: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontSize = 13.sp,
            color = tint
        )
    }
}

@Composable
private fun SkillUnitSection(
    unit: SkillUnit,
    overview: UserProgressOverview,
    nextActiveLessonId: String?,
    onLessonClick: (LessonDefinition, Boolean) -> Unit
) {
    val accent = Color(unit.accentHex)
    val accentDark = Color(unit.accentDarkHex)
    val completedInUnit = unit.lessons.count { it.id in overview.completedLessonIds }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Unit Banner Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(accentDark)
                .padding(bottom = 5.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(accent)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "UNITÀ ${unit.unitNumber}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White.copy(alpha = 0.85f),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = unit.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = unit.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.22f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "$completedInUnit/${unit.lessons.size}",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Winding zigzag nodes with mascot peeking near the middle
        val horizontalOffsets = listOf(0.dp, (-52).dp, 48.dp, 0.dp)
        unit.lessons.forEachIndexed { index, lesson ->
            val unlocked = Curriculum.isLessonUnlocked(lesson, overview.completedLessonIds)
            val progress = overview.lessonProgressById[lesson.id]
            val isNextActive = lesson.id == nextActiveLessonId
            val xOffset = horizontalOffsets[index % horizontalOffsets.size]

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                // Place cute mascot opposite the 2nd node of each unit
                if (index == 1) {
                    val mascotMood = when {
                        completedInUnit == unit.lessons.size -> CatMood.CELEBRATING
                        unit.mode == PracticeMode.EAR_TRAINING -> CatMood.LISTENING
                        else -> CatMood.READING
                    }
                    MiaoMascot(
                        mood = mascotMood,
                        size = 76.dp,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 22.dp)
                    )
                }

                SkillPathNode(
                    lesson = lesson,
                    unlocked = unlocked,
                    progress = progress,
                    isNextActive = isNextActive,
                    accent = accent,
                    accentDark = accentDark,
                    onClick = { onLessonClick(lesson, unlocked) },
                    modifier = Modifier.offset(x = xOffset)
                )
            }
        }
    }
}

@Composable
private fun SkillPathNode(
    lesson: LessonDefinition,
    unlocked: Boolean,
    progress: LessonProgress?,
    isNextActive: Boolean,
    accent: Color,
    accentDark: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalDoReMiaoColors.current
    val pulseTransition = rememberInfiniteTransition(label = "nodePulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isNextActive) 1.07f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val completed = progress != null
    val faceColor = when {
        !unlocked -> extra.subtleSurface
        completed -> accent
        else -> accent
    }
    val lipColor = when {
        !unlocked -> extra.cardBorder
        else -> accentDark
    }
    val iconColor = when {
        !unlocked -> extra.mutedText
        else -> Color.White
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isNextActive) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(BorderStroke(2.dp, accent), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "INIZIA!",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.scale(pulseScale)
        ) {
            if (isNextActive) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .border(BorderStroke(4.dp, accent.copy(alpha = 0.32f)), CircleShape)
                )
            }

            // 3D circular button
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .padding(bottom = 5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(y = 5.dp)
                        .clip(CircleShape)
                        .background(lipColor)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(CircleShape)
                        .background(faceColor)
                        .clickable(onClick = onClick),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = when {
                        !unlocked -> Icons.Rounded.Lock
                        lesson.isBossChallenge -> Icons.Rounded.EmojiEvents
                        completed -> Icons.Rounded.Check
                        lesson.mode == PracticeMode.EAR_TRAINING -> Icons.Rounded.Headphones
                        else -> Icons.Rounded.MusicNote
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = lesson.title,
                        tint = iconColor,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Stars row if completed
        if (progress != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(3) { idx ->
                    val earned = idx < progress.bestStars
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (earned) DoReMiaoColors.GoldStar else extra.cardBorder,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
        }

        Text(
            text = lesson.title,
            style = MaterialTheme.typography.labelLarge,
            fontSize = 13.sp,
            color = if (unlocked) MaterialTheme.colorScheme.onBackground else extra.mutedText,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LessonPreviewSheet(
    lesson: LessonDefinition,
    progress: LessonProgress?,
    settings: UserSettings,
    chosenInstrument: Instrument,
    onChooseInstrument: (Instrument) -> Unit,
    onStart: () -> Unit
) {
    val extra = LocalDoReMiaoColors.current
    val noteLabels = lesson.pitches.map { it.noteName.label(settings.notationSystem) }.distinct().joinToString(" · ")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MiaoMascot(
            mood = if (lesson.mode == PracticeMode.EAR_TRAINING) CatMood.LISTENING else CatMood.READING,
            size = 78.dp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = lesson.title,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = lesson.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = extra.mutedText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Info chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(extra.subtleSurface)
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Note nella lezione",
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.mutedText
                )
                Text(
                    text = noteLabels,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Domande",
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.mutedText
                )
                Text(
                    text = "${lesson.questionCount}",
                    style = MaterialTheme.typography.titleMedium,
                    color = DoReMiaoColors.GingerPrimary
                )
            }
        }

        if (lesson.mode == PracticeMode.EAR_TRAINING && !lesson.mixInstruments) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Instrument.entries.forEach { inst ->
                    val selected = inst == chosenInstrument
                    val shape = RoundedCornerShape(14.dp)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(
                                if (selected) DoReMiaoColors.TealSecondary.copy(alpha = 0.16f)
                                else extra.subtleSurface
                            )
                            .border(
                                BorderStroke(
                                    2.dp,
                                    if (selected) DoReMiaoColors.TealSecondary else extra.cardBorder
                                ),
                                shape
                            )
                            .clickable { onChooseInstrument(inst) }
                            .padding(vertical = 10.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (inst == Instrument.PIANO) "🎹 Piano" else "🎸 Chitarra",
                            fontWeight = FontWeight.Bold,
                            color = if (selected) DoReMiaoColors.TealDark else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        } else if (lesson.mixInstruments) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "🎹 + 🎸 Questa lezione alterna Pianoforte e Chitarra!",
                style = MaterialTheme.typography.labelMedium,
                color = DoReMiaoColors.TealDark
            )
        }

        if (progress != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Miglior risultato: ${progress.bestAccuracy}% · ${progress.bestStars}/3 ★",
                style = MaterialTheme.typography.labelLarge,
                color = DoReMiaoColors.GoldDark
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        ChunkyButton(
            onClick = onStart,
            containerColor = DoReMiaoColors.GingerPrimary,
            shadowColor = DoReMiaoColors.GingerDark
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (progress != null) "RIPETI LEZIONE" else "INIZIA LEZIONE",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
        }
    }
}
