package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.qurickDataStore: DataStore<Preferences> by preferencesDataStore(name = "qurick_prefs")

data class QurickPrefsState(
    val darkMode: Boolean = false,
    val appLang: AppLanguage = AppLanguage.BILINGUAL,
    val readerFontSize: Int = 16,
    val readerTheme: ReaderTheme = ReaderTheme.LIGHT,
    val notifEnabled: Boolean = true,
    val strictScreenshotLock: Boolean = false,
    val adminId: String = DEFAULT_ADMIN_ID,
    val adminPin: String = DEFAULT_ADMIN_PIN,
    val adminUnlocked: Boolean = false,
    val lastOpenedNoteId: String = "n1",
    val savedNoteIds: Set<String> = emptySet(),
    val cachedPdfNoteIds: Set<String> = emptySet(),
    val revisedQaIds: Set<String> = emptySet(),
    val completedUnitIds: Set<String> = setOf("s-h1"),
    val reminderEventIds: Set<String> = emptySet()
) {
    companion object {
        const val DEFAULT_ADMIN_ID = "BOBI"
        const val DEFAULT_ADMIN_PIN = "9435149840"
    }
}

class QurickPreferences(context: Context) {
    private val dataStore = context.applicationContext.qurickDataStore

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val APP_LANG = stringPreferencesKey("app_lang")
        val READER_FONT_SIZE = intPreferencesKey("reader_font_size")
        val READER_THEME = stringPreferencesKey("reader_theme")
        val NOTIF_ENABLED = booleanPreferencesKey("notif_enabled")
        val STRICT_SCREENSHOT_LOCK = booleanPreferencesKey("strict_screenshot_lock")
        val ADMIN_ID = stringPreferencesKey("admin_id")
        val ADMIN_PIN = stringPreferencesKey("admin_pin")
        val ADMIN_UNLOCKED = booleanPreferencesKey("admin_unlocked")
        val LAST_OPENED_NOTE_ID = stringPreferencesKey("last_opened_note_id")
        val SAVED_NOTE_IDS = stringSetPreferencesKey("saved_note_ids")
        val CACHED_PDF_NOTE_IDS = stringSetPreferencesKey("cached_pdf_note_ids")
        val REVISED_QA_IDS = stringSetPreferencesKey("revised_qa_ids")
        val COMPLETED_UNIT_IDS = stringSetPreferencesKey("completed_unit_ids")
        val REMINDER_EVENT_IDS = stringSetPreferencesKey("reminder_event_ids")
    }

    val prefsFlow: Flow<QurickPrefsState> = dataStore.data.map { prefs ->
        val langKey = prefs[Keys.APP_LANG] ?: AppLanguage.BILINGUAL.key
        val readerThemeKey = prefs[Keys.READER_THEME] ?: ReaderTheme.LIGHT.key
        QurickPrefsState(
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            appLang = AppLanguage.entries.firstOrNull { it.key == langKey } ?: AppLanguage.BILINGUAL,
            readerFontSize = (prefs[Keys.READER_FONT_SIZE] ?: 16).coerceIn(13, 24),
            readerTheme = ReaderTheme.entries.firstOrNull { it.key == readerThemeKey } ?: ReaderTheme.LIGHT,
            notifEnabled = prefs[Keys.NOTIF_ENABLED] ?: true,
            strictScreenshotLock = prefs[Keys.STRICT_SCREENSHOT_LOCK] ?: false,
            adminId = prefs[Keys.ADMIN_ID] ?: QurickPrefsState.DEFAULT_ADMIN_ID,
            adminPin = prefs[Keys.ADMIN_PIN] ?: QurickPrefsState.DEFAULT_ADMIN_PIN,
            adminUnlocked = prefs[Keys.ADMIN_UNLOCKED] ?: false,
            lastOpenedNoteId = prefs[Keys.LAST_OPENED_NOTE_ID] ?: "n1",
            savedNoteIds = prefs[Keys.SAVED_NOTE_IDS] ?: emptySet(),
            cachedPdfNoteIds = prefs[Keys.CACHED_PDF_NOTE_IDS] ?: emptySet(),
            revisedQaIds = prefs[Keys.REVISED_QA_IDS] ?: emptySet(),
            completedUnitIds = prefs[Keys.COMPLETED_UNIT_IDS] ?: setOf("s-h1"),
            reminderEventIds = prefs[Keys.REMINDER_EVENT_IDS] ?: emptySet()
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setAppLanguage(lang: AppLanguage) {
        dataStore.edit { it[Keys.APP_LANG] = lang.key }
    }

    suspend fun setReaderFontSize(sizeSp: Int) {
        dataStore.edit { it[Keys.READER_FONT_SIZE] = sizeSp.coerceIn(13, 24) }
    }

    suspend fun setReaderTheme(theme: ReaderTheme) {
        dataStore.edit { it[Keys.READER_THEME] = theme.key }
    }

    suspend fun setNotifEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.NOTIF_ENABLED] = enabled }
    }

    suspend fun setStrictScreenshotLock(enabled: Boolean) {
        dataStore.edit { it[Keys.STRICT_SCREENSHOT_LOCK] = enabled }
    }

    suspend fun setAdminUnlocked(unlocked: Boolean) {
        dataStore.edit { it[Keys.ADMIN_UNLOCKED] = unlocked }
    }

    suspend fun updateAdminCredentials(newId: String, newPin: String) {
        dataStore.edit {
            it[Keys.ADMIN_ID] = newId.trim()
            it[Keys.ADMIN_PIN] = newPin.trim()
        }
    }

    suspend fun setLastOpenedNoteId(noteId: String) {
        dataStore.edit { it[Keys.LAST_OPENED_NOTE_ID] = noteId }
    }

    suspend fun toggleSavedNote(noteId: String): Boolean {
        var added = false
        dataStore.edit { prefs ->
            val current = (prefs[Keys.SAVED_NOTE_IDS] ?: emptySet()).toMutableSet()
            added = if (current.contains(noteId)) {
                current.remove(noteId)
                false
            } else {
                current.add(noteId)
                true
            }
            prefs[Keys.SAVED_NOTE_IDS] = current
        }
        return added
    }

    suspend fun markNoteCachedPdf(noteId: String) {
        dataStore.edit { prefs ->
            val current = (prefs[Keys.CACHED_PDF_NOTE_IDS] ?: emptySet()).toMutableSet()
            current.add(noteId)
            prefs[Keys.CACHED_PDF_NOTE_IDS] = current
        }
    }

    suspend fun toggleRevisedQa(qaId: String): Boolean {
        var added = false
        dataStore.edit { prefs ->
            val current = (prefs[Keys.REVISED_QA_IDS] ?: emptySet()).toMutableSet()
            added = if (current.contains(qaId)) {
                current.remove(qaId)
                false
            } else {
                current.add(qaId)
                true
            }
            prefs[Keys.REVISED_QA_IDS] = current
        }
        return added
    }

    suspend fun toggleCompletedUnit(unitId: String): Boolean {
        var added = false
        dataStore.edit { prefs ->
            val current = (prefs[Keys.COMPLETED_UNIT_IDS] ?: setOf("s-h1")).toMutableSet()
            added = if (current.contains(unitId)) {
                current.remove(unitId)
                false
            } else {
                current.add(unitId)
                true
            }
            prefs[Keys.COMPLETED_UNIT_IDS] = current
        }
        return added
    }

    suspend fun toggleReminderEvent(eventId: String): Boolean {
        var added = false
        dataStore.edit { prefs ->
            val current = (prefs[Keys.REMINDER_EVENT_IDS] ?: emptySet()).toMutableSet()
            added = if (current.contains(eventId)) {
                current.remove(eventId)
                false
            } else {
                current.add(eventId)
                true
            }
            prefs[Keys.REMINDER_EVENT_IDS] = current
        }
        return added
    }

    suspend fun resetUserProgressAndCreds() {
        dataStore.edit {
            it[Keys.ADMIN_ID] = QurickPrefsState.DEFAULT_ADMIN_ID
            it[Keys.ADMIN_PIN] = QurickPrefsState.DEFAULT_ADMIN_PIN
            it[Keys.LAST_OPENED_NOTE_ID] = "n1"
            it[Keys.SAVED_NOTE_IDS] = emptySet()
            it[Keys.CACHED_PDF_NOTE_IDS] = emptySet()
            it[Keys.REVISED_QA_IDS] = emptySet()
            it[Keys.COMPLETED_UNIT_IDS] = setOf("s-h1")
            it[Keys.REMINDER_EVENT_IDS] = emptySet()
        }
    }
}
