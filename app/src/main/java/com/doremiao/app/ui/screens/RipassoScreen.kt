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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.doremiao.app.data.preferences.UserSettings
import com.doremiao.app.data.repository.UserProgressOverview
import com.doremiao.app.domain.engine.SmartReviewGenerator
import com.doremiao.app.domain.model.Instrument
import com.doremiao.app.domain.model.Pitch
import com.doremiao.app.domain.model.PracticeMode
import com.doremiao.app.domain.model.ReferenceToneMode
import com.doremiao.app.ui.components.CatMood
import com.doremiao.app.ui.components.ChunkyButton
import com.doremiao.app.ui.components.MiaoMascot
import com.doremiao.app.ui.theme.DoReMiaoColors
import com.doremiao.app.ui.theme.LocalDoReMiaoColors

private enum class RangePreset(val label: String, val sublabel: String, val pitches: List<Pitch>, val earOnly: Boolean = false) {
    BASIC("Do4 – Sol4", "Prime 5 note", listOf(Pitch.C4, Pitch.D4, Pitch.E4, Pitch.F4, Pitch.G4)),
    ONE_OCTAVE("Do4 – Si4", "1 ottava", Pitch.OCTAVE_4),
    TREBLE_FULL("Do4 – La5", "Chiave di violino", Pitch.TREBLE_STANDARD),
    EXTENDED("Do3 – La5", "Estesa (2+ ottave)", Pitch.ALL_SUPPORTED, earOnly = true)
}

private enum class InstrumentOption(val label: String) {
    PIANO("🎹 Piano"),
    GUITAR("🎸 Chitarra"),
    MIXED("🎲 Misto")
}

@Composable
fun RipassoScreen(
    overview: UserProgressOverview,
    settings: UserSettings,
    onStartSmartReview: (PracticeMode) -> Unit,
    onStartFreePractice: (PracticeMode, Instrument, Boolean, List<Pitch>, ReferenceToneMode, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalDoReMiaoColors.current

    val weakSight = remember(overview.noteStats) {
        SmartReviewGenerator.weakestNotes(overview.statsForMode(PracticeMode.SIGHT_READING), 3)
    }
    val weakEar = remember(overview.noteStats) {
        SmartReviewGenerator.weakestNotes(overview.statsForMode(PracticeMode.EAR_TRAINING), 3)
    }

    var selectedMode by remember { mutableStateOf(PracticeMode.SIGHT_READING) }
    var selectedInstrumentOption by remember {
        mutableStateOf(
            if (settings.defaultInstrument == Instrument.GUITAR) InstrumentOption.GUITAR
            else InstrumentOption.PIANO
        )
    }
    var selectedRange by remember { mutableStateOf(RangePreset.ONE_OCTAVE) }
    var selectedRefMode by remember { mutableStateOf(ReferenceToneMode.ON_DEMAND) }
    var selectedCount by remember { mutableIntStateOf(10) }

    Column(modifier = modifier.fillMaxSize()) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ripasso & Pratica",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Card 1: Smart Review
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(BorderStroke(2.dp, extra.cardBorder), RoundedCornerShape(22.dp))
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MiaoMascot(mood = CatMood.HAPPY, size = 66.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = DoReMiaoColors.GingerPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Ripasso intelligente",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Allena soprattutto le note in cui sbagli di più!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extra.mutedText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Weak notes pills preview
                    val weakLabelSight = if (weakSight.isEmpty()) {
                        "Completa una lezione per scoprire i punti deboli"
                    } else {
                        "Da rinforzare: " + weakSight.joinToString(", ") {
                            "${it.noteName.label(settings.notationSystem)} (${it.accuracyPercent}%)"
                        }
                    }
                    val weakLabelEar = if (weakEar.isEmpty()) {
                        "Completa una lezione di orecchio per personalizzare"
                    } else {
                        "Da rinforzare: " + weakEar.joinToString(", ") {
                            "${it.noteName.label(settings.notationSystem)} (${it.accuracyPercent}%)"
                        }
                    }

                    Text(
                        text = "Lettura · $weakLabelSight",
                        style = MaterialTheme.typography.labelMedium,
                        color = extra.mutedText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ChunkyButton(
                        onClick = { onStartSmartReview(PracticeMode.SIGHT_READING) },
                        containerColor = DoReMiaoColors.GingerPrimary,
                        shadowColor = DoReMiaoColors.GingerDark,
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("RIPASSO LETTURA", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Orecchio · $weakLabelEar",
                        style = MaterialTheme.typography.labelMedium,
                        color = extra.mutedText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ChunkyButton(
                        onClick = { onStartSmartReview(PracticeMode.EAR_TRAINING) },
                        containerColor = DoReMiaoColors.TealSecondary,
                        shadowColor = DoReMiaoColors.TealDark,
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        Icon(Icons.Rounded.Headphones, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("RIPASSO ORECCHIO", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            // Card 2: Free Practice Configurator
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(BorderStroke(2.dp, extra.cardBorder), RoundedCornerShape(22.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = DoReMiaoColors.BerryPurple,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pratica libera",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    // Mode toggle
                    ConfigSectionLabel("Modalità")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PracticeMode.entries.forEach { mode ->
                            SelectableChip(
                                text = if (mode == PracticeMode.SIGHT_READING) "🎼 Lettura" else "🎧 Orecchio",
                                selected = selectedMode == mode,
                                accent = DoReMiaoColors.GingerPrimary,
                                onClick = {
                                    selectedMode = mode
                                    if (mode == PracticeMode.SIGHT_READING && selectedRange.earOnly) {
                                        selectedRange = RangePreset.TREBLE_FULL
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Instrument selector (relevant for Ear-Training & Sight-Reading audio)
                    ConfigSectionLabel("Strumento")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val options = if (selectedMode == PracticeMode.EAR_TRAINING) {
                            InstrumentOption.entries
                        } else {
                            listOf(InstrumentOption.PIANO, InstrumentOption.GUITAR)
                        }
                        options.forEach { opt ->
                            SelectableChip(
                                text = opt.label,
                                selected = selectedInstrumentOption == opt,
                                accent = DoReMiaoColors.TealSecondary,
                                onClick = { selectedInstrumentOption = opt },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Range presets
                    ConfigSectionLabel("Estensione note")
                    val presets = RangePreset.entries.filter { !it.earOnly || selectedMode == PracticeMode.EAR_TRAINING }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        presets.chunked(2).forEach { rowPresets ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowPresets.forEach { preset ->
                                    SelectableChip(
                                        text = "${preset.label}\n${preset.sublabel}",
                                        selected = selectedRange == preset,
                                        accent = DoReMiaoColors.SkyBlue,
                                        onClick = { selectedRange = preset },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Reference tone selector (Ear-Training only)
                    if (selectedMode == PracticeMode.EAR_TRAINING) {
                        ConfigSectionLabel("Nota di riferimento (Do)")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ReferenceToneMode.entries.forEach { ref ->
                                SelectableChip(
                                    text = ref.displayName,
                                    selected = selectedRefMode == ref,
                                    accent = DoReMiaoColors.BerryPurple,
                                    onClick = { selectedRefMode = ref },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Question count
                    ConfigSectionLabel("Numero di domande")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10, 15, 20).forEach { count ->
                            SelectableChip(
                                text = "$count note",
                                selected = selectedCount == count,
                                accent = DoReMiaoColors.SuccessGreen,
                                onClick = { selectedCount = count },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    ChunkyButton(
                        onClick = {
                            val instrument = when (selectedInstrumentOption) {
                                InstrumentOption.GUITAR -> Instrument.GUITAR
                                else -> Instrument.PIANO
                            }
                            val mix = selectedInstrumentOption == InstrumentOption.MIXED &&
                                selectedMode == PracticeMode.EAR_TRAINING
                            onStartFreePractice(
                                selectedMode,
                                instrument,
                                mix,
                                selectedRange.pitches,
                                selectedRefMode,
                                selectedCount
                            )
                        },
                        containerColor = DoReMiaoColors.BerryPurple,
                        shadowColor = DoReMiaoColors.BerryDark
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AVVIA PRATICA LIBERA",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ConfigSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = LocalDoReMiaoColors.current.mutedText
    )
}

@Composable
private fun SelectableChip(
    text: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalDoReMiaoColors.current
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) accent.copy(alpha = 0.16f) else extra.subtleSurface)
            .border(BorderStroke(2.dp, if (selected) accent else extra.cardBorder), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
            lineHeight = 17.sp
        )
    }
}
