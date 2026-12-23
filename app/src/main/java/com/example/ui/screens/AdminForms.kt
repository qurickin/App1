package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SeedData
import com.example.ui.QurickUiState
import com.example.ui.QurickViewModel
import com.example.ui.components.QurickImage
import com.example.ui.components.StatusPill
import com.example.ui.components.SubjectDropdown
import com.example.ui.components.formatScheduleBadge
import com.example.ui.components.formatScheduleInput
import com.example.ui.components.shareJsonBackup
import com.example.ui.theme.QurickThemeTokens
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun AdminCardContainer(
    title: String,
    content: @Composable () -> Unit
) {
    val tokens = QurickThemeTokens.colors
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
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            content()
        }
    }
}

@Composable
fun AdminListRow(
    title: String,
    subtitle: String,
    publishAtEpochMs: Long? = null,
    nowEpochMs: Long = System.currentTimeMillis(),
    onDelete: () -> Unit
) {
    val tokens = QurickThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, tokens.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                if (publishAtEpochMs != null) {
                    val (live, label) = formatScheduleBadge(publishAtEpochMs, nowEpochMs)
                    StatusPill(isLive = live, label = label)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete item",
                    tint = tokens.roseFg
                )
            }
        }
    }
}

@Composable
fun SchedulePickerRow(
    epochMs: Long,
    onChangeEpoch: (Long) -> Unit
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = {
                val cal = Calendar.getInstance().apply {
                    if (epochMs > 0L) timeInMillis = epochMs
                }
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                val picked = Calendar.getInstance().apply {
                                    set(year, month, day, hour, minute, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }
                                onChangeEpoch(picked.timeInMillis)
                            },
                            cal.get(Calendar.HOUR_OF_DAY),
                            cal.get(Calendar.MINUTE),
                            true
                        ).show()
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
                ).show()
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
        ) {
            Icon(Icons.Rounded.Schedule, null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = if (epochMs > 0L) "Publish: ${formatScheduleInput(epochMs)}" else "Schedule Publish (Optional)",
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
        }
        if (epochMs > 0L) {
            IconButton(onClick = { onChangeEpoch(0L) }) {
                Icon(Icons.Rounded.Close, contentDescription = "Clear schedule")
            }
        }
    }
}

@Composable
fun ImagePickRow(
    imgRef: String,
    prefix: String,
    label: String,
    viewModel: QurickViewModel,
    onPicked: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    viewModel.copyPickedImage(uri, prefix)
                }.onSuccess { savedPath ->
                    onPicked(savedPath)
                    viewModel.showToast("Image attached")
                }.onFailure {
                    viewModel.showToast("Failed to load image")
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text(label, style = MaterialTheme.typography.labelMedium)
            }
            if (imgRef.isNotBlank()) {
                IconButton(onClick = { onPicked("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Remove image")
                }
            }
        }
        if (imgRef.isNotBlank()) {
            QurickImage(
                imgRef = imgRef,
                contentDescription = "Selected preview",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        }
    }
}

@Composable
fun AdminSubjectsTab(state: QurickUiState, viewModel: QurickViewModel) {
    var name by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminCardContainer("Add New Subject") {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Subject Name (e.g. Sanskrit)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    viewModel.addSubject(name)
                    name = ""
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("admin_add_subject_btn")
            ) { Text("Add Subject") }
        }
        AdminCardContainer("All Subjects (${state.subjects.size})") {
            state.subjects.forEach { subj ->
                AdminListRow(
                    title = subj.name,
                    subtitle = "BA Degree Subject",
                    onDelete = { viewModel.deleteSubject(subj.name) }
                )
            }
        }
    }
}

@Composable
fun AdminSyllabusTab(state: QurickUiState, viewModel: QurickViewModel) {
    val subjects = state.subjectNames.ifEmpty { listOf("History") }
    var subject by remember { mutableStateOf(subjects.first()) }
    var paper by remember { mutableStateOf("") }
    var credits by remember { mutableStateOf("4") }
    var unit by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var topics by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminCardContainer("Add Syllabus Unit") {
            SubjectDropdown("Subject", subjects, subject, { subject = it }, Modifier.fillMaxWidth())
            OutlinedTextField(paper, { paper = it }, label = { Text("Paper Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(unit, { unit = it }, label = { Text("Unit (e.g. Unit 4)") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(credits, { credits = it }, label = { Text("Credits") }, singleLine = true, modifier = Modifier.weight(0.6f))
            }
            OutlinedTextField(title, { title = it }, label = { Text("Unit Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(topics, { topics = it }, label = { Text("Key Topics") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    viewModel.addSyllabusUnit(subject, paper, credits.toIntOrNull() ?: 4, unit, title, topics)
                    title = ""; topics = ""; unit = ""
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) { Text("Add Syllabus Unit") }
        }
        AdminCardContainer("Uploaded Units (${state.syllabus.size})") {
            state.syllabus.forEach { sy ->
                AdminListRow(
                    title = "${sy.unit}: ${sy.title}",
                    subtitle = "${sy.subject} • ${sy.paperName} (${sy.credits} Cr)",
                    onDelete = { viewModel.deleteSyllabusUnit(sy.id) }
                )
            }
        }
    }
}

@Composable
fun AdminNotesTab(state: QurickUiState, viewModel: QurickViewModel) {
    val subjects = state.subjectNames.ifEmpty { listOf("History") }
    val courses = SeedData.COURSE_TYPES.filter { it != "All" }
    var subject by remember { mutableStateOf(subjects.first()) }
    var course by remember { mutableStateOf(courses.first()) }
    var unit by remember { mutableStateOf("Unit 1") }
    var titleAs by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var thumbRef by remember { mutableStateOf("") }
    var publishAt by remember { mutableLongStateOf(0L) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminCardContainer("Publish / Schedule Note") {
            SubjectDropdown("Subject", subjects, subject, { subject = it }, Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SubjectDropdown("Course", courses, course, { course = it }, Modifier.weight(1f))
                OutlinedTextField(unit, { unit = it }, label = { Text("Unit") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(titleAs, { titleAs = it }, label = { Text("Assamese / Main Title") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(titleEn, { titleEn = it }, label = { Text("English Subtitle") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Note Content (use ## for heading, **bold**)") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
            ImagePickRow(thumbRef, "note", "Pick Thumbnail Image", viewModel) { thumbRef = it }
            SchedulePickerRow(publishAt) { publishAt = it }
            Button(
                onClick = {
                    viewModel.addNote(subject, course, unit, titleAs, titleEn, content, thumbRef, publishAt)
                    if (titleAs.isNotBlank() && content.isNotBlank()) {
                        titleAs = ""; titleEn = ""; content = ""; thumbRef = ""; publishAt = 0L
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("admin_publish_note_btn")
            ) { Text("Publish Note") }
        }
        AdminCardContainer("All Notes (${state.notes.size})") {
            state.notes.forEach { n ->
                AdminListRow(
                    title = n.titleAs,
                    subtitle = "${n.subject} • ${n.courseType} • ${n.updated}",
                    publishAtEpochMs = n.publishAtEpochMs,
                    nowEpochMs = state.nowEpochMs,
                    onDelete = { viewModel.deleteNote(n.id) }
                )
            }
        }
    }
}

@Composable
fun AdminBannersTab(state: QurickUiState, viewModel: QurickViewModel) {
    val routes = listOf("notes", "qa", "qapdfs", "festivals", "notices", "syllabus")
    var titleEn by remember { mutableStateOf("") }
    var titleAs by remember { mutableStateOf("") }
    var sub by remember { mutableStateOf("") }
    var cta by remember { mutableStateOf("Explore") }
    var route by remember { mutableStateOf("notes") }
    var imgRef by remember { mutableStateOf("") }
    var publishAt by remember { mutableLongStateOf(0L) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminCardContainer("Add Hero Banner") {
            OutlinedTextField(titleEn, { titleEn = it }, label = { Text("Banner Title (English)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(titleAs, { titleAs = it }, label = { Text("Banner Title (Assamese)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(sub, { sub = it }, label = { Text("Subtitle") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(cta, { cta = it }, label = { Text("Button Label") }, singleLine = true, modifier = Modifier.weight(1f))
                SubjectDropdown("Open Screen", routes, route, { route = it }, Modifier.weight(1f))
            }
            ImagePickRow(imgRef, "banner", "Pick Banner Image", viewModel) { imgRef = it }
            SchedulePickerRow(publishAt) { publishAt = it }
            Button(
                onClick = {
                    viewModel.addBanner(titleEn, titleAs, sub, cta, route, imgRef, publishAt)
                    if (titleEn.isNotBlank()) {
                        titleEn = ""; titleAs = ""; sub = ""; imgRef = ""; publishAt = 0L
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) { Text("Publish Banner") }
        }
        AdminCardContainer("Banners (${state.banners.size})") {
            state.banners.forEach { b ->
                AdminListRow(
                    title = b.titleEn,
                    subtitle = "CTA: ${b.cta} → ${b.gotoRoute}",
                    publishAtEpochMs = b.publishAtEpochMs,
                    nowEpochMs = state.nowEpochMs,
                    onDelete = { viewModel.deleteBanner(b.id) }
                )
            }
        }
    }
}

@Composable
fun AdminNoticesTab(state: QurickUiState, viewModel: QurickViewModel) {
    val cats = SeedData.NOTICE_CATEGORIES.filter { it != "All" }
    var uni by remember { mutableStateOf("Gauhati University") }
    var category by remember { mutableStateOf(cats.first()) }
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var pinned by remember { mutableStateOf(true) }
    var publishAt by remember { mutableLongStateOf(0L) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminCardContainer("Publish / Schedule Notice") {
            OutlinedTextField(uni, { uni = it }, label = { Text("University") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            SubjectDropdown("Category", cats, category, { category = it }, Modifier.fillMaxWidth())
            OutlinedTextField(title, { title = it }, label = { Text("Notice Title") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(desc, { desc = it }, label = { Text("Details") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = pinned, onCheckedChange = { pinned = it })
                Text("Pin notice to top & bell badge", style = MaterialTheme.typography.bodyMedium)
            }
            SchedulePickerRow(publishAt) { publishAt = it }
            Button(
                onClick = {
                    viewModel.addNotice(uni, category, title, desc, pinned, publishAt)
                    if (title.isNotBlank()) { title = ""; desc = ""; publishAt = 0L }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) { Text("Publish Notice") }
        }
        AdminCardContainer("Notices (${state.notices.size})") {
            state.notices.forEach { nt ->
                AdminListRow(
                    title = nt.title,
                    subtitle = "${nt.uni} • ${nt.category} • ${nt.date}",
                    publishAtEpochMs = nt.publishAtEpochMs,
                    nowEpochMs = state.nowEpochMs,
                    onDelete = { viewModel.deleteNotice(nt.id) }
                )
            }
        }
    }
}

@Composable
fun AdminFestivalsTab(state: QurickUiState, viewModel: QurickViewModel) {
    val cats = SeedData.FESTIVAL_CATEGORIES.filter { it != "All" }
    var category by remember { mutableStateOf(cats.first()) }
    var title by remember { mutableStateOf("") }
    var college by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var imgRef by remember { mutableStateOf("") }
    var publishAt by remember { mutableLongStateOf(0L) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminCardContainer("Add College Festival") {
            SubjectDropdown("Category", cats, category, { category = it }, Modifier.fillMaxWidth())
            OutlinedTextField(title, { title = it }, label = { Text("Event Title") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(college, { college = it }, label = { Text("College / University") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(date, { date = it }, label = { Text("Date") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(time, { time = it }, label = { Text("Time") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(venue, { venue = it }, label = { Text("Venue") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            ImagePickRow(imgRef, "fest", "Pick Event Poster", viewModel) { imgRef = it }
            SchedulePickerRow(publishAt) { publishAt = it }
            Button(
                onClick = {
                    viewModel.addFestival(category, title, college, date, time, venue, desc, imgRef, publishAt)
                    if (title.isNotBlank()) {
                        title = ""; college = ""; date = ""; time = ""; venue = ""; desc = ""; imgRef = ""; publishAt = 0L
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) { Text("Publish Festival") }
        }
        AdminCardContainer("Festivals (${state.festivals.size})") {
            state.festivals.forEach { f ->
                AdminListRow(
                    title = f.title,
                    subtitle = "${f.college} • ${f.date}",
                    publishAtEpochMs = f.publishAtEpochMs,
                    nowEpochMs = state.nowEpochMs,
                    onDelete = { viewModel.deleteFestival(f.id) }
                )
            }
        }
    }
}

@Composable
fun AdminQaTab(state: QurickUiState, viewModel: QurickViewModel) {
    val subjects = state.subjectNames.ifEmpty { listOf("History") }
    val marksList = listOf("1", "2", "5", "10", "12")
    var subject by remember { mutableStateOf(subjects.first()) }
    var unit by remember { mutableStateOf("Unit 1") }
    var marks by remember { mutableStateOf("5") }
    var qAs by remember { mutableStateOf("") }
    var qEn by remember { mutableStateOf("") }
    var aAs by remember { mutableStateOf("") }
    var bulkText by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminCardContainer("Add Single Q&A") {
            SubjectDropdown("Subject", subjects, subject, { subject = it }, Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(unit, { unit = it }, label = { Text("Unit") }, singleLine = true, modifier = Modifier.weight(1f))
                SubjectDropdown("Marks", marksList, marks, { marks = it }, Modifier.weight(1f))
            }
            OutlinedTextField(qAs, { qAs = it }, label = { Text("Question (Assamese)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(qEn, { qEn = it }, label = { Text("Question (English)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(aAs, { aAs = it }, label = { Text("Answer") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    viewModel.addQa(subject, unit, marks.toIntOrNull() ?: 5, qAs, qEn, aAs)
                    if (qAs.isNotBlank() && aAs.isNotBlank()) { qAs = ""; qEn = ""; aAs = "" }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) { Text("Add Q&A") }
        }
        AdminCardContainer("Bulk Q&A Upload") {
            Text(
                text = "One entry per line: Question | English | Answer",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = bulkText,
                onValueChange = { bulkText = it },
                label = { Text("Paste Q&A lines") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = {
                    viewModel.bulkAddQas(subject, unit, marks.toIntOrNull() ?: 5, bulkText)
                    bulkText = ""
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) { Text("Bulk Upload Q&As") }
        }
        AdminCardContainer("Q&A Bank (${state.qas.size})") {
            state.qas.forEach { qa ->
                AdminListRow(
                    title = qa.qAs,
                    subtitle = "${qa.subject} • ${qa.marks} Marks • ${qa.unit}",
                    onDelete = { viewModel.deleteQa(qa.id) }
                )
            }
        }
    }
}

@Composable
fun AdminQaPdfsTab(state: QurickUiState, viewModel: QurickViewModel) {
    val scope = rememberCoroutineScope()
    val subjects = state.subjectNames.ifEmpty { listOf("History") }
    var subject by remember { mutableStateOf(subjects.first()) }
    var title by remember { mutableStateOf("") }
    var sizeLabel by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var localPath by remember { mutableStateOf("") }
    var publishAt by remember { mutableLongStateOf(0L) }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    viewModel.copyPickedPdf(uri)
                }.onSuccess { (path, autoTitle, autoSize) ->
                    localPath = path
                    if (title.isBlank()) title = autoTitle
                    sizeLabel = autoSize
                    viewModel.showToast("PDF attached ($autoSize)")
                }.onFailure {
                    viewModel.showToast("Failed to import PDF")
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminCardContainer("Upload Q&A PDF") {
            SubjectDropdown("Subject", subjects, subject, { subject = it }, Modifier.fillMaxWidth())
            OutlinedTextField(title, { title = it }, label = { Text("PDF Title") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(url, { url = it }, label = { Text("External PDF URL (optional if file picked)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedButton(
                onClick = { pdfLauncher.launch(arrayOf("application/pdf")) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Rounded.PictureAsPdf, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text(if (localPath.isNotBlank()) "PDF Ready ($sizeLabel)" else "Pick PDF from Device")
            }
            SchedulePickerRow(publishAt) { publishAt = it }
            Button(
                onClick = {
                    viewModel.addQaPdf(subject, title, sizeLabel, localPath, url, publishAt)
                    if (title.isNotBlank() && (localPath.isNotBlank() || url.isNotBlank())) {
                        title = ""; sizeLabel = ""; url = ""; localPath = ""; publishAt = 0L
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) { Text("Publish Q&A PDF") }
        }
        AdminCardContainer("Uploaded PDFs (${state.qaPdfs.size})") {
            state.qaPdfs.forEach { pdf ->
                AdminListRow(
                    title = pdf.title,
                    subtitle = "${pdf.subject} • ${pdf.sizeLabel}",
                    publishAtEpochMs = pdf.publishAtEpochMs,
                    nowEpochMs = state.nowEpochMs,
                    onDelete = { viewModel.deleteQaPdf(pdf.id) }
                )
            }
        }
    }
}

@Composable
fun AdminSecurityTab(state: QurickUiState, viewModel: QurickViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tokens = QurickThemeTokens.colors
    var newId by remember(state.prefs.adminId) { mutableStateOf(state.prefs.adminId) }
    var newPin by remember(state.prefs.adminPin) { mutableStateOf(state.prefs.adminPin) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminCardContainer("Update Admin Credentials") {
            OutlinedTextField(newId, { newId = it }, label = { Text("Admin ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(newPin, { newPin = it }, label = { Text("Admin PIN (4+ chars)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = { viewModel.updateAdminCredentials(newId, newPin) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) { Text("Save Credentials") }
        }
        AdminCardContainer("Backup & Reset") {
            OutlinedButton(
                onClick = {
                    scope.launch {
                        val json = viewModel.exportBackupJson()
                        shareJsonBackup(context, json)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Rounded.Download, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Export JSON Backup")
            }
            HorizontalDivider(color = tokens.cardBorder)
            Button(
                onClick = { viewModel.resetToDefaults() },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.roseFg,
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Rounded.RestartAlt, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Reset Portal to Defaults")
            }
        }
    }
}
