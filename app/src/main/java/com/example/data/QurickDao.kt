package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QurickDao {
    // Subjects
    @Query("SELECT * FROM subjects ORDER BY sortOrder ASC, name ASC")
    fun observeSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT COUNT(*) FROM subjects")
    suspend fun countSubjects(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(items: List<SubjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(item: SubjectEntity)

    @Query("DELETE FROM subjects WHERE name = :name")
    suspend fun deleteSubject(name: String)

    @Query("DELETE FROM subjects")
    suspend fun clearSubjects()

    // Banners
    @Query("SELECT * FROM banners ORDER BY createdAt DESC")
    fun observeBanners(): Flow<List<BannerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBanners(items: List<BannerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBanner(item: BannerEntity)

    @Query("DELETE FROM banners WHERE id = :id")
    suspend fun deleteBanner(id: String)

    @Query("DELETE FROM banners")
    suspend fun clearBanners()

    // Notes
    @Query("SELECT * FROM notes ORDER BY createdAt DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(items: List<NoteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(item: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNote(id: String)

    @Query("DELETE FROM notes")
    suspend fun clearNotes()

    // Q&As
    @Query("SELECT * FROM qas ORDER BY createdAt DESC")
    fun observeQas(): Flow<List<QaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQas(items: List<QaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQa(item: QaEntity)

    @Query("DELETE FROM qas WHERE id = :id")
    suspend fun deleteQa(id: String)

    @Query("DELETE FROM qas")
    suspend fun clearQas()

    // Syllabus Units
    @Query("SELECT * FROM syllabus_units ORDER BY subject ASC, sortOrder ASC, unit ASC")
    fun observeSyllabusUnits(): Flow<List<SyllabusUnitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyllabusUnits(items: List<SyllabusUnitEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyllabusUnit(item: SyllabusUnitEntity)

    @Query("DELETE FROM syllabus_units WHERE id = :id")
    suspend fun deleteSyllabusUnit(id: String)

    @Query("DELETE FROM syllabus_units")
    suspend fun clearSyllabusUnits()

    // Notices
    @Query("SELECT * FROM notices ORDER BY pinned DESC, createdAt DESC")
    fun observeNotices(): Flow<List<NoticeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotices(items: List<NoticeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(item: NoticeEntity)

    @Query("DELETE FROM notices WHERE id = :id")
    suspend fun deleteNotice(id: String)

    @Query("DELETE FROM notices")
    suspend fun clearNotices()

    // Festivals
    @Query("SELECT * FROM festivals ORDER BY createdAt DESC")
    fun observeFestivals(): Flow<List<FestivalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFestivals(items: List<FestivalEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFestival(item: FestivalEntity)

    @Query("DELETE FROM festivals WHERE id = :id")
    suspend fun deleteFestival(id: String)

    @Query("DELETE FROM festivals")
    suspend fun clearFestivals()

    // Q&A PDFs
    @Query("SELECT * FROM qa_pdfs ORDER BY createdAt DESC")
    fun observeQaPdfs(): Flow<List<QaPdfEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQaPdfs(items: List<QaPdfEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQaPdf(item: QaPdfEntity)

    @Query("DELETE FROM qa_pdfs WHERE id = :id")
    suspend fun deleteQaPdf(id: String)

    @Query("DELETE FROM qa_pdfs")
    suspend fun clearQaPdfs()
}
