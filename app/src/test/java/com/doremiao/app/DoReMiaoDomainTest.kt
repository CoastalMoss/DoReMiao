package com.doremiao.app

import com.doremiao.app.domain.engine.LessonEngine
import com.doremiao.app.domain.engine.LessonSessionConfig
import com.doremiao.app.domain.engine.NoteMasterySnapshot
import com.doremiao.app.domain.engine.SmartReviewGenerator
import com.doremiao.app.domain.engine.StreakCalculator
import com.doremiao.app.domain.model.Curriculum
import com.doremiao.app.domain.model.NoteName
import com.doremiao.app.domain.model.Pitch
import com.doremiao.app.domain.model.PracticeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DoReMiaoDomainTest {

    @Test
    fun pitchStaffStepAndLedgerLinesAreAccurateForTrebleClef() {
        // C4 (Do4): 1 ledger line below staff (step -2), stem UP
        assertEquals(-2, Pitch.C4.staffStepFromE4)
        assertEquals(listOf(-2), Pitch.C4.ledgerLineSteps)
        assertTrue(Pitch.C4.stemUp)

        // E4 (Mi4): bottom line (step 0), no ledger lines, stem UP
        assertEquals(0, Pitch.E4.staffStepFromE4)
        assertTrue(Pitch.E4.ledgerLineSteps.isEmpty())
        assertTrue(Pitch.E4.stemUp)

        // B4 (Si4): middle line (step 4), stem DOWN
        assertEquals(4, Pitch.B4.staffStepFromE4)
        assertFalse(Pitch.B4.stemUp)

        // A5 (La5): 1 ledger line above staff (step 10), stem DOWN
        assertEquals(10, Pitch.A5.staffStepFromE4)
        assertEquals(listOf(10), Pitch.A5.ledgerLineSteps)
        assertFalse(Pitch.A5.stemUp)
    }

    @Test
    fun lessonEngineLoopsMissedQuestionsAndCalculatesStars() {
        val config = LessonSessionConfig(
            lessonId = "sr_u1_l1",
            title = "Test",
            mode = PracticeMode.SIGHT_READING,
            pitchPool = listOf(Pitch.C4, Pitch.D4, Pitch.E4),
            questionCount = 5
        )
        val engine = LessonEngine(config, Random(7))

        // Answer question 1 wrong, questions 2..5 right
        val q1 = engine.state().currentQuestion!!
        val wrongNote = NoteName.ordered.first { it != q1.pitch.noteName }
        var state = engine.submitAnswer(wrongNote)
        assertFalse(state.feedback!!.isCorrect)
        assertEquals(0, state.currentCombo)

        state = engine.advance()
        repeat(4) {
            val q = state.currentQuestion!!
            state = engine.submitAnswer(q.pitch.noteName)
            assertTrue(state.feedback!!.isCorrect)
            state = engine.advance()
        }

        // Must now enter mistake review phase for q1!
        assertFalse(state.isFinished)
        assertTrue(state.inReviewMistakesPhase)
        assertEquals(q1.pitch, state.currentQuestion!!.pitch)

        // Answer the review repeat correctly
        state = engine.submitAnswer(q1.pitch.noteName)
        state = engine.advance()
        assertTrue(state.isFinished)

        val summary = state.summary
        assertNotNull(summary)
        assertEquals(5, summary!!.totalOriginalQuestions)
        assertEquals(4, summary.firstTryCorrect)
        assertEquals(80, summary.accuracyPercent)
        assertEquals(2, summary.stars)
        assertEquals(1, summary.totalMistakesReviewed)
    }

    @Test
    fun lessonEngineAwardsPerfectBonusAndThreeStars() {
        val config = LessonSessionConfig(
            lessonId = "ear_u1_l1",
            title = "Perfetto",
            mode = PracticeMode.EAR_TRAINING,
            pitchPool = listOf(Pitch.C4, Pitch.E4, Pitch.G4),
            questionCount = 4
        )
        val engine = LessonEngine(config, Random(123))
        var state = engine.state()
        repeat(4) {
            state = engine.submitAnswer(state.currentQuestion!!.pitch.noteName)
            state = engine.advance()
        }
        assertTrue(state.isFinished)
        val summary = state.summary!!
        assertEquals(100, summary.accuracyPercent)
        assertEquals(3, summary.stars)
        // Base 4*10 + combos (0+2+4+6=12) + perfect bonus 25 = 77 XP
        assertEquals(77, summary.xpEarned)
    }

    @Test
    fun smartReviewPrioritizesWeakNotes() {
        val now = 1_700_000_000_000L
        val stats = listOf(
            NoteMasterySnapshot(NoteName.DO, PracticeMode.SIGHT_READING, attempts = 10, correct = 10, lastPracticedEpochMs = now),
            NoteMasterySnapshot(NoteName.SI, PracticeMode.SIGHT_READING, attempts = 10, correct = 3, lastPracticedEpochMs = now)
        )
        val weights = SmartReviewGenerator.computePitchWeights(listOf(Pitch.C4, Pitch.B4), stats, now)
        assertTrue(weights[Pitch.B4]!! > weights[Pitch.C4]!! * 3.0)

        val weakest = SmartReviewGenerator.weakestNotes(stats, limit = 1)
        assertEquals(NoteName.SI, weakest.first().noteName)
    }

    @Test
    fun streakCalculatorHandlesTodayYesterdayAndGaps() {
        val today = 20_000L
        assertEquals(3, StreakCalculator.calculateCurrentStreak(setOf(19_998L, 19_999L, 20_000L), today))
        assertEquals(2, StreakCalculator.calculateCurrentStreak(setOf(19_998L, 19_999L), today))
        assertEquals(0, StreakCalculator.calculateCurrentStreak(setOf(19_997L, 19_998L), today))
        assertEquals(4, StreakCalculator.calculateLongestStreak(setOf(10L, 11L, 12L, 13L, 20L, 21L)))
    }

    @Test
    fun curriculumUnlocksSequentiallyPerMode() {
        val srLessons = Curriculum.sightReadingUnits.flatMap { it.lessons }
        assertTrue(Curriculum.isLessonUnlocked(srLessons[0], emptySet()))
        assertFalse(Curriculum.isLessonUnlocked(srLessons[1], emptySet()))
        assertTrue(Curriculum.isLessonUnlocked(srLessons[1], setOf(srLessons[0].id)))

        val earLessons = Curriculum.earTrainingUnits.flatMap { it.lessons }
        assertTrue(Curriculum.isLessonUnlocked(earLessons[0], emptySet()))
    }
}
