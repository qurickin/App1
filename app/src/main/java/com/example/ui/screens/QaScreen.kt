package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QaEntity
import com.example.ui.QurickUiState
import com.example.ui.components.BadgeTag
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterPillRow
import com.example.ui.components.SubjectDropdown
import com.example.ui.components.containsAssamese
import com.example.ui.theme.AssameseFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.QurickThemeTokens

private val MARKS_FILTERS = listOf("All", "1", "2", "5", "10", "12")

@Composable
fun QaScreen(
    state: QurickUiState,
    onSelectSubject: (String) -> Unit,
    onSelectMarks: (String) -> Unit,
    onToggleRevised: (String) -> Unit
) {
    val tokens = QurickThemeTokens.colors
    var expandedId by remember { mutableStateOf<String?>(null) }
    val subjectOptions = remember(state.subjectNames) {
        listOf("All") + state.subjectNames
    }
    val filteredQas = remember(state.qas, state.qaFilterSubject, state.qaFilterMarks) {
        state.qas.filter { qa ->
            (state.qaFilterSubject == "All" || qa.subject == state.qaFilterSubject) &&
                (state.qaFilterMarks == "All" || qa.marks.toString() == state.qaFilterMarks)
        }
    }
    val revisedCount = filteredQas.count { state.prefs.revisedQaIds.contains(it.id) }
    val progress = if (filteredQas.isEmpty()) 0f else revisedCount.toFloat() / filteredQas.size.toFloat()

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
                        text = "Q&A Bank",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    SubjectDropdown(
                        label = "Filter by Subject",
                        options = subjectOptions,
                        selectedOption = state.qaFilterSubject,
                        onSelect = onSelectSubject,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FilterPillRow(
                        items = MARKS_FILTERS,
                        selectedItem = state.qaFilterMarks,
                        onSelect = onSelectMarks,
                        labelFormatter = { if (it == "All") "All Marks" else "$it Marks" }
                    )

                    // Revision Progress Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Revision Progress",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$revisedCount / ${filteredQas.size} revised",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }

            if (filteredQas.isEmpty()) {
                item {
                    EmptyStateCard("No Q&As match your filter.")
                }
            } else {
                items(filteredQas, key = { it.id }) { qa ->
                    QaAccordionCard(
                        qa = qa,
                        isExpanded = expandedId == qa.id,
                        isRevised = state.prefs.revisedQaIds.contains(qa.id),
                        onToggleExpand = {
                            expandedId = if (expandedId == qa.id) null else qa.id
                        },
                        onToggleRevised = { onToggleRevised(qa.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QaAccordionCard(
    qa: QaEntity,
    isExpanded: Boolean,
    isRevised: Boolean,
    onToggleExpand: () -> Unit,
    onToggleRevised: () -> Unit
) {
    val tokens = QurickThemeTokens.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else tokens.cardBorder
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(14.dp)
                    .testTag("qa_item_${qa.id}"),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BadgeTag("${qa.marks} Marks", tokens.indigoBg, tokens.indigoFg)
                        BadgeTag(qa.subject, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                        if (qa.repeated) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = tokens.amberBg
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = tokens.amberFg,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text("High Prob", style = MaterialTheme.typography.labelSmall, color = tokens.amberFg)
                                }
                            }
                        }
                        if (isRevised) {
                            BadgeTag("Revised", tokens.emeraldBg, tokens.emeraldFg)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = qa.qAs,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = if (containsAssamese(qa.qAs)) AssameseFontFamily else InterFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (qa.qEn.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = qa.qEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse answer" else "Expand answer",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "ANSWER",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = qa.aAs,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = if (containsAssamese(qa.aAs)) AssameseFontFamily else InterFontFamily,
                                    lineHeight = 22.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Button(
                        onClick = onToggleRevised,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRevised) tokens.emeraldBg else MaterialTheme.colorScheme.primary,
                            contentColor = if (isRevised) tokens.emeraldFg else Color.White
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("qa_revise_button_${qa.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = if (isRevised) "Revised" else "Mark as Revised",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
