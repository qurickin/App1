package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.QurickUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SubjectDropdown
import com.example.ui.theme.AmberLight
import com.example.ui.theme.QurickThemeTokens
import com.example.ui.theme.RoyalGradientBrush

@Composable
fun SyllabusScreen(
    state: QurickUiState,
    onSelectSubject: (String) -> Unit,
    onToggleUnit: (String) -> Unit
) {
    val tokens = QurickThemeTokens.colors
    val units = remember(state.syllabus, state.syllabusFilterSubject) {
        state.syllabus.filter { it.subject == state.syllabusFilterSubject }
    }
    val completedCount = units.count { state.prefs.completedUnitIds.contains(it.id) }
    val percent = if (units.isEmpty()) 0 else (completedCount * 100) / units.size
    val progress = if (units.isEmpty()) 0f else completedCount.toFloat() / units.size.toFloat()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Syllabus Tracker",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (state.subjectNames.isNotEmpty()) {
                        SubjectDropdown(
                            label = "Select Subject",
                            options = state.subjectNames,
                            selectedOption = state.syllabusFilterSubject,
                            onSelect = onSelectSubject,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Royal summary card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(RoyalGradientBrush)
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = "${state.syllabusFilterSubject} Completion",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "$completedCount of ${units.size} units completed",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                }
                                Text(
                                    text = "$percent%",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = AmberLight
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp)
                                    .clip(CircleShape),
                                color = AmberLight,
                                trackColor = Color.White.copy(alpha = 0.22f)
                            )
                        }
                    }
                }
            }

            if (units.isEmpty()) {
                item {
                    EmptyStateCard("No syllabus units uploaded for ${state.syllabusFilterSubject} yet.")
                }
            } else {
                items(units, key = { it.id }) { unit ->
                    val checked = state.prefs.completedUnitIds.contains(unit.id)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onToggleUnit(unit.id) }
                            .testTag("syllabus_unit_${unit.id}"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (checked) tokens.emeraldBorder else tokens.cardBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { onToggleUnit(unit.id) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = tokens.emeraldFg,
                                    checkmarkColor = Color.White
                                )
                            )
                            Column(modifier = Modifier.weight(1f).padding(top = 6.dp, end = 6.dp)) {
                                Text(
                                    text = "${unit.unit} • ${unit.paperName} (${unit.credits} Cr)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = unit.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontSize = 14.sp,
                                        textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                                    ),
                                    color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                                if (unit.topics.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = unit.topics,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
