package com.doremiao.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DoReMiaoDao {

    @Query("SELECT * FROM lesson_progress")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun getLessonProgress(lessonId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(entity: LessonProgressEntity)

    @Query("SELECT * FROM note_stats")
    fun observeNoteStats(): Flow<List<NoteStatEntity>>

    @Query("SELECT * FROM note_stats WHERE key = :key")
    suspend fun getNoteStat(key: String): NoteStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNoteStat(entity: NoteStatEntity)

    @Query("SELECT * FROM daily_activity ORDER BY epochDay DESC")
    fun observeDailyActivity(): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity WHERE epochDay = :epochDay")
    suspend fun getDailyActivity(epochDay: Long): DailyActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyActivity(entity: DailyActivityEntity)
}
