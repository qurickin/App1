package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.FestivalEntity
import com.example.data.NoteEntity
import com.example.data.NoticeEntity
import com.example.data.ReaderTheme
import com.example.ui.QurickUiState
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.AssameseFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.QurickThemeTokens

@Composable
fun GlobalSearchPanel(
    state: QurickUiState,
    onReadNote: (String) -> Unit,
    onOpenNotice: (NoticeEntity) -> Unit,
    onOpenFestival: (FestivalEntity) -> Unit,
    onGoQa: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val tokens = QurickThemeTokens.colors
    val q = state.searchQuery.trim().lowercase()

    val noteHits = remember(state.liveNotes, q) {
        state.liveNotes.filter {
            it.titleAs.lowercase().contains(q) || it.titleEn.lowercase().contains(q) ||
                it.subject.lowercase().contains(q) || it.contentText.lowercase().contains(q)
        }
    }
    val qaHits = remember(state.qas, q) {
        state.qas.filter {
            it.qAs.lowercase().contains(q) || it.qEn.lowercase().contains(q) ||
                it.subject.lowercase().contains(q) || it.aAs.lowercase().contains(q)
        }
    }
    val noticeHits = remember(state.liveNotices, q) {
        state.liveNotices.filter {
            it.title.lowercase().contains(q) || it.uni.lowercase().contains(q) ||
                it.category.lowercase().contains(q) || it.desc.lowercase().contains(q)
        }
    }
    val festHits = remember(state.liveFestivals, q) {
        state.liveFestivals.filter {
            it.title.lowercase().contains(q) || it.college.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
        }
    }
    val pdfHits = remember(state.liveQaPdfs, q) {
        state.liveQaPdfs.filter {
            it.title.lowercase().contains(q) || it.subject.lowercase().contains(q)
        }
    }

    val total = noteHits.size + qaHits.size + noticeHits.size + festHits.size + pdfHits.size

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "Search Results ($total) for \"${state.searchQuery.trim()}\"",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (total == 0) {
                item { EmptyStateCard("No matching notes, Q&As, notices, festivals, or PDFs found.") }
            }

            if (noteHits.isNotEmpty()) {
                item { Text("Notes", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
                items(noteHits, key = { "sn_${it.id}" }) { note ->
                    SearchResultRow(
                        badge = note.subject,
                        title = localizedTitle(state.prefs.appLang, note.titleAs, note.titleEn),
                        subtitle = "${note.courseType} • ${note.unit} • ${note.readTime}",
                        badgeBg = MaterialTheme.colorScheme.primaryContainer,
                        badgeFg = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = { onReadNote(note.id) }
                    )
                }
            }

            if (qaHits.isNotEmpty()) {
                item { Text("Q&A Bank", style = MaterialTheme.typography.labelLarge, color = tokens.indigoFg) }
                items(qaHits, key = { "sq_${it.id}" }) { qa ->
                    SearchResultRow(
                        badge = "${qa.marks} Marks",
                        title = qa.qAs,
                        subtitle = qa.subject,
                        badgeBg = tokens.indigoBg,
                        badgeFg = tokens.indigoFg,
                        onClick = onGoQa
                    )
                }
            }

            if (pdfHits.isNotEmpty()) {
                item { Text("Q&A PDFs", style = MaterialTheme.typography.labelLarge, color = tokens.cyanFg) }
                items(pdfHits, key = { "sp_${it.id}" }) { pdf ->
                    SearchResultRow(
                        badge = "PDF",
                        title = pdf.title,
                        subtitle = "${pdf.subject} • ${pdf.sizeLabel}",
                        badgeBg = tokens.cyanBg,
                        badgeFg = tokens.cyanFg,
                        onClick = {
                            val err = openPdfOrUrl(context, pdf.localUri, pdf.url)
                            if (err != null) onShowMessage(err)
                        }
                    )
                }
            }

            if (noticeHits.isNotEmpty()) {
                item { Text("Notices", style = MaterialTheme.typography.labelLarge, color = tokens.amberFg) }
                items(noticeHits, key = { "snt_${it.id}" }) { notice ->
                    SearchResultRow(
                        badge = notice.category,
                        title = notice.title,
                        subtitle = "${notice.uni} • ${notice.date}",
                        badgeBg = tokens.amberBg,
                        badgeFg = tokens.amberFg,
                        onClick = { onOpenNotice(notice) }
                    )
                }
            }

            if (festHits.isNotEmpty()) {
                item { Text("Festivals", style = MaterialTheme.typography.labelLarge, color = tokens.orangeFg) }
                items(festHits, key = { "sf_${it.id}" }) { fest ->
                    SearchResultRow(
                        badge = fest.category,
                        title = fest.title,
                        subtitle = "${fest.college} • ${fest.date}",
                        badgeBg = tokens.orangeBg,
                        badgeFg = tokens.orangeFg,
                        onClick = { onOpenFestival(fest) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    badge: String,
    title: String,
    subtitle: String,
    badgeBg: Color,
    badgeFg: Color,
    onClick: () -> Unit
) {
    val tokens = QurickThemeTokens.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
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
            BadgeTag(badge, badgeBg, badgeFg)
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = if (containsAssamese(title)) AssameseFontFamily else InterFontFamily
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun NoteReaderModal(
    note: NoteEntity,
    fontSizeSp: Int,
    readerTheme: ReaderTheme,
    isSaved: Boolean,
    isCachedPdf: Boolean,
    onClose: () -> Unit,
    onChangeFontSize: (Int) -> Unit,
    onSetReaderTheme: (ReaderTheme) -> Unit,
    onToggleSave: () -> Unit,
    onCachePdf: () -> Unit
) {
    BackHandler(onBack = onClose)
    val palette = QurickThemeTokens.readerPalette(readerTheme)

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
        ) {
            // Reader Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.headerBackground)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("reader_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Close reader",
                                tint = palette.bodyText
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = note.titleAs,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = if (containsAssamese(note.titleAs)) AssameseFontFamily else InterFontFamily
                                ),
                                color = palette.bodyText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${note.subject} • ${note.courseType} • ${note.unit}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.metaText,
                                maxLines = 1
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onChangeFontSize(-1) },
                            modifier = Modifier.testTag("reader_font_minus")
                        ) {
                            Text("A-", style = MaterialTheme.typography.labelLarge, color = palette.bodyText)
                        }
                        IconButton(
                            onClick = { onChangeFontSize(1) },
                            modifier = Modifier.testTag("reader_font_plus")
                        ) {
                            Text("A+", style = MaterialTheme.typography.labelLarge, color = palette.bodyText)
                        }
                        IconButton(
                            onClick = onToggleSave,
                            modifier = Modifier.testTag("reader_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (isSaved) "Remove bookmark" else "Save bookmark",
                                tint = if (isSaved) AmberPrimary else palette.bodyText
                            )
                        }
                    }
                }
                HorizontalDivider(color = palette.headerBorder)
            }

            // Reader Scroll Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Theme switcher + Cache offline PDF
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ReaderTheme.entries.forEach { mode ->
                                val active = readerTheme == mode
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) MaterialTheme.colorScheme.primary else palette.metaBackground)
                                        .clickable { onSetReaderTheme(mode) }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .testTag("reader_theme_${mode.key}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) Color.White else palette.metaText
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onCachePdf,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, palette.headerBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reader_cache_pdf_button")
                        ) {
                            Icon(
                                imageVector = if (isCachedPdf) Icons.Rounded.OfflinePin else Icons.Rounded.PictureAsPdf,
                                contentDescription = null,
                                tint = palette.headingText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(5.dp))
                            Text(
                                text = if (isCachedPdf) "Offline" else "Cache PDF",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.headingText
                            )
                        }
                    }

                    // Thumbnail banner if present
                    if (note.thumbnailRef.isNotBlank()) {
                        QurickImage(
                            imgRef = note.thumbnailRef,
                            contentDescription = note.titleEn.ifBlank { note.titleAs },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }

                    // Meta Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.metaBackground,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = note.titleAs,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = if (containsAssamese(note.titleAs)) AssameseFontFamily else InterFontFamily,
                                    fontSize = (fontSizeSp + 2).sp,
                                    lineHeight = (fontSizeSp + 9).sp
                                ),
                                color = palette.headingText
                            )
                            if (note.titleEn.isNotBlank()) {
                                Text(
                                    text = note.titleEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.metaText
                                )
                            }
                            Text(
                                text = "${note.readTime} read • Updated ${note.updated}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.metaText
                            )
                        }
                    }

                    // Formatted Note Body
                    val lines = remember(note.contentText) { note.contentText.lines() }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        lines.forEach { rawLine ->
                            val line = rawLine.trim()
                            when {
                                line.isEmpty() -> Spacer(modifier = Modifier.height(4.dp))
                                line.startsWith("## ") -> {
                                    Text(
                                        text = line.removePrefix("## "),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = if (containsAssamese(line)) AssameseFontFamily else InterFontFamily,
                                            fontSize = (fontSizeSp + 3).sp,
                                            lineHeight = (fontSizeSp + 10).sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = palette.headingText,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                                else -> {
                                    val annotated = buildBoldAnnotatedText(line)
                                    Text(
                                        text = annotated,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = if (containsAssamese(line)) AssameseFontFamily else InterFontFamily,
                                            fontSize = fontSizeSp.sp,
                                            lineHeight = (fontSizeSp + 10).sp
                                        ),
                                        color = palette.bodyText
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

private fun buildBoldAnnotatedText(line: String) = buildAnnotatedString {
    val parts = line.split("**")
    parts.forEachIndexed { idx, part ->
        if (idx % 2 == 1) {
            withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append(part) }
        } else {
            append(part)
        }
    }
}

@Composable
fun NoticeDetailDialog(
    notice: NoticeEntity,
    onDismiss: () -> Unit
) {
    val tokens = QurickThemeTokens.colors
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, tokens.cardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BadgeTag(notice.category, tokens.amberBg, tokens.amberFg)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close notice")
                    }
                }
                Text(
                    text = notice.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${notice.uni} • ${notice.date}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                HorizontalDivider(color = tokens.cardBorder)
                Text(
                    text = notice.desc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                ) {
                    Text("Close", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun FestivalDetailDialog(
    festival: FestivalEntity,
    isReminded: Boolean,
    onToggleReminder: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = QurickThemeTokens.colors
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, tokens.cardBorder)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                ) {
                    QurickImage(
                        imgRef = festival.imgRef,
                        contentDescription = festival.title,
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close details", tint = Color.White)
                    }
                }
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BadgeTag(festival.category, tokens.orangeBg, tokens.orangeFg)
                    Text(
                        text = festival.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.LocationOn, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        Text(
                            text = "${festival.college} • ${festival.venue}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.CalendarMonth, null, tint = tokens.orangeFg, modifier = Modifier.size(16.dp))
                        Text(
                            text = "${festival.date} • ${festival.time}",
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.orangeFg
                        )
                    }
                    Text(
                        text = festival.desc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onToggleReminder,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isReminded) tokens.emeraldBg else tokens.orangeFg,
                            contentColor = if (isReminded) tokens.emeraldFg else Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("modal_festival_remind")
                    ) {
                        Icon(
                            imageVector = if (isReminded) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = if (isReminded) "Reminder Set" else "Add Reminder",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrivacyShieldOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF50B1221))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = AmberPrimary.copy(alpha = 0.2f),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = AmberPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            Text(
                text = "Content Protected",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            Text(
                text = "Return to Qurick to continue reading copyrighted BA study notes.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFCBD5E1),
                textAlign = TextAlign.Center
            )
        }
    }
}
