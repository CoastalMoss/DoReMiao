package com.doremiao.app.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.doremiao.app.data.preferences.UserSettings
import com.doremiao.app.data.repository.UserProgressOverview
import com.doremiao.app.domain.model.Instrument
import com.doremiao.app.domain.model.NotationSystem
import com.doremiao.app.domain.model.NoteName
import com.doremiao.app.domain.model.PracticeMode
import com.doremiao.app.domain.model.ThemePreference
import com.doremiao.app.ui.components.CatMood
import com.doremiao.app.ui.components.MiaoMascot
import com.doremiao.app.ui.theme.DoReMiaoColors
import com.doremiao.app.ui.theme.LocalDoReMiaoColors
import java.time.DayOfWeek
import java.time.LocalDate

@Composable
fun ProfiloScreen(
    overview: UserProgressOverview,
    settings: UserSettings,
    onSetNotation: (NotationSystem) -> Unit,
    onSetDefaultInstrument: (Instrument) -> Unit,
    onPreviewInstrument: (Instrument) -> Unit,
    onSetPlayAudioInSightReading: (Boolean) -> Unit,
    onSetSoundEffects: (Boolean) -> Unit,
    onSetTheme: (ThemePreference) -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalDoReMiaoColors.current
    var statsTab by remember { mutableStateOf(PracticeMode.SIGHT_READING) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Profilo e Impostazioni",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Cat Rank Header Card
            item {
                val rank = overview.catRank
                val nextXp = rank.nextLevelXp
                val rankProgress = if (nextXp == null) 1f else {
                    val span = (nextXp - rank.minXp).coerceAtLeast(1)
                    ((overview.totalXp - rank.minXp).toFloat() / span).coerceIn(0f, 1f)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(BorderStroke(2.dp, extra.cardBorder), RoundedCornerShape(22.dp))
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MiaoMascot(
                            mood = if (overview.currentStreakDays >= 3) CatMood.CELEBRATING else CatMood.HAPPY,
                            size = 76.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "LIVELLO ${rank.level}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DoReMiaoColors.GingerPrimary
                            )
                            Text(
                                text = rank.title,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(extra.subtleSurface)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(rankProgress.coerceAtLeast(0.06f))
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(DoReMiaoColors.GingerPrimary)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (nextXp != null) "${overview.totalXp} / $nextXp XP al prossimo grado"
                                else "${overview.totalXp} XP · Grado massimo raggiunto!",
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.mutedText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    SevenDayStreakStrip(activeDays = overview.activeEpochDays)
                }
            }

            // 2. Stats Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ProfileStatTile(
                            icon = Icons.Rounded.LocalFireDepartment,
                            tint = DoReMiaoColors.GingerPrimary,
                            value = "${overview.currentStreakDays} gg",
                            label = "Serie attuale",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatTile(
                            icon = Icons.Rounded.EmojiEvents,
                            tint = DoReMiaoColors.GoldDark,
                            value = "${overview.longestStreakDays} gg",
                            label = "Record serie",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ProfileStatTile(
                            icon = Icons.Rounded.Bolt,
                            tint = DoReMiaoColors.TealSecondary,
                            value = "${overview.totalXp}",
                            label = "XP totali",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatTile(
                            icon = Icons.Rounded.School,
                            tint = DoReMiaoColors.BerryPurple,
                            value = "${overview.totalLessonsCompleted}",
                            label = "Sessioni completate",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Per-note accuracy breakdown
            item {
                val modeStats = overview.statsForMode(statsTab).associateBy { it.noteName }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(BorderStroke(2.dp, extra.cardBorder), RoundedCornerShape(22.dp))
                        .padding(18.dp)
                ) {
                    Text(
                        text = "Precisione per nota",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PracticeMode.entries.forEach { m ->
                            val selected = m == statsTab
                            val shape = RoundedCornerShape(12.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(shape)
                                    .background(
                                        if (selected) DoReMiaoColors.GingerPrimary.copy(alpha = 0.16f)
                                        else extra.subtleSurface
                                    )
                                    .border(
                                        BorderStroke(1.5.dp, if (selected) DoReMiaoColors.GingerPrimary else extra.cardBorder),
                                        shape
                                    )
                                    .clickable { statsTab = m }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = m.displayName,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) DoReMiaoColors.GingerPrimary else extra.mutedText
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NoteName.ordered.forEach { note ->
                            val stat = modeStats[note]
                            val pct = stat?.accuracyPercent ?: 0
                            val hasData = (stat?.attempts ?: 0) > 0
                            val barColor = when {
                                !hasData -> extra.cardBorder
                                pct >= 85 -> DoReMiaoColors.SuccessGreen
                                pct >= 60 -> DoReMiaoColors.GoldStar
                                else -> DoReMiaoColors.ErrorCoral
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = note.label(settings.notationSystem),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = Color(note.colorHex),
                                    modifier = Modifier.width(40.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(extra.subtleSurface)
                                ) {
                                    if (hasData) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth((pct / 100f).coerceAtLeast(0.06f))
                                                .height(12.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(barColor)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (hasData) "$pct%" else "—",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (hasData) MaterialTheme.colorScheme.onSurface else extra.mutedText,
                                    modifier = Modifier.width(42.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Settings Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(BorderStroke(2.dp, extra.cardBorder), RoundedCornerShape(22.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Impostazioni",
                        style = MaterialTheme.typography.titleLarge
                    )

                    // Notation system
                    SettingOptionGroup(
                        title = "Nomi delle note",
                        options = NotationSystem.entries.map { it to it.example },
                        selected = settings.notationSystem,
                        onSelect = onSetNotation
                    )

                    // Default instrument (plays preview C4 on tap!)
                    SettingOptionGroup(
                        title = "Strumento predefinito",
                        options = Instrument.entries.map {
                            it to (if (it == Instrument.PIANO) "🎹 Pianoforte" else "🎸 Chitarra")
                        },
                        selected = settings.defaultInstrument,
                        onSelect = {
                            onSetDefaultInstrument(it)
                            onPreviewInstrument(it)
                        }
                    )

                    // Audio in Sight-Reading toggle
                    SettingSwitchRow(
                        title = "Suona la nota in Lettura",
                        subtitle = "Riproduce il suono quando rispondi sul pentagramma",
                        checked = settings.playAudioInSightReading,
                        onCheckedChange = onSetPlayAudioInSightReading
                    )

                    // UI SFX toggle
                    SettingSwitchRow(
                        title = "Effetti sonori",
                        subtitle = "Suoni di risposta corretta, errore e vittoria",
                        checked = settings.soundEffectsEnabled,
                        onCheckedChange = onSetSoundEffects
                    )

                    // Theme selector
                    SettingOptionGroup(
                        title = "Tema grafico",
                        options = ThemePreference.entries.map { it to it.displayName },
                        selected = settings.themePreference,
                        onSelect = onSetTheme
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SevenDayStreakStrip(activeDays: Set<Long>) {
    val extra = LocalDoReMiaoColors.current
    val today = LocalDate.now()
    val days = (6 downTo 0).map { today.minusDays(it.toLong()) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        days.forEach { date ->
            val active = date.toEpochDay() in activeDays
            val isToday = date == today
            val letter = when (date.dayOfWeek) {
                DayOfWeek.MONDAY -> "L"
                DayOfWeek.TUESDAY -> "M"
                DayOfWeek.WEDNESDAY -> "M"
                DayOfWeek.THURSDAY -> "G"
                DayOfWeek.FRIDAY -> "V"
                DayOfWeek.SATURDAY -> "S"
                DayOfWeek.SUNDAY -> "D"
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isToday) DoReMiaoColors.GingerPrimary else extra.mutedText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) DoReMiaoColors.GingerPrimary
                            else extra.subtleSurface
                        )
                        .then(
                            if (isToday && !active) Modifier.border(
                                BorderStroke(2.dp, DoReMiaoColors.GingerPrimary),
                                CircleShape
                            ) else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (active) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatTile(
    icon: ImageVector,
    tint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val extra = LocalDoReMiaoColors.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(BorderStroke(2.dp, extra.cardBorder), RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = extra.mutedText
            )
        }
    }
}

@Composable
private fun <T> SettingOptionGroup(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    val extra = LocalDoReMiaoColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = extra.mutedText
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (value, label) ->
                val isSelected = value == selected
                val shape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(shape)
                        .background(
                            if (isSelected) DoReMiaoColors.GingerPrimary.copy(alpha = 0.16f)
                            else extra.subtleSurface
                        )
                        .border(
                            BorderStroke(1.5.dp, if (isSelected) DoReMiaoColors.GingerPrimary else extra.cardBorder),
                            shape
                        )
                        .clickable { onSelect(value) }
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) DoReMiaoColors.GingerPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val extra = LocalDoReMiaoColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = extra.mutedText)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = DoReMiaoColors.GingerPrimary
            )
        )
    }
}
