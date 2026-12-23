package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AdminTab
import com.example.ui.QurickUiState
import com.example.ui.QurickViewModel
import com.example.ui.components.FilterPillRow
import com.example.ui.theme.QurickThemeTokens

@Composable
fun AdminScreen(
    state: QurickUiState,
    viewModel: QurickViewModel
) {
    val tokens = QurickThemeTokens.colors
    if (!state.prefs.adminUnlocked) {
        var idInput by remember { mutableStateOf("") }
        var pinInput by remember { mutableStateOf("") }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, tokens.cardBorder),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = tokens.amberBg,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = tokens.amberFg,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Text(
                        text = "Admin Access",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Enter your Admin ID & PIN to manage subjects, notes, banners, notices, festivals, Q&As, and PDFs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = idInput,
                        onValueChange = { idInput = it },
                        label = { Text("Admin ID") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_id_input")
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it },
                        label = { Text("Admin PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_pin_input")
                    )
                    Button(
                        onClick = { viewModel.loginAdmin(idInput, pinInput) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("admin_login_button")
                    ) {
                        Text("Unlock Admin Panel", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        return
    }

    val tabKeys = remember { AdminTab.entries.map { it.key } }
    val tabLabels = remember { AdminTab.entries.associate { it.key to it.label } }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Admin CMS Panel",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Publish immediately or schedule posts",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = { viewModel.logoutAdmin() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.roseFg),
                        border = BorderStroke(1.dp, tokens.roseFg.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_lock_button")
                    ) {
                        Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Lock", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            item {
                FilterPillRow(
                    items = tabKeys,
                    selectedItem = state.adminTab.key,
                    onSelect = { key ->
                        AdminTab.entries.firstOrNull { it.key == key }?.let { viewModel.setAdminTab(it) }
                    },
                    labelFormatter = { tabLabels[it] ?: it }
                )
            }

            item {
                when (state.adminTab) {
                    AdminTab.SUBJECTS -> AdminSubjectsTab(state, viewModel)
                    AdminTab.SYLLABUS -> AdminSyllabusTab(state, viewModel)
                    AdminTab.NOTES -> AdminNotesTab(state, viewModel)
                    AdminTab.BANNERS -> AdminBannersTab(state, viewModel)
                    AdminTab.NOTICES -> AdminNoticesTab(state, viewModel)
                    AdminTab.FESTIVALS -> AdminFestivalsTab(state, viewModel)
                    AdminTab.QA -> AdminQaTab(state, viewModel)
                    AdminTab.QA_PDFS -> AdminQaPdfsTab(state, viewModel)
                    AdminTab.SECURITY -> AdminSecurityTab(state, viewModel)
                }
            }
        }
    }
}
