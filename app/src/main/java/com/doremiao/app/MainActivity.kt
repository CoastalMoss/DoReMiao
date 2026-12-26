package com.doremiao.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.doremiao.app.domain.model.PracticeMode
import com.doremiao.app.ui.DoReMiaoViewModel
import com.doremiao.app.ui.screens.LessonScreen
import com.doremiao.app.ui.screens.ProfiloScreen
import com.doremiao.app.ui.screens.RipassoScreen
import com.doremiao.app.ui.screens.SkillPathScreen
import com.doremiao.app.ui.theme.DoReMiaoColors
import com.doremiao.app.ui.theme.DoReMiaoTheme

private enum class MainTab(val label: String, val icon: ImageVector) {
    LETTURA("Lettura", Icons.Rounded.MusicNote),
    ORECCHIO("Orecchio", Icons.Rounded.Headphones),
    RIPASSO("Ripasso", Icons.Rounded.AutoAwesome),
    PROFILO("Profilo", Icons.Rounded.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DoReMiaoRoot()
        }
    }
}

@Composable
private fun DoReMiaoRoot(viewModel: DoReMiaoViewModel = viewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val overview by viewModel.overview.collectAsStateWithLifecycle()
    val activeLesson by viewModel.lessonState.collectAsStateWithLifecycle()
    val activeInstrument by viewModel.activeInstrument.collectAsStateWithLifecycle()
    val isPlayingAudio by viewModel.isPlayingAudio.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(MainTab.LETTURA) }

    DoReMiaoTheme(themePreference = settings.themePreference) {
        if (activeLesson != null) {
            BackHandler { viewModel.onCloseLesson() }
            LessonScreen(
                state = activeLesson!!,
                settings = settings,
                activeInstrument = activeInstrument,
                isPlayingAudio = isPlayingAudio,
                onSelectNote = viewModel::onSelectNoteAnswer,
                onAdvance = viewModel::onAdvanceLesson,
                onReplayTarget = viewModel::onReplayTargetNote,
                onPlayReferenceDo = viewModel::onPlayReferenceDo,
                onSwitchInstrument = viewModel::onSwitchLessonInstrument,
                onClose = viewModel::onCloseLesson
            )
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = DoReMiaoColors.GingerPrimary,
                                    selectedTextColor = DoReMiaoColors.GingerPrimary,
                                    indicatorColor = DoReMiaoColors.GingerPrimary.copy(alpha = 0.14f)
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentTab) {
                        MainTab.LETTURA -> SkillPathScreen(
                            mode = PracticeMode.SIGHT_READING,
                            overview = overview,
                            settings = settings,
                            onStartLesson = viewModel::startCurriculumLesson,
                            onDefaultInstrumentChange = viewModel::setDefaultInstrument
                        )
                        MainTab.ORECCHIO -> SkillPathScreen(
                            mode = PracticeMode.EAR_TRAINING,
                            overview = overview,
                            settings = settings,
                            onStartLesson = viewModel::startCurriculumLesson,
                            onDefaultInstrumentChange = viewModel::setDefaultInstrument
                        )
                        MainTab.RIPASSO -> RipassoScreen(
                            overview = overview,
                            settings = settings,
                            onStartSmartReview = viewModel::startSmartReview,
                            onStartFreePractice = viewModel::startFreePractice
                        )
                        MainTab.PROFILO -> ProfiloScreen(
                            overview = overview,
                            settings = settings,
                            onSetNotation = viewModel::setNotationSystem,
                            onSetDefaultInstrument = viewModel::setDefaultInstrument,
                            onPreviewInstrument = viewModel::previewInstrument,
                            onSetPlayAudioInSightReading = viewModel::setPlayAudioInSightReading,
                            onSetSoundEffects = viewModel::setSoundEffectsEnabled,
                            onSetTheme = viewModel::setThemePreference
                        )
                    }
                }
            }
        }
    }
}
