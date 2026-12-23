package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.AppLanguage
import com.example.data.isScheduledLive
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val shortDateFormat: SimpleDateFormat
    get() = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

private val scheduleFormat: SimpleDateFormat
    get() = SimpleDateFormat("dd MMM HH:mm", Locale.ENGLISH)

private val pickerDateFormat: SimpleDateFormat
    get() = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ENGLISH)

fun formatTodayLabel(): String = shortDateFormat.format(Date())

fun formatScheduleBadge(publishAtEpochMs: Long, nowMs: Long): Pair<Boolean, String> {
    return if (isScheduledLive(publishAtEpochMs, nowMs)) {
        true to "Live Now"
    } else {
        false to "Scheduled: ${scheduleFormat.format(Date(publishAtEpochMs))}"
    }
}

fun formatScheduleInput(epochMs: Long): String {
    if (epochMs <= 0L) return ""
    return pickerDateFormat.format(Date(epochMs))
}

fun parseScheduleInput(text: String): Long {
    val clean = text.trim()
    if (clean.isEmpty()) return 0L
    return runCatching {
        pickerDateFormat.parse(clean)?.time ?: 0L
    }.getOrDefault(0L)
}

fun containsAssamese(text: String): Boolean = text.any { it in '\u0980'..'\u09FF' }

fun localizedTitle(lang: AppLanguage, titleAs: String, titleEn: String): String {
    return when (lang) {
        AppLanguage.ENGLISH -> titleEn.ifBlank { titleAs }
        AppLanguage.ASSAMESE -> titleAs.ifBlank { titleEn }
        AppLanguage.BILINGUAL -> titleAs.ifBlank { titleEn }
    }
}

fun localizedSubtitle(lang: AppLanguage, titleAs: String, titleEn: String): String? {
    return when (lang) {
        AppLanguage.BILINGUAL -> titleEn.takeIf { it.isNotBlank() && it != titleAs }
        AppLanguage.ASSAMESE -> null
        AppLanguage.ENGLISH -> null
    }
}

/**
 * Opens a locally copied PDF via FileProvider or an external HTTPS URL via ACTION_VIEW.
 * Returns a human-readable error message if no viewer is available, or null on success.
 */
fun openPdfOrUrl(context: Context, localPath: String, url: String): String? {
    return try {
        val intent = if (localPath.isNotBlank()) {
            val file = File(localPath)
            if (!file.exists()) {
                return "Local PDF file not found on device"
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else if (url.startsWith("http://") || url.startsWith("https://")) {
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
        } else {
            return "No PDF link or file attached yet"
        }
        context.startActivity(intent)
        null
    } catch (_: ActivityNotFoundException) {
        "No PDF viewer or browser app found"
    } catch (e: Exception) {
        e.message ?: "Unable to open PDF"
    }
}

fun shareJsonBackup(context: Context, jsonText: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "application/json"
        putExtra(Intent.EXTRA_SUBJECT, "Qurick Study Portal Backup")
        putExtra(Intent.EXTRA_TEXT, jsonText)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Export Qurick JSON Backup"))
}
