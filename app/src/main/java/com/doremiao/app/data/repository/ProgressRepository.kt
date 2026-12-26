package com.doremiao.app.data.repository

import com.doremiao.app.data.local.DailyActivityEntity
import com.doremiao.app.data.local.DoReMiaoDao
import com.doremiao.app.data.local.LessonProgressEntity
import com.doremiao.app.data.local.NoteStatEntity
import com.doremiao.app.domain.engine.LessonSummary
import com.doremiao.app.domain.engine.NoteMasterySnapshot
import com.doremiao.app.domain.engine.StreakCalculator
import com.doremiao.app.domain.model.CatRank
import com.doremiao.app.domain.model.NoteName
import com.doremiao.app.domain.model.PracticeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import kotlin.math.max

data class LessonProgress(
    val lessonId: String,
    val bestStars: Int,
    val bestAccuracy: Int,
    val timesCompleted: Int
)

data class UserProgressOverview(
    val totalXp: Int = 0,
    val totalLessonsCompleted: Int = 0,
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val practicedToday: Boolean = false,
    val activeEpochDays: Set<Long> = emptySet(),
    val xpToday: Int = 0,
    val catRank: CatRank = CatRank.forXp(0),
    val lessonProgressById: Map<String, LessonProgress> = emptyMap(),
    val noteStats: List<NoteMasterySnapshot> = emptyList()
) {
    val completedLessonIds: Set<String>
        get() = lessonProgressById.keys

    fun statsForMode(mode: PracticeMode): List<NoteMasterySnapshot> =
        noteStats.filter { it.mode == mode }
}

class ProgressRepository(private val dao: DoReMiaoDao) {

    val overviewFlow: Flow<UserProgressOverview> = combine(
        dao.observeLessonProgress(),
        dao.observeNoteStats(),
        dao.observeDailyActivity()
    ) { lessons, notes, days ->
        val today = LocalDate.now().toEpochDay()
        val totalXp = days.sumOf { it.xpEarned }
        val totalLessons = days.sumOf { it.lessonsCompleted }
        val activeDays = days.filter { it.xpEarned > 0 || it.lessonsCompleted > 0 }
            .map { it.epochDay }
            .toSet()
        val xpToday = days.firstOrNull { it.epochDay == today }?.xpEarned ?: 0

        val progressMap = lessons.associate { entity ->
            entity.lessonId to LessonProgress(
                lessonId = entity.lessonId,
                bestStars = entity.bestStars,
                bestAccuracy = entity.bestAccuracy,
                timesCompleted = entity.timesCompleted
            )
        }

        val masteryList = notes.mapNotNull { entity ->
            val mode = runCatching { PracticeMode.valueOf(entity.modeName) }.getOrNull() ?: return@mapNotNull null
            val note = runCatching { NoteName.valueOf(entity.noteName) }.getOrNull() ?: return@mapNotNull null
            NoteMasterySnapshot(
                noteName = note,
                mode = mode,
                attempts = entity.attempts,
                correct = entity.correct,
                lastPracticedEpochMs = entity.lastPracticedEpochMs
            )
        }

        UserProgressOverview(
            totalXp = totalXp,
            totalLessonsCompleted = totalLessons,
            currentStreakDays = StreakCalculator.calculateCurrentStreak(activeDays, today),
            longestStreakDays = StreakCalculator.calculateLongestStreak(activeDays),
            practicedToday = today in activeDays,
            activeEpochDays = activeDays,
            xpToday = xpToday,
            catRank = CatRank.forXp(totalXp),
            lessonProgressById = progressMap,
            noteStats = masteryList
        )
    }

    fun observeNoteStatsForMode(mode: PracticeMode): Flow<List<NoteMasterySnapshot>> =
        overviewFlow.map { it.statsForMode(mode) }

    suspend fun recordLessonCompletion(summary: LessonSummary) {
        val nowMs = System.currentTimeMillis()
        val today = LocalDate.now().toEpochDay()

        // 1. Update lesson progress if tied to a curriculum lesson
        if (summary.lessonId != null) {
            val existing = dao.getLessonProgress(summary.lessonId)
            val updated = LessonProgressEntity(
                lessonId = summary.lessonId,
                bestStars = max(existing?.bestStars ?: 0, summary.stars),
                bestAccuracy = max(existing?.bestAccuracy ?: 0, summary.accuracyPercent),
                timesCompleted = (existing?.timesCompleted ?: 0) + 1,
                lastCompletedEpochMs = nowMs
            )
            dao.upsertLessonProgress(updated)
        }

        // 2. Update per-note mastery statistics (only count original attempts so mastery reflects true recall)
        val grouped = summary.records
            .filter { !it.isReviewRepeat }
            .groupBy { it.pitch.noteName }

        for ((noteName, attempts) in grouped) {
            val key = "${summary.mode.name}_${noteName.name}"
            val existing = dao.getNoteStat(key)
            val newAttempts = (existing?.attempts ?: 0) + attempts.size
            val newCorrect = (existing?.correct ?: 0) + attempts.count { it.isCorrect }
            dao.upsertNoteStat(
                NoteStatEntity(
                    key = key,
                    modeName = summary.mode.name,
                    noteName = noteName.name,
                    attempts = newAttempts,
                    correct = newCorrect,
                    lastPracticedEpochMs = nowMs
                )
            )
        }

        // 3. Update daily activity & XP
        val existingDay = dao.getDailyActivity(today)
        dao.upsertDailyActivity(
            DailyActivityEntity(
                epochDay = today,
                xpEarned = (existingDay?.xpEarned ?: 0) + summary.xpEarned,
                lessonsCompleted = (existingDay?.lessonsCompleted ?: 0) + 1
            )
        )
    }
}
