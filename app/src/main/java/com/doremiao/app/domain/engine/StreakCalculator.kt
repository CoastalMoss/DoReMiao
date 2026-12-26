package com.doremiao.app.domain.engine

object StreakCalculator {
    /**
     * Calculates current consecutive day streak ending either today or yesterday.
     * If the user hasn't practiced today OR yesterday, the streak is 0.
     */
    fun calculateCurrentStreak(activeEpochDays: Set<Long>, todayEpochDay: Long): Int {
        if (activeEpochDays.isEmpty()) return 0
        var cursor = when {
            todayEpochDay in activeEpochDays -> todayEpochDay
            (todayEpochDay - 1L) in activeEpochDays -> todayEpochDay - 1L
            else -> return 0
        }
        var streak = 0
        while (cursor in activeEpochDays) {
            streak++
            cursor--
        }
        return streak
    }

    /** Longest historical consecutive day streak. */
    fun calculateLongestStreak(activeEpochDays: Set<Long>): Int {
        if (activeEpochDays.isEmpty()) return 0
        val sorted = activeEpochDays.sorted()
        var best = 1
        var current = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] == sorted[i - 1] + 1L) {
                current++
                if (current > best) best = current
            } else {
                current = 1
            }
        }
        return best
    }
}
