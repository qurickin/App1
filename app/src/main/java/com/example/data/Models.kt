package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val name: String,
    val sortOrder: Int = 0
)

@Entity(tableName = "banners")
data class BannerEntity(
    @PrimaryKey val id: String,
    val titleEn: String,
    val titleAs: String,
    val sub: String,
    val imgRef: String = "",
    val cta: String = "Explore",
    val gotoRoute: String = "notes",
    val publishAtEpochMs: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val courseType: String,
    val subject: String,
    val unit: String,
    val titleAs: String,
    val titleEn: String,
    val readTime: String,
    val updated: String,
    val publishAtEpochMs: Long = 0L,
    val thumbnailRef: String = "",
    val contentText: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "qas")
data class QaEntity(
    @PrimaryKey val id: String,
    val subject: String,
    val unit: String,
    val marks: Int,
    val repeated: Boolean = true,
    val qAs: String,
    val qEn: String,
    val aAs: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "syllabus_units")
data class SyllabusUnitEntity(
    @PrimaryKey val id: String,
    val subject: String,
    val paperName: String,
    val credits: Int = 4,
    val unit: String,
    val title: String,
    val topics: String,
    val sortOrder: Int = 0
)

@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey val id: String,
    val pinned: Boolean = false,
    val category: String,
    val date: String,
    val uni: String,
    val title: String,
    val desc: String,
    val publishAtEpochMs: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "festivals")
data class FestivalEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val college: String,
    val date: String,
    val time: String,
    val venue: String,
    val imgRef: String = "",
    val desc: String,
    val publishAtEpochMs: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "qa_pdfs")
data class QaPdfEntity(
    @PrimaryKey val id: String,
    val subject: String,
    val title: String,
    val sizeLabel: String,
    val date: String,
    val localUri: String = "",
    val url: String = "",
    val publishAtEpochMs: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

data class FaqItem(
    val id: String,
    val question: String,
    val answer: String
)

enum class AppRoute(val route: String, val label: String) {
    HOME("home", "Home"),
    NOTES("notes", "Notes"),
    QA("qa", "Q&A"),
    SYLLABUS("syllabus", "Syllabus"),
    QA_PDFS("qapdfs", "PDF for Q&A"),
    NOTICES("notices", "Notices"),
    FESTIVALS("festivals", "Festivals"),
    CALENDAR("calendar", "Calendar"),
    SAVED("saved", "Saved"),
    FAQS("faqs", "FAQs"),
    SETTINGS("settings", "Settings"),
    ADMIN("admin", "Admin Panel")
}

enum class ReaderTheme(val key: String, val label: String) {
    LIGHT("light", "Light"),
    SEPIA("sepia", "Sepia"),
    DARK("dark", "Dark")
}

enum class AppLanguage(val key: String, val label: String) {
    BILINGUAL("bilingual", "অসমীয়া + English"),
    ASSAMESE("as", "অসমীয়া"),
    ENGLISH("en", "English")
}

enum class AdminTab(val key: String, val label: String) {
    SUBJECTS("subjects", "Subjects"),
    SYLLABUS("syllabus", "Syllabus"),
    NOTES("notes", "Notes & Thumbnails"),
    BANNERS("banners", "Banners"),
    NOTICES("notices", "Notices"),
    FESTIVALS("festivals", "Festivals"),
    QA("qa", "Q&A"),
    QA_PDFS("qapdfs", "Q&A PDFs"),
    SECURITY("security", "PIN & Backup")
}

fun isScheduledLive(publishAtEpochMs: Long, nowMs: Long = System.currentTimeMillis()): Boolean {
    return publishAtEpochMs <= 0L || publishAtEpochMs <= nowMs
}
