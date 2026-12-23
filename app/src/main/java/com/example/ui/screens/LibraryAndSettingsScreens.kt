package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.SeedData
import com.example.ui.QurickUiState
import com.example.ui.components.BadgeTag
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NoteListCard
import com.example.ui.components.SubjectDropdown
import com.example.ui.components.containsAssamese
import com.example.ui.components.openPdfOrUrl
import com.example.ui.theme.AssameseFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.QurickThemeTokens
import kotlin.math.roundToInt

@Composable
fun QaPdfsScreen(
    state: QurickUiState,
    onSelectSubject: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val tokens = QurickThemeTokens.colors
    val subjectOptions = remember(state.subjectNames) { listOf("All") + state.subjectNames }
    val filtered = remember(state.liveQaPdfs, state.qaPdfFilterSubject) {
        state.liveQaPdfs.filter {
            state.qaPdfFilterSubject == "All" || it.subject == state.qaPdfFilterSubject
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "PDF for Question & Answer",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Download subject-wise exam Q&A PDFs prepared for BA degree revision.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SubjectDropdown(
                        label = "Filter by Subject",
                        options = subjectOptions,
                        selectedOption = state.qaPdfFilterSubject,
                        onSelect = onSelectSubject,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (filtered.isEmpty()) {
                item { EmptyStateCard("No Q&A PDFs uploaded for this subject yet.") }
            } else {
                items(filtered, key = { it.id }) { pdf ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = tokens.cyanBg,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.PictureAsPdf,
                                            contentDescription = null,
                                            tint = tokens.cyanFg,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        BadgeTag(pdf.subject, tokens.cyanBg, tokens.cyanFg)
                                        if (pdf.localUri.isNotBlank()) {
                                            BadgeTag("OFFLINE READY", tokens.emeraldBg, tokens.emeraldFg)
                                        }
                                        Text(
                                            text = "${pdf.sizeLabel} • ${pdf.date}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                            color = tokens.subtleText
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = pdf.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    val error = openPdfOrUrl(context, pdf.localUri, pdf.url)
                                    if (error != null) {
                                        onShowMessage(error)
                                    } else {
                                        onShowMessage("Opening ${pdf.title}")
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = tokens.cyanFg,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("download_pdf_${pdf.id}")
                            ) {
                                Icon(Icons.Rounded.Download, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = if (pdf.localUri.isNotBlank()) "Open PDF" else "Download PDF",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavedScreen(
    state: QurickUiState,
    onReadNote: (String) -> Unit,
    onToggleSaveNote: (String) -> Unit,
    onOpenFestival: (String) -> Unit
) {
    val tokens = QurickThemeTokens.colors
    val savedNotes = state.liveNotes.filter { state.prefs.savedNoteIds.contains(it.id) }
    val revisedQas = state.qas.filter { state.prefs.revisedQaIds.contains(it.id) }
    val remindedFests = state.liveFestivals.filter { state.prefs.reminderEventIds.contains(it.id) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Saved / Offline Library",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            item {
                Text(
                    text = "Bookmarked Notes (${savedNotes.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (savedNotes.isEmpty()) {
                item { EmptyStateCard("No bookmarked notes yet. Tap the bookmark icon on any note.") }
            } else {
                items(savedNotes, key = { it.id }) { note ->
                    NoteListCard(
                        note = note,
                        appLang = state.prefs.appLang,
                        isSaved = true,
                        onRead = { onReadNote(note.id) },
                        onToggleSave = { onToggleSaveNote(note.id) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Revised Q&As (${revisedQas.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (revisedQas.isEmpty()) {
                item { EmptyStateCard("Mark Q&As as revised to track them here.") }
            } else {
                items(revisedQas, key = { it.id }) { qa ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                BadgeTag("${qa.marks} Marks", tokens.indigoBg, tokens.indigoFg)
                                BadgeTag(qa.subject, tokens.emeraldBg, tokens.emeraldFg)
                            }
                            Text(
                                text = qa.qAs,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = if (containsAssamese(qa.qAs)) AssameseFontFamily else InterFontFamily
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Festival Reminders (${remindedFests.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (remindedFests.isEmpty()) {
                item { EmptyStateCard("No festival reminders added yet.") }
            } else {
                items(remindedFests, key = { it.id }) { fest ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenFestival(fest.id) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.orangeBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(fest.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text("${fest.date} • ${fest.college}", style = MaterialTheme.typography.bodySmall, color = tokens.orangeFg)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FaqsScreen() {
    val tokens = QurickThemeTokens.colors
    var expandedId by remember { mutableStateOf<String?>(SeedData.faqs.firstOrNull()?.id) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Frequently Asked Questions",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Help & answers for Assam BA students using Qurick.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(SeedData.faqs, key = { it.id }) { faq ->
                val expanded = expandedId == faq.id
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tokens.cardBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedId = if (expanded) null else faq.id }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = faq.question,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = if (containsAssamese(faq.question)) AssameseFontFamily else InterFontFamily,
                                    fontSize = 14.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (expanded) "Collapse" else "Expand",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AnimatedVisibility(visible = expanded) {
                            Text(
                                text = faq.answer,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = if (containsAssamese(faq.answer)) AssameseFontFamily else InterFontFamily,
                                    lineHeight = 21.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    state: QurickUiState,
    onSetDarkMode: (Boolean) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetReaderFontSize: (Int) -> Unit,
    onSetNotifEnabled: (Boolean) -> Unit,
    onSetStrictScreenshotLock: (Boolean) -> Unit
) {
    val tokens = QurickThemeTokens.colors
    val prefs = state.prefs

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "App Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Theme Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tokens.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (prefs.darkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text("Appearance Theme", style = MaterialTheme.typography.titleMedium)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ToggleOptionButton(
                                label = "Light Mode",
                                selected = !prefs.darkMode,
                                onClick = { onSetDarkMode(false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_light_mode")
                            )
                            ToggleOptionButton(
                                label = "Dark Mode",
                                selected = prefs.darkMode,
                                onClick = { onSetDarkMode(true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_dark_mode")
                            )
                        }
                    }
                }
            }

            // Language Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tokens.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Translate, null, tint = MaterialTheme.colorScheme.primary)
                            Text("App Language", style = MaterialTheme.typography.titleMedium)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                ToggleOptionButton(
                                    label = lang.label,
                                    selected = prefs.appLang == lang,
                                    onClick = { onSetLanguage(lang) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_lang_${lang.key}")
                                )
                            }
                        }
                    }
                }
            }

            // Reader Font Size
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tokens.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Default Reader Font Size", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${prefs.readerFontSize} sp",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = prefs.readerFontSize.toFloat(),
                            onValueChange = { onSetReaderFontSize(it.roundToInt()) },
                            valueRange = 13f..24f,
                            steps = 10
                        )
                    }
                }
            }

            // Notifications Toggle
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tokens.cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Notifications, null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("Exam Notice Alerts", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Show pinned notice badge on the bell icon",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = prefs.notifEnabled,
                            onCheckedChange = onSetNotifEnabled,
                            modifier = Modifier.testTag("settings_notif_switch")
                        )
                    }
                }
            }

            // Content Protection / Screenshot Lock
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tokens.cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Shield, null, tint = tokens.amberFg)
                            Column {
                                Text("Screen Capture Lock", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Blocks Android screenshots & screen recording (FLAG_SECURE)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = prefs.strictScreenshotLock,
                            onCheckedChange = onSetStrictScreenshotLock,
                            modifier = Modifier.testTag("settings_screenshot_lock_switch")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleOptionButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = QurickThemeTokens.colors
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = if (containsAssamese(label)) AssameseFontFamily else InterFontFamily
            ),
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
        )
    }
}
