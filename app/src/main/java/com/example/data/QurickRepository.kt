package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.UUID

class QurickRepository(
    private val context: Context,
    private val dao: QurickDao,
    val preferences: QurickPreferences
) {
    val subjectsFlow: Flow<List<SubjectEntity>> = dao.observeSubjects()
    val bannersFlow: Flow<List<BannerEntity>> = dao.observeBanners()
    val notesFlow: Flow<List<NoteEntity>> = dao.observeNotes()
    val qasFlow: Flow<List<QaEntity>> = dao.observeQas()
    val syllabusFlow: Flow<List<SyllabusUnitEntity>> = dao.observeSyllabusUnits()
    val noticesFlow: Flow<List<NoticeEntity>> = dao.observeNotices()
    val festivalsFlow: Flow<List<FestivalEntity>> = dao.observeFestivals()
    val qaPdfsFlow: Flow<List<QaPdfEntity>> = dao.observeQaPdfs()
    val prefsFlow: Flow<QurickPrefsState> = preferences.prefsFlow

    suspend fun ensureSeeded() {
        if (dao.countSubjects() == 0) {
            seedDefaults()
        }
    }

    private suspend fun seedDefaults() {
        dao.insertSubjects(SeedData.defaultSubjects)
        dao.insertBanners(SeedData.defaultBanners)
        dao.insertNotes(SeedData.defaultNotes)
        dao.insertQas(SeedData.defaultQas)
        dao.insertSyllabusUnits(SeedData.defaultSyllabus)
        dao.insertNotices(SeedData.defaultNotices)
        dao.insertFestivals(SeedData.defaultFestivals)
        dao.insertQaPdfs(SeedData.defaultQaPdfs)
    }

    suspend fun resetToDefaults() {
        dao.clearSubjects()
        dao.clearBanners()
        dao.clearNotes()
        dao.clearQas()
        dao.clearSyllabusUnits()
        dao.clearNotices()
        dao.clearFestivals()
        dao.clearQaPdfs()
        seedDefaults()
        preferences.resetUserProgressAndCreds()
    }

    // Subjects
    suspend fun addSubject(name: String, sortOrder: Int) {
        dao.insertSubject(SubjectEntity(name = name.trim(), sortOrder = sortOrder))
    }

    suspend fun deleteSubject(name: String) = dao.deleteSubject(name)

    // Syllabus
    suspend fun addSyllabusUnit(unit: SyllabusUnitEntity) = dao.insertSyllabusUnit(unit)
    suspend fun deleteSyllabusUnit(id: String) = dao.deleteSyllabusUnit(id)

    // Notes
    suspend fun addNote(note: NoteEntity) = dao.insertNote(note)
    suspend fun deleteNote(id: String) = dao.deleteNote(id)

    // Banners
    suspend fun addBanner(banner: BannerEntity) = dao.insertBanner(banner)
    suspend fun deleteBanner(id: String) = dao.deleteBanner(id)

    // Notices
    suspend fun addNotice(notice: NoticeEntity) = dao.insertNotice(notice)
    suspend fun deleteNotice(id: String) = dao.deleteNotice(id)

    // Festivals
    suspend fun addFestival(festival: FestivalEntity) = dao.insertFestival(festival)
    suspend fun deleteFestival(id: String) = dao.deleteFestival(id)

    // Q&As
    suspend fun addQa(qa: QaEntity) = dao.insertQa(qa)
    suspend fun addQas(items: List<QaEntity>) = dao.insertQas(items)
    suspend fun deleteQa(id: String) = dao.deleteQa(id)

    // Q&A PDFs
    suspend fun addQaPdf(pdf: QaPdfEntity) = dao.insertQaPdf(pdf)
    suspend fun deleteQaPdf(id: String) = dao.deleteQaPdf(id)

    /**
     * Copies a picked Photo Picker image URI into internal app storage so it persists across restarts.
     */
    suspend fun copyImageToInternalStorage(uri: Uri, prefix: String = "img"): String = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "media").apply { mkdirs() }
        val ext = context.contentResolver.getType(uri)?.substringAfterLast('/')?.takeIf { it.length in 2..5 } ?: "jpg"
        val destFile = File(dir, "${prefix}_${UUID.randomUUID()}.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output -> input.copyTo(output) }
        } ?: error("Unable to read selected image")
        "file://${destFile.absolutePath}"
    }

    /**
     * Copies a picked PDF document URI into internal app storage and returns (localPath, displayName, sizeLabel).
     */
    suspend fun copyPdfToInternalStorage(uri: Uri): Triple<String, String, String> = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "pdfs").apply { mkdirs() }
        val displayName = queryDisplayName(uri) ?: "study_qa.pdf"
        val safeName = displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val destFile = File(dir, "${System.currentTimeMillis()}_$safeName")
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output -> input.copyTo(output) }
        } ?: error("Unable to read selected PDF")
        val sizeBytes = destFile.length()
        val sizeLabel = when {
            sizeBytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", sizeBytes / (1024f * 1024f))
            sizeBytes >= 1024L -> "${sizeBytes / 1024L} KB"
            else -> "$sizeBytes B"
        }
        Triple(destFile.absolutePath, displayName.removeSuffix(".pdf").removeSuffix(".PDF"), sizeLabel)
    }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        val subjects = subjectsFlow.first()
        val banners = bannersFlow.first()
        val notes = notesFlow.first()
        val qas = qasFlow.first()
        val syllabus = syllabusFlow.first()
        val notices = noticesFlow.first()
        val festivals = festivalsFlow.first()
        val pdfs = qaPdfsFlow.first()
        val prefs = prefsFlow.first()

        root.put("subjects", JSONArray(subjects.map { it.name }))
        root.put("banners", JSONArray().apply {
            banners.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("titleEn", it.titleEn); put("titleAs", it.titleAs)
                    put("sub", it.sub); put("cta", it.cta); put("gotoRoute", it.gotoRoute)
                    put("publishAtEpochMs", it.publishAtEpochMs)
                })
            }
        })
        root.put("notes", JSONArray().apply {
            notes.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("courseType", it.courseType); put("subject", it.subject)
                    put("unit", it.unit); put("titleAs", it.titleAs); put("titleEn", it.titleEn)
                    put("readTime", it.readTime); put("updated", it.updated)
                    put("publishAtEpochMs", it.publishAtEpochMs); put("contentText", it.contentText)
                })
            }
        })
        root.put("qas", JSONArray().apply {
            qas.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("subject", it.subject); put("unit", it.unit)
                    put("marks", it.marks); put("repeated", it.repeated)
                    put("qAs", it.qAs); put("qEn", it.qEn); put("aAs", it.aAs)
                })
            }
        })
        root.put("syllabus", JSONArray().apply {
            syllabus.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("subject", it.subject); put("paperName", it.paperName)
                    put("credits", it.credits); put("unit", it.unit)
                    put("title", it.title); put("topics", it.topics)
                })
            }
        })
        root.put("notices", JSONArray().apply {
            notices.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("pinned", it.pinned); put("category", it.category)
                    put("date", it.date); put("uni", it.uni); put("title", it.title)
                    put("desc", it.desc); put("publishAtEpochMs", it.publishAtEpochMs)
                })
            }
        })
        root.put("festivals", JSONArray().apply {
            festivals.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("category", it.category); put("title", it.title)
                    put("college", it.college); put("date", it.date); put("time", it.time)
                    put("venue", it.venue); put("desc", it.desc); put("publishAtEpochMs", it.publishAtEpochMs)
                })
            }
        })
        root.put("qaPdfs", JSONArray().apply {
            pdfs.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("subject", it.subject); put("title", it.title)
                    put("sizeLabel", it.sizeLabel); put("date", it.date); put("url", it.url)
                    put("publishAtEpochMs", it.publishAtEpochMs)
                })
            }
        })
        root.put("settings", JSONObject().apply {
            put("darkMode", prefs.darkMode)
            put("lang", prefs.appLang.key)
            put("readerFontSize", prefs.readerFontSize)
            put("readerTheme", prefs.readerTheme.key)
            put("notifEnabled", prefs.notifEnabled)
            put("strictScreenshotLock", prefs.strictScreenshotLock)
        })
        root.toString(2)
    }
}
