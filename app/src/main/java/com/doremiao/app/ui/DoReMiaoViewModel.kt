package com.doremiao.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.doremiao.app.DoReMiaoApp
import com.doremiao.app.data.preferences.UserSettings
import com.doremiao.app.data.repository.UserProgressOverview
import com.doremiao.app.domain.engine.LessonEngine
import com.doremiao.app.domain.engine.LessonSessionConfig
import com.doremiao.app.domain.engine.LessonState
import com.doremiao.app.domain.engine.SmartReviewGenerator
import com.doremiao.app.domain.model.Instrument
import com.doremiao.app.domain.model.LessonDefinition
import com.doremiao.app.domain.model.NotationSystem
import com.doremiao.app.domain.model.NoteName
import com.doremiao.app.domain.model.Pitch
import com.doremiao.app.domain.model.PracticeMode
import com.doremiao.app.domain.model.ReferenceToneMode
import com.doremiao.app.domain.model.ThemePreference
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DoReMiaoViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as DoReMiaoApp
    private val progressRepository = app.progressRepository
    private val settingsRepository = app.settingsRepository
    private val soundEngine = app.soundEngine
    private val uiSfx = app.uiSoundEffects

    val settings: StateFlow<UserSettings> = settingsRepository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings()
    )

    val overview: StateFlow<UserProgressOverview> = progressRepository.overviewFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserProgressOverview()
    )

    private var lessonEngine: LessonEngine? = null

    private val _lessonState = MutableStateFlow<LessonState?>(null)
    val lessonState: StateFlow<LessonState?> = _lessonState.asStateFlow()

    private val _activeInstrument = MutableStateFlow(Instrument.PIANO)
    val activeInstrument: StateFlow<Instrument> = _activeInstrument.asStateFlow()

    private val _isPlayingAudio = MutableStateFlow(false)
    val isPlayingAudio: StateFlow<Boolean> = _isPlayingAudio.asStateFlow()

    fun startCurriculumLesson(lesson: LessonDefinition, overrideInstrument: Instrument? = null) {
        val instrument = overrideInstrument ?: settings.value.defaultInstrument
        val config = LessonSessionConfig(
            lessonId = lesson.id,
            title = lesson.title,
            mode = lesson.mode,
            pitchPool = lesson.pitches,
            questionCount = lesson.questionCount,
            referenceToneMode = lesson.referenceToneMode,
            defaultInstrument = instrument,
            mixInstruments = lesson.mixInstruments
        )
        launchSession(config)
    }

    fun startSmartReview(mode: PracticeMode) {
        val pool = when (mode) {
            PracticeMode.SIGHT_READING -> Pitch.TREBLE_STANDARD
            PracticeMode.EAR_TRAINING -> Pitch.OCTAVE_4
        }
        val stats = overview.value.statsForMode(mode)
        val weights = SmartReviewGenerator.computePitchWeights(pool, stats)
        val config = LessonSessionConfig(
            lessonId = null,
            title = if (mode == PracticeMode.SIGHT_READING) "Ripasso Lettura" else "Ripasso Orecchio",
            mode = mode,
            pitchPool = pool,
            questionCount = 10,
            referenceToneMode = if (mode == PracticeMode.EAR_TRAINING) ReferenceToneMode.ON_DEMAND else ReferenceToneMode.NONE,
            defaultInstrument = settings.value.defaultInstrument,
            mixInstruments = false,
            pitchWeights = weights
        )
        launchSession(config)
    }

    fun startFreePractice(
        mode: PracticeMode,
        instrument: Instrument,
        mixInstruments: Boolean,
        pitches: List<Pitch>,
        referenceToneMode: ReferenceToneMode,
        questionCount: Int
    ) {
        val config = LessonSessionConfig(
            lessonId = null,
            title = if (mode == PracticeMode.SIGHT_READING) "Pratica libera · Lettura" else "Pratica libera · Orecchio",
            mode = mode,
            pitchPool = pitches.ifEmpty { Pitch.OCTAVE_4 },
            questionCount = questionCount,
            referenceToneMode = if (mode == PracticeMode.EAR_TRAINING) referenceToneMode else ReferenceToneMode.NONE,
            defaultInstrument = instrument,
            mixInstruments = mixInstruments && mode == PracticeMode.EAR_TRAINING
        )
        launchSession(config)
    }

    private fun launchSession(config: LessonSessionConfig) {
        soundEngine.stopAll()
        _activeInstrument.value = config.defaultInstrument
        val engine = LessonEngine(config)
        lessonEngine = engine
        val state = engine.state()
        _lessonState.value = state
        if (config.mode == PracticeMode.EAR_TRAINING) {
            viewModelScope.launch {
                delay(280L)
                playCurrentEarPrompt(autoIncludeReference = true)
            }
        }
    }

    fun onSelectNoteAnswer(note: NoteName) {
        val engine = lessonEngine ?: return
        val before = engine.state()
        if (before.feedback != null || before.isFinished) return
        val question = before.currentQuestion ?: return

        val updated = engine.submitAnswer(note)
        _lessonState.value = updated

        val feedback = updated.feedback ?: return
        val curSettings = settings.value

        if (curSettings.soundEffectsEnabled) {
            if (feedback.isCorrect) uiSfx.playCorrect() else uiSfx.playWrong()
        }

        // In Sight-Reading, play the musical note on answer/reveal for ear-eye reinforcement!
        if (updated.config.mode == PracticeMode.SIGHT_READING && curSettings.playAudioInSightReading) {
            viewModelScope.launch {
                delay(110L)
                soundEngine.playNote(question.pitch, curSettings.defaultInstrument)
            }
        }
    }

    fun onAdvanceLesson() {
        val engine = lessonEngine ?: return
        val updated = engine.advance()
        _lessonState.value = updated

        if (updated.isFinished) {
            val summary = updated.summary
            if (summary != null) {
                viewModelScope.launch {
                    progressRepository.recordLessonCompletion(summary)
                }
            }
            if (settings.value.soundEffectsEnabled) {
                uiSfx.playVictory()
            }
        } else if (updated.config.mode == PracticeMode.EAR_TRAINING) {
            viewModelScope.launch {
                delay(200L)
                playCurrentEarPrompt(autoIncludeReference = true)
            }
        }
    }

    fun onReplayTargetNote() {
        val state = _lessonState.value ?: return
        val q = state.currentQuestion ?: return
        triggerPulse()
        soundEngine.playNote(q.pitch, q.instrument, stopPrevious = true)
    }

    fun onPlayReferenceDo() {
        val state = _lessonState.value ?: return
        val instrument = state.currentQuestion?.instrument ?: _activeInstrument.value
        triggerPulse()
        soundEngine.playNote(Pitch.C4, instrument, stopPrevious = true)
    }

    fun onPlayReferenceAndTarget() {
        playCurrentEarPrompt(autoIncludeReference = true, forceReference = true)
    }

    fun onSwitchLessonInstrument(instrument: Instrument) {
        _activeInstrument.value = instrument
        val engine = lessonEngine ?: return
        engine.setActiveInstrument(instrument)
        val updated = engine.state()
        _lessonState.value = updated
        val q = updated.currentQuestion
        if (q != null && updated.config.mode == PracticeMode.EAR_TRAINING && updated.feedback == null) {
            triggerPulse()
            soundEngine.playNote(q.pitch, instrument, stopPrevious = true)
        }
    }

    fun onCloseLesson() {
        soundEngine.stopAll()
        lessonEngine = null
        _lessonState.value = null
    }

    private fun playCurrentEarPrompt(autoIncludeReference: Boolean, forceReference: Boolean = false) {
        val state = _lessonState.value ?: return
        val q = state.currentQuestion ?: return
        val shouldPlayRef = forceReference ||
            (autoIncludeReference && state.config.referenceToneMode == ReferenceToneMode.AUTO)

        triggerPulse(durationMs = if (shouldPlayRef) 1350L else 650L)
        if (shouldPlayRef) {
            soundEngine.playReferenceThenTarget(
                referencePitch = Pitch.C4,
                targetPitch = q.pitch,
                instrument = q.instrument
            )
        } else {
            soundEngine.playNote(q.pitch, q.instrument, stopPrevious = true)
        }
    }

    private fun triggerPulse(durationMs: Long = 650L) {
        viewModelScope.launch {
            _isPlayingAudio.value = true
            delay(durationMs)
            _isPlayingAudio.value = false
        }
    }

    fun previewInstrument(instrument: Instrument) {
        soundEngine.playNote(Pitch.C4, instrument, stopPrevious = true)
    }

    // Settings updates
    fun setNotationSystem(system: NotationSystem) {
        viewModelScope.launch { settingsRepository.setNotationSystem(system) }
    }

    fun setDefaultInstrument(instrument: Instrument) {
        viewModelScope.launch { settingsRepository.setDefaultInstrument(instrument) }
    }

    fun setPlayAudioInSightReading(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setPlayAudioInSightReading(enabled) }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSoundEffectsEnabled(enabled) }
    }

    fun setThemePreference(preference: ThemePreference) {
        viewModelScope.launch { settingsRepository.setThemePreference(preference) }
    }
}
