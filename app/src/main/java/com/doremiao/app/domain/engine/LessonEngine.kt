package com.doremiao.app.domain.engine

import com.doremiao.app.domain.model.Instrument
import com.doremiao.app.domain.model.NoteName
import com.doremiao.app.domain.model.Pitch
import com.doremiao.app.domain.model.PracticeMode
import com.doremiao.app.domain.model.ReferenceToneMode
import kotlin.math.min
import kotlin.random.Random

data class LessonSessionConfig(
    val lessonId: String?, // null for Smart Review / Free Practice
    val title: String,
    val mode: PracticeMode,
    val pitchPool: List<Pitch>,
    val questionCount: Int = 10,
    val referenceToneMode: ReferenceToneMode = ReferenceToneMode.NONE,
    val defaultInstrument: Instrument = Instrument.PIANO,
    val mixInstruments: Boolean = false,
    val pitchWeights: Map<Pitch, Double> = emptyMap()
)

data class ExerciseQuestion(
    val id: Int,
    val pitch: Pitch,
    val instrument: Instrument,
    val isReviewRepeat: Boolean = false
)

data class AnswerFeedback(
    val selectedNote: NoteName,
    val correctNote: NoteName,
    val isCorrect: Boolean,
    val xpGained: Int,
    val comboAfter: Int
)

data class AnswerRecord(
    val pitch: Pitch,
    val chosenNote: NoteName,
    val isCorrect: Boolean,
    val isReviewRepeat: Boolean
)

data class LessonSummary(
    val lessonId: String?,
    val title: String,
    val mode: PracticeMode,
    val totalOriginalQuestions: Int,
    val firstTryCorrect: Int,
    val totalMistakesReviewed: Int,
    val maxCombo: Int,
    val xpEarned: Int,
    val stars: Int,
    val records: List<AnswerRecord>
) {
    val accuracyPercent: Int
        get() = if (totalOriginalQuestions <= 0) 100
        else ((firstTryCorrect * 100.0) / totalOriginalQuestions).toInt().coerceIn(0, 100)
}

data class LessonState(
    val config: LessonSessionConfig,
    val currentQuestion: ExerciseQuestion?,
    val answeredOriginalCount: Int,
    val totalOriginalCount: Int,
    val remainingReviewCount: Int,
    val inReviewMistakesPhase: Boolean,
    val currentCombo: Int,
    val maxCombo: Int,
    val xpEarned: Int,
    val feedback: AnswerFeedback?,
    val isFinished: Boolean,
    val summary: LessonSummary?
) {
    val progressFraction: Float
        get() {
            val total = totalOriginalCount.coerceAtLeast(1)
            return if (isFinished) 1f
            else if (!inReviewMistakesPhase) (answeredOriginalCount.toFloat() / total).coerceIn(0f, 0.96f)
            else 0.96f
        }
}

class LessonEngine(
    private val config: LessonSessionConfig,
    private val random: Random = Random.Default
) {
    private val primaryQueue: ArrayDeque<ExerciseQuestion> = ArrayDeque()
    private val missedReviewQueue: ArrayDeque<ExerciseQuestion> = ArrayDeque()
    private val records: MutableList<AnswerRecord> = mutableListOf()

    private var nextId = 1
    private var currentQuestion: ExerciseQuestion? = null
    private var currentFeedback: AnswerFeedback? = null
    private var answeredOriginalCount = 0
    private var firstTryCorrectCount = 0
    private var totalMistakesReviewed = 0
    private var currentCombo = 0
    private var maxCombo = 0
    private var xpEarned = 0
    private var inReviewPhase = false
    private var finished = false
    private var activeInstrument: Instrument = config.defaultInstrument

    init {
        require(config.pitchPool.isNotEmpty()) { "Pitch pool cannot be empty" }
        generatePrimaryQuestions()
        currentQuestion = primaryQueue.removeFirstOrNull()
    }

    fun state(): LessonState = LessonState(
        config = config,
        currentQuestion = currentQuestion,
        answeredOriginalCount = answeredOriginalCount,
        totalOriginalCount = config.questionCount,
        remainingReviewCount = missedReviewQueue.size + if (inReviewPhase && currentQuestion != null) 1 else 0,
        inReviewMistakesPhase = inReviewPhase,
        currentCombo = currentCombo,
        maxCombo = maxCombo,
        xpEarned = xpEarned,
        feedback = currentFeedback,
        isFinished = finished,
        summary = if (finished) buildSummary() else null
    )

    fun setActiveInstrument(instrument: Instrument) {
        activeInstrument = instrument
        val q = currentQuestion
        if (q != null && !config.mixInstruments && currentFeedback == null) {
            currentQuestion = q.copy(instrument = instrument)
        }
    }

    fun submitAnswer(selectedNote: NoteName): LessonState {
        val question = currentQuestion ?: return state()
        if (currentFeedback != null || finished) return state()

        val isCorrect = selectedNote == question.pitch.noteName
        records.add(
            AnswerRecord(
                pitch = question.pitch,
                chosenNote = selectedNote,
                isCorrect = isCorrect,
                isReviewRepeat = question.isReviewRepeat
            )
        )

        var gainedXp = 0
        if (isCorrect) {
            currentCombo++
            if (currentCombo > maxCombo) maxCombo = currentCombo
            gainedXp = if (question.isReviewRepeat) {
                6
            } else {
                firstTryCorrectCount++
                10 + min(currentCombo - 1, 5) * 2
            }
            xpEarned += gainedXp
            if (question.isReviewRepeat) {
                totalMistakesReviewed++
            }
        } else {
            currentCombo = 0
            // Queue the missed pitch for the end-of-lesson mistake review loop
            missedReviewQueue.addLast(
                ExerciseQuestion(
                    id = nextId++,
                    pitch = question.pitch,
                    instrument = question.instrument,
                    isReviewRepeat = true
                )
            )
        }

        if (!question.isReviewRepeat) {
            answeredOriginalCount++
        }

        currentFeedback = AnswerFeedback(
            selectedNote = selectedNote,
            correctNote = question.pitch.noteName,
            isCorrect = isCorrect,
            xpGained = gainedXp,
            comboAfter = currentCombo
        )

        return state()
    }

    fun advance(): LessonState {
        if (finished || currentFeedback == null) return state()
        currentFeedback = null

        val nextPrimary = primaryQueue.removeFirstOrNull()
        if (nextPrimary != null) {
            currentQuestion = if (config.mixInstruments) nextPrimary else nextPrimary.copy(instrument = activeInstrument)
            return state()
        }

        val nextReview = missedReviewQueue.removeFirstOrNull()
        if (nextReview != null) {
            inReviewPhase = true
            currentQuestion = if (config.mixInstruments) nextReview else nextReview.copy(instrument = activeInstrument)
            return state()
        }

        // Completed! Add perfect bonus if zero first-try mistakes.
        if (firstTryCorrectCount == config.questionCount) {
            xpEarned += 25
        }
        currentQuestion = null
        finished = true
        return state()
    }

    private fun generatePrimaryQuestions() {
        var lastPitch: Pitch? = null
        repeat(config.questionCount) {
            val picked = pickWeightedPitch(lastPitch)
            lastPitch = picked
            val instrument = if (config.mixInstruments) {
                Instrument.entries[random.nextInt(Instrument.entries.size)]
            } else {
                config.defaultInstrument
            }
            primaryQueue.addLast(
                ExerciseQuestion(
                    id = nextId++,
                    pitch = picked,
                    instrument = instrument,
                    isReviewRepeat = false
                )
            )
        }
    }

    private fun pickWeightedPitch(avoid: Pitch?): Pitch {
        val candidates = if (config.pitchPool.size > 1 && avoid != null) {
            config.pitchPool.filter { it != avoid }
        } else {
            config.pitchPool
        }
        val weights = candidates.map { (config.pitchWeights[it] ?: 1.0).coerceAtLeast(0.1) }
        val total = weights.sum()
        var roll = random.nextDouble() * total
        for (i in candidates.indices) {
            roll -= weights[i]
            if (roll <= 0.0) return candidates[i]
        }
        return candidates.last()
    }

    private fun buildSummary(): LessonSummary {
        val accuracy = if (config.questionCount <= 0) 100
        else (firstTryCorrectCount * 100) / config.questionCount
        val stars = when {
            accuracy >= 90 -> 3
            accuracy >= 70 -> 2
            else -> 1
        }
        return LessonSummary(
            lessonId = config.lessonId,
            title = config.title,
            mode = config.mode,
            totalOriginalQuestions = config.questionCount,
            firstTryCorrect = firstTryCorrectCount,
            totalMistakesReviewed = totalMistakesReviewed,
            maxCombo = maxCombo,
            xpEarned = xpEarned,
            stars = stars,
            records = records.toList()
        )
    }
}
