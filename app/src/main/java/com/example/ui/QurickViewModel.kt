package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AdminTab
import com.example.data.AppLanguage
import com.example.data.AppRoute
import com.example.data.BannerEntity
import com.example.data.FestivalEntity
import com.example.data.NoteEntity
import com.example.data.NoticeEntity
import com.example.data.QaEntity
import com.example.data.QaPdfEntity
import com.example.data.QurickDatabase
import com.example.data.QurickPreferences
import com.example.data.QurickPrefsState
import com.example.data.QurickRepository
import com.example.data.ReaderTheme
import com.example.data.SeedData
import com.example.data.SubjectEntity
import com.example.data.SyllabusUnitEntity
import com.example.data.isScheduledLive
import com.example.ui.components.formatTodayLabel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

data class QurickUiState(
    val route: AppRoute = AppRoute.HOME,
    val searchQuery: String = "",
    val noteFilterCourse: String = "All",
    val noteFilterSubject: String = "All",
    val qaFilterSubject: String = "All",
    val qaFilterMarks: String = "All",
    val qaPdfFilterSubject: String = "All",
    val syllabusFilterSubject: String = "History",
    val noticeFilterCategory: String = "All",
    val festivalFilterCategory: String = "All",
    val adminTab: AdminTab = AdminTab.SUBJECTS,
    val activeReaderNoteId: String? = null,
    val activeNotice: NoticeEntity? = null,
    val activeFestival: FestivalEntity? = null,
    val isAppBackgrounded: Boolean = false,
    val toastMessage: String? = null,
    val nowEpochMs: Long = System.currentTimeMillis(),
    val prefs: QurickPrefsState = QurickPrefsState(),
    val subjects: List<SubjectEntity> = emptyList(),
    val banners: List<BannerEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val qas: List<QaEntity> = emptyList(),
    val syllabus: List<SyllabusUnitEntity> = emptyList(),
    val notices: List<NoticeEntity> = emptyList(),
    val festivals: List<FestivalEntity> = emptyList(),
    val qaPdfs: List<QaPdfEntity> = emptyList()
) {
    val subjectNames: List<String> get() = subjects.map { it.name }

    val liveBanners: List<BannerEntity> get() = banners.filter { isScheduledLive(it.publishAtEpochMs, nowEpochMs) }
    val liveNotes: List<NoteEntity> get() = notes.filter { isScheduledLive(it.publishAtEpochMs, nowEpochMs) }
    val liveNotices: List<NoticeEntity> get() = notices.filter { isScheduledLive(it.publishAtEpochMs, nowEpochMs) }
    val liveFestivals: List<FestivalEntity> get() = festivals.filter { isScheduledLive(it.publishAtEpochMs, nowEpochMs) }
    val liveQaPdfs: List<QaPdfEntity> get() = qaPdfs.filter { isScheduledLive(it.publishAtEpochMs, nowEpochMs) }

    val pinnedNoticeCount: Int
        get() = if (prefs.notifEnabled) liveNotices.count { it.pinned } else 0

    val activeReaderNote: NoteEntity?
        get() = activeReaderNoteId?.let { id -> notes.firstOrNull { it.id == id } }
}

private data class LocalNavState(
    val route: AppRoute = AppRoute.HOME,
    val searchQuery: String = "",
    val noteFilterCourse: String = "All",
    val noteFilterSubject: String = "All",
    val qaFilterSubject: String = "All",
    val qaFilterMarks: String = "All",
    val qaPdfFilterSubject: String = "All",
    val syllabusFilterSubject: String = "History",
    val noticeFilterCategory: String = "All",
    val festivalFilterCategory: String = "All",
    val adminTab: AdminTab = AdminTab.SUBJECTS,
    val activeReaderNoteId: String? = null,
    val activeNotice: NoticeEntity? = null,
    val activeFestival: FestivalEntity? = null,
    val isAppBackgrounded: Boolean = false,
    val toastMessage: String? = null,
    val nowEpochMs: Long = System.currentTimeMillis()
)

private data class ContentBundle(
    val prefs: QurickPrefsState = QurickPrefsState(),
    val subjects: List<SubjectEntity> = emptyList(),
    val banners: List<BannerEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val qas: List<QaEntity> = emptyList()
)

private data class SecondaryBundle(
    val syllabus: List<SyllabusUnitEntity> = emptyList(),
    val notices: List<NoticeEntity> = emptyList(),
    val festivals: List<FestivalEntity> = emptyList(),
    val qaPdfs: List<QaPdfEntity> = emptyList()
)

class QurickViewModel(
    private val repository: QurickRepository
) : ViewModel() {

    private val navState = MutableStateFlow(LocalNavState())

    private val contentBundle = combine(
        repository.prefsFlow,
        repository.subjectsFlow,
        repository.bannersFlow,
        repository.notesFlow,
        repository.qasFlow
    ) { prefs, subjects, banners, notes, qas ->
        ContentBundle(prefs, subjects, banners, notes, qas)
    }

    private val secondaryBundle = combine(
        repository.syllabusFlow,
        repository.noticesFlow,
        repository.festivalsFlow,
        repository.qaPdfsFlow
    ) { syllabus, notices, festivals, qaPdfs ->
        SecondaryBundle(syllabus, notices, festivals, qaPdfs)
    }

    val uiState: StateFlow<QurickUiState> = combine(
        navState,
        contentBundle,
        secondaryBundle
    ) { nav, primary, secondary ->
        val validSubjectNames = primary.subjects.map { it.name }
        val safeSyllabusSubject = when {
            validSubjectNames.contains(nav.syllabusFilterSubject) -> nav.syllabusFilterSubject
            validSubjectNames.isNotEmpty() -> validSubjectNames.first()
            else -> "History"
        }
        QurickUiState(
            route = nav.route,
            searchQuery = nav.searchQuery,
            noteFilterCourse = nav.noteFilterCourse,
            noteFilterSubject = nav.noteFilterSubject,
            qaFilterSubject = nav.qaFilterSubject,
            qaFilterMarks = nav.qaFilterMarks,
            qaPdfFilterSubject = nav.qaPdfFilterSubject,
            syllabusFilterSubject = safeSyllabusSubject,
            noticeFilterCategory = nav.noticeFilterCategory,
            festivalFilterCategory = nav.festivalFilterCategory,
            adminTab = nav.adminTab,
            activeReaderNoteId = nav.activeReaderNoteId,
            activeNotice = nav.activeNotice,
            activeFestival = nav.activeFestival,
            isAppBackgrounded = nav.isAppBackgrounded,
            toastMessage = nav.toastMessage,
            nowEpochMs = nav.nowEpochMs,
            prefs = primary.prefs,
            subjects = primary.subjects,
            banners = primary.banners,
            notes = primary.notes,
            qas = primary.qas,
            syllabus = secondary.syllabus,
            notices = secondary.notices,
            festivals = secondary.festivals,
            qaPdfs = secondary.qaPdfs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = QurickUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        // Periodically refresh timestamp so scheduled posts unlock automatically
        viewModelScope.launch {
            while (isActive) {
                delay(10_000L)
                navState.update { it.copy(nowEpochMs = System.currentTimeMillis()) }
            }
        }
    }

    // Navigation & overlays
    fun navigate(route: AppRoute) {
        navState.update { it.copy(route = route, searchQuery = "") }
    }

    fun navigateByKey(routeKey: String) {
        val target = AppRoute.entries.firstOrNull { it.route == routeKey } ?: AppRoute.NOTES
        navigate(target)
    }

    fun updateSearchQuery(query: String) {
        navState.update { it.copy(searchQuery = query) }
    }

    fun setAppBackgrounded(backgrounded: Boolean) {
        navState.update { it.copy(isAppBackgrounded = backgrounded) }
    }

    fun openReader(noteId: String) {
        navState.update { it.copy(activeReaderNoteId = noteId, searchQuery = "") }
        viewModelScope.launch {
            repository.preferences.setLastOpenedNoteId(noteId)
        }
    }

    fun closeReader() {
        navState.update { it.copy(activeReaderNoteId = null) }
    }

    fun openNotice(notice: NoticeEntity) {
        navState.update { it.copy(activeNotice = notice, searchQuery = "") }
    }

    fun closeNotice() {
        navState.update { it.copy(activeNotice = null) }
    }

    fun openFestival(festival: FestivalEntity) {
        navState.update { it.copy(activeFestival = festival, searchQuery = "") }
    }

    fun closeFestival() {
        navState.update { it.copy(activeFestival = null) }
    }

    fun showToast(message: String) {
        navState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        navState.update { it.copy(toastMessage = null) }
    }

    // Filters
    fun setNoteFilterCourse(course: String) {
        navState.update { it.copy(noteFilterCourse = course) }
    }

    fun setNoteFilterSubject(subject: String) {
        navState.update { it.copy(noteFilterSubject = subject) }
    }

    fun setQaFilterSubject(subject: String) {
        navState.update { it.copy(qaFilterSubject = subject) }
    }

    fun setQaFilterMarks(marks: String) {
        navState.update { it.copy(qaFilterMarks = marks) }
    }

    fun setQaPdfFilterSubject(subject: String) {
        navState.update { it.copy(qaPdfFilterSubject = subject) }
    }

    fun setSyllabusFilterSubject(subject: String) {
        navState.update { it.copy(syllabusFilterSubject = subject) }
    }

    fun setNoticeFilterCategory(category: String) {
        navState.update { it.copy(noticeFilterCategory = category) }
    }

    fun setFestivalFilterCategory(category: String) {
        navState.update { it.copy(festivalFilterCategory = category) }
    }

    fun setAdminTab(tab: AdminTab) {
        navState.update { it.copy(adminTab = tab) }
    }

    // Preferences & progress
    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferences.setDarkMode(enabled)
            showToast(if (enabled) "Dark Mode Enabled" else "Light Mode Enabled")
        }
    }

    fun setAppLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            repository.preferences.setAppLanguage(lang)
            showToast("Language updated")
        }
    }

    fun changeReaderFontSize(delta: Int) {
        val next = (uiState.value.prefs.readerFontSize + delta).coerceIn(13, 24)
        viewModelScope.launch {
            repository.preferences.setReaderFontSize(next)
        }
    }

    fun setReaderFontSize(sizeSp: Int) {
        viewModelScope.launch {
            repository.preferences.setReaderFontSize(sizeSp)
        }
    }

    fun setReaderTheme(theme: ReaderTheme) {
        viewModelScope.launch {
            repository.preferences.setReaderTheme(theme)
        }
    }

    fun setNotifEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferences.setNotifEnabled(enabled)
            showToast(if (enabled) "Notifications Enabled" else "Notifications Muted")
        }
    }

    fun setStrictScreenshotLock(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferences.setStrictScreenshotLock(enabled)
            showToast(
                if (enabled) "Screen Capture Lock Enabled" else "Screen Capture Lock Disabled"
            )
        }
    }

    fun toggleSavedNote(noteId: String) {
        viewModelScope.launch {
            val added = repository.preferences.toggleSavedNote(noteId)
            showToast(if (added) "Saved for Offline Reading" else "Removed from Saved")
        }
    }

    fun cacheNoteAsPdf(noteId: String) {
        viewModelScope.launch {
            repository.preferences.markNoteCachedPdf(noteId)
            if (!uiState.value.prefs.savedNoteIds.contains(noteId)) {
                repository.preferences.toggleSavedNote(noteId)
            }
            showToast("Note cached for offline study!")
        }
    }

    fun toggleRevisedQa(qaId: String) {
        viewModelScope.launch {
            val added = repository.preferences.toggleRevisedQa(qaId)
            showToast(if (added) "Marked as Revised" else "Unmarked")
        }
    }

    fun toggleCompletedUnit(unitId: String) {
        viewModelScope.launch {
            repository.preferences.toggleCompletedUnit(unitId)
        }
    }

    fun toggleFestivalReminder(festivalId: String) {
        viewModelScope.launch {
            val added = repository.preferences.toggleReminderEvent(festivalId)
            showToast(if (added) "Event Reminder Added" else "Reminder Removed")
        }
    }

    // Admin authentication
    fun loginAdmin(idInput: String, pinInput: String) {
        val prefs = uiState.value.prefs
        if (idInput.trim() == prefs.adminId && pinInput.trim() == prefs.adminPin) {
            viewModelScope.launch {
                repository.preferences.setAdminUnlocked(true)
                showToast("Admin Access Unlocked")
            }
        } else {
            showToast("Invalid Admin ID or PIN")
        }
    }

    fun logoutAdmin() {
        viewModelScope.launch {
            repository.preferences.setAdminUnlocked(false)
            showToast("Admin Locked")
        }
    }

    fun updateAdminCredentials(newId: String, newPin: String) {
        val cleanId = newId.trim()
        val cleanPin = newPin.trim()
        if (cleanId.isEmpty() || cleanPin.length < 4) {
            showToast("Enter valid ID & PIN (4+ chars)")
            return
        }
        viewModelScope.launch {
            repository.preferences.updateAdminCredentials(cleanId, cleanPin)
            showToast("Admin Credentials Updated!")
        }
    }

    fun resetToDefaults() {
        viewModelScope.launch {
            repository.resetToDefaults()
            showToast("Portal Reset to Default Data")
        }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    // Admin CRUD
    fun addSubject(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) {
            showToast("Enter a subject name")
            return
        }
        if (uiState.value.subjectNames.any { it.equals(clean, ignoreCase = true) }) {
            showToast("Subject already exists")
            return
        }
        viewModelScope.launch {
            repository.addSubject(clean, uiState.value.subjects.size)
            showToast("Added Subject: $clean")
        }
    }

    fun deleteSubject(name: String) {
        viewModelScope.launch {
            repository.deleteSubject(name)
            showToast("Subject deleted")
        }
    }

    fun addSyllabusUnit(subject: String, paperName: String, credits: Int, unit: String, title: String, topics: String) {
        if (title.isBlank()) {
            showToast("Enter unit title")
            return
        }
        viewModelScope.launch {
            repository.addSyllabusUnit(
                SyllabusUnitEntity(
                    id = "sy-${UUID.randomUUID().toString().take(8)}",
                    subject = subject,
                    paperName = paperName.ifBlank { "Core Paper" },
                    credits = credits.coerceIn(1, 10),
                    unit = unit.ifBlank { "Unit 1" },
                    title = title.trim(),
                    topics = topics.trim(),
                    sortOrder = uiState.value.syllabus.count { it.subject == subject }
                )
            )
            showToast("Syllabus Unit Added!")
        }
    }

    fun deleteSyllabusUnit(id: String) {
        viewModelScope.launch {
            repository.deleteSyllabusUnit(id)
            showToast("Deleted")
        }
    }

    fun addNote(
        subject: String,
        courseType: String,
        unit: String,
        titleAs: String,
        titleEn: String,
        contentText: String,
        thumbnailRef: String,
        publishAtEpochMs: Long
    ) {
        if (titleAs.isBlank() || contentText.isBlank()) {
            showToast("Title & content required")
            return
        }
        viewModelScope.launch {
            val words = contentText.trim().split(Regex("\\s+")).size
            val readMin = (words / 120).coerceAtLeast(1)
            repository.addNote(
                NoteEntity(
                    id = "n-${UUID.randomUUID().toString().take(8)}",
                    courseType = courseType,
                    subject = subject,
                    unit = unit.ifBlank { "Unit 1" },
                    titleAs = titleAs.trim(),
                    titleEn = titleEn.trim(),
                    readTime = "$readMin min",
                    updated = formatTodayLabel(),
                    publishAtEpochMs = publishAtEpochMs,
                    thumbnailRef = thumbnailRef,
                    contentText = contentText.trim()
                )
            )
            showToast(if (publishAtEpochMs > System.currentTimeMillis()) "Note Scheduled!" else "Note Published!")
        }
    }

    fun deleteNote(id: String) {
        viewModelScope.launch {
            repository.deleteNote(id)
            showToast("Deleted")
        }
    }

    fun addBanner(
        titleEn: String,
        titleAs: String,
        sub: String,
        cta: String,
        gotoRoute: String,
        imgRef: String,
        publishAtEpochMs: Long
    ) {
        if (titleEn.isBlank()) {
            showToast("Banner title required")
            return
        }
        viewModelScope.launch {
            repository.addBanner(
                BannerEntity(
                    id = "b-${UUID.randomUUID().toString().take(8)}",
                    titleEn = titleEn.trim(),
                    titleAs = titleAs.trim(),
                    sub = sub.trim(),
                    imgRef = imgRef,
                    cta = cta.ifBlank { "Explore" },
                    gotoRoute = gotoRoute,
                    publishAtEpochMs = publishAtEpochMs
                )
            )
            showToast(if (publishAtEpochMs > System.currentTimeMillis()) "Banner Scheduled!" else "Banner Published!")
        }
    }

    fun deleteBanner(id: String) {
        viewModelScope.launch {
            repository.deleteBanner(id)
            showToast("Deleted")
        }
    }

    fun addNotice(
        uni: String,
        category: String,
        title: String,
        desc: String,
        pinned: Boolean,
        publishAtEpochMs: Long
    ) {
        if (title.isBlank()) {
            showToast("Notice title required")
            return
        }
        viewModelScope.launch {
            repository.addNotice(
                NoticeEntity(
                    id = "nt-${UUID.randomUUID().toString().take(8)}",
                    pinned = pinned,
                    category = category,
                    date = formatTodayLabel(),
                    uni = uni.ifBlank { "All Assam Universities" },
                    title = title.trim(),
                    desc = desc.trim(),
                    publishAtEpochMs = publishAtEpochMs
                )
            )
            showToast(if (publishAtEpochMs > System.currentTimeMillis()) "Notice Scheduled!" else "Notice Published!")
        }
    }

    fun deleteNotice(id: String) {
        viewModelScope.launch {
            repository.deleteNotice(id)
            showToast("Deleted")
        }
    }

    fun addFestival(
        category: String,
        title: String,
        college: String,
        date: String,
        time: String,
        venue: String,
        desc: String,
        imgRef: String,
        publishAtEpochMs: Long
    ) {
        if (title.isBlank()) {
            showToast("Festival title required")
            return
        }
        viewModelScope.launch {
            repository.addFestival(
                FestivalEntity(
                    id = "f-${UUID.randomUUID().toString().take(8)}",
                    category = category,
                    title = title.trim(),
                    college = college.trim(),
                    date = date.ifBlank { "TBA" },
                    time = time.ifBlank { "10:00 AM" },
                    venue = venue.ifBlank { "College Campus" },
                    imgRef = imgRef,
                    desc = desc.trim(),
                    publishAtEpochMs = publishAtEpochMs
                )
            )
            showToast(if (publishAtEpochMs > System.currentTimeMillis()) "Festival Scheduled!" else "Festival Published!")
        }
    }

    fun deleteFestival(id: String) {
        viewModelScope.launch {
            repository.deleteFestival(id)
            showToast("Deleted")
        }
    }

    fun addQa(subject: String, unit: String, marks: Int, qAs: String, qEn: String, aAs: String) {
        if (qAs.isBlank() || aAs.isBlank()) {
            showToast("Question & answer required")
            return
        }
        viewModelScope.launch {
            repository.addQa(
                QaEntity(
                    id = "q-${UUID.randomUUID().toString().take(8)}",
                    subject = subject,
                    unit = unit.ifBlank { "Unit 1" },
                    marks = marks,
                    repeated = true,
                    qAs = qAs.trim(),
                    qEn = qEn.trim(),
                    aAs = aAs.trim()
                )
            )
            showToast("Q&A Added!")
        }
    }

    fun bulkAddQas(subject: String, unit: String, marks: Int, rawText: String) {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val items = lines.mapNotNull { line ->
            val parts = line.split("|").map { it.trim() }
            if (parts.size >= 2) {
                val qAs = parts[0]
                val qEn = if (parts.size >= 3) parts[1] else ""
                val aAs = if (parts.size >= 3) parts.drop(2).joinToString(" | ") else parts[1]
                if (qAs.isNotBlank() && aAs.isNotBlank()) {
                    QaEntity(
                        id = "q-${UUID.randomUUID().toString().take(8)}",
                        subject = subject,
                        unit = unit.ifBlank { "Unit 1" },
                        marks = marks,
                        repeated = true,
                        qAs = qAs,
                        qEn = qEn,
                        aAs = aAs
                    )
                } else null
            } else null
        }
        if (items.isEmpty()) {
            showToast("Use: Question | English | Answer")
            return
        }
        viewModelScope.launch {
            repository.addQas(items)
            showToast("${items.size} Q&As Uploaded!")
        }
    }

    fun deleteQa(id: String) {
        viewModelScope.launch {
            repository.deleteQa(id)
            showToast("Deleted")
        }
    }

    fun addQaPdf(
        subject: String,
        title: String,
        sizeLabel: String,
        localPath: String,
        url: String,
        publishAtEpochMs: Long
    ) {
        if (title.isBlank()) {
            showToast("PDF title required")
            return
        }
        if (localPath.isBlank() && url.isBlank()) {
            showToast("Select a PDF file or enter a link")
            return
        }
        viewModelScope.launch {
            repository.addQaPdf(
                QaPdfEntity(
                    id = "pdf-${UUID.randomUUID().toString().take(8)}",
                    subject = subject,
                    title = title.trim(),
                    sizeLabel = sizeLabel.ifBlank { "PDF File" },
                    date = formatTodayLabel(),
                    localUri = localPath,
                    url = url.trim(),
                    publishAtEpochMs = publishAtEpochMs
                )
            )
            showToast(if (publishAtEpochMs > System.currentTimeMillis()) "PDF Scheduled!" else "PDF Published!")
        }
    }

    fun deleteQaPdf(id: String) {
        viewModelScope.launch {
            repository.deleteQaPdf(id)
            showToast("Deleted")
        }
    }

    suspend fun copyPickedImage(uri: Uri, prefix: String): String =
        repository.copyImageToInternalStorage(uri, prefix)

    suspend fun copyPickedPdf(uri: Uri): Triple<String, String, String> =
        repository.copyPdfToInternalStorage(uri)

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val appContext = context.applicationContext
                    val db = QurickDatabase.getInstance(appContext)
                    val prefs = QurickPreferences(appContext)
                    val repo = QurickRepository(appContext, db.dao(), prefs)
                    return QurickViewModel(repo) as T
                }
            }
        }
    }
}
