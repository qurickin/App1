package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SubjectEntity::class,
        BannerEntity::class,
        NoteEntity::class,
        QaEntity::class,
        SyllabusUnitEntity::class,
        NoticeEntity::class,
        FestivalEntity::class,
        QaPdfEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class QurickDatabase : RoomDatabase() {
    abstract fun dao(): QurickDao

    companion object {
        @Volatile
        private var INSTANCE: QurickDatabase? = null

        fun getInstance(context: Context): QurickDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QurickDatabase::class.java,
                    "qurick_study_portal.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
