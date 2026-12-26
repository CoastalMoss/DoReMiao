package com.doremiao.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LessonProgressEntity::class,
        NoteStatEntity::class,
        DailyActivityEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DoReMiaoDatabase : RoomDatabase() {
    abstract fun dao(): DoReMiaoDao

    companion object {
        @Volatile
        private var INSTANCE: DoReMiaoDatabase? = null

        fun getInstance(context: Context): DoReMiaoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DoReMiaoDatabase::class.java,
                    "doremiao_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
