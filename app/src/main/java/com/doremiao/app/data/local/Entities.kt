package com.doremiao.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val bestStars: Int,
    val bestAccuracy: Int,
    val timesCompleted: Int,
    val lastCompletedEpochMs: Long
)

@Entity(tableName = "note_stats")
data class NoteStatEntity(
    @PrimaryKey val key: String, // e.g. "SIGHT_READING_DO"
    val modeName: String,
    val noteName: String,
    val attempts: Int,
    val correct: Int,
    val lastPracticedEpochMs: Long
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey val epochDay: Long,
    val xpEarned: Int,
    val lessonsCompleted: Int
)
