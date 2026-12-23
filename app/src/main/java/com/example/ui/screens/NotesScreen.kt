package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.SeedData
import com.example.ui.QurickUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterPillRow
import com.example.ui.components.NoteListCard
import com.example.ui.components.SubjectDropdown

@Composable
fun NotesScreen(
    state: QurickUiState,
    onSelectCourse: (String) -> Unit,
    onSelectSubject: (String) -> Unit,
    onReadNote: (String) -> Unit,
    onToggleSaveNote: (String) -> Unit
) {
    val subjectOptions = remember(state.subjectNames) {
        listOf("All") + state.subjectNames
    }
    val filteredNotes = remember(state.liveNotes, state.noteFilterCourse, state.noteFilterSubject) {
        state.liveNotes.filter { note ->
            (state.noteFilterCourse == "All" || note.courseType == state.noteFilterCourse) &&
                (state.noteFilterSubject == "All" || note.subject == state.noteFilterSubject)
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
                        text = "Study Notes",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    SubjectDropdown(
                        label = "Filter by Subject",
                        options = subjectOptions,
                        selectedOption = state.noteFilterSubject,
                        onSelect = onSelectSubject,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FilterPillRow(
                        items = SeedData.COURSE_TYPES,
                        selectedItem = state.noteFilterCourse,
                        onSelect = onSelectCourse
                    )
                }
            }

            if (filteredNotes.isEmpty()) {
                item {
                    EmptyStateCard("No notes found for this filter.")
                }
            } else {
                items(filteredNotes, key = { it.id }) { note ->
                    NoteListCard(
                        note = note,
                        appLang = state.prefs.appLang,
                        isSaved = state.prefs.savedNoteIds.contains(note.id),
                        onRead = { onReadNote(note.id) },
                        onToggleSave = { onToggleSaveNote(note.id) }
                    )
                }
            }
        }
    }
}
