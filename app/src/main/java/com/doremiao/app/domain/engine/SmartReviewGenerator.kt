package com.doremiao.app.domain.engine

import com.doremiao.app.domain.model.NoteName
import com.doremiao.app.domain.model.Pitch
import com.doremiao.app.domain.model.PracticeMode

data class NoteMasterySnapshot(
    val noteName: NoteName,
    val mode: PracticeMode,
    val attempts: Int,
    val correct: Int,
    val lastPracticedEpochMs: Long
) {
    val accuracy: Double
        get() = if (attempts == 0) 0.0 else correct.toDouble() / attempts.toDouble()

    val accuracyPercent: Int
        get() = (accuracy * 100.0).toInt().coerceIn(0, 100)
}

object SmartReviewGenerator {

    /**
     * Computes sampling weights per Pitch based on note error rates and recency.
     * Weak notes (low accuracy) get strongly boosted; never-seen notes get moderate exploration weight.
     */
    fun computePitchWeights(
        pool: List<Pitch>,
        stats: List<NoteMasterySnapshot>,
        nowEpochMs: Long = System.currentTimeMillis()
    ): Map<Pitch, Double> {
        val byNote = stats.associateBy { it.noteName }
        return pool.associateWith { pitch ->
            val stat = byNote[pitch.noteName]
            if (stat == null || stat.attempts == 0) {
                1.8 // Encourage exploring unpracticed notes
            } else {
                val errorRate = 1.0 - stat.accuracy
                val daysSince = ((nowEpochMs - stat.lastPracticedEpochMs).coerceAtLeast(0L)) / 86_400_000.0
                val recencyBoost = (daysSince * 0.15).coerceAtMost(1.2)
                val lowSampleBoost = if (stat.attempts < 5) 0.4 else 0.0
                (0.6 + errorRate * 4.5 + recencyBoost + lowSampleBoost).coerceIn(0.5, 6.5)
            }
        }
    }

    /** Returns the weakest practiced notes sorted from lowest accuracy to highest. */
    fun weakestNotes(
        stats: List<NoteMasterySnapshot>,
        limit: Int = 3
    ): List<NoteMasterySnapshot> {
        return stats
            .filter { it.attempts > 0 }
            .sortedWith(compareBy<NoteMasterySnapshot> { it.accuracy }.thenByDescending { it.attempts })
            .take(limit)
    }
}
