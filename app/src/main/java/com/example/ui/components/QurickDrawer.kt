package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Festival
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppRoute
import com.example.ui.theme.QurickThemeTokens
import com.example.ui.theme.RoyalGradientBrush

private data class DrawerEntry(
    val route: AppRoute,
    val label: String,
    val icon: ImageVector,
    val isAccent: Boolean = false
)

private val mainDrawerEntries = listOf(
    DrawerEntry(AppRoute.HOME, "Home", Icons.Rounded.Home),
    DrawerEntry(AppRoute.SYLLABUS, "Syllabus Tracker", Icons.Rounded.Checklist),
    DrawerEntry(AppRoute.NOTICES, "Notices & Alerts", Icons.Rounded.Notifications),
    DrawerEntry(AppRoute.FESTIVALS, "Festivals", Icons.Rounded.Festival),
    DrawerEntry(AppRoute.CALENDAR, "Calendar", Icons.Rounded.CalendarMonth),
    DrawerEntry(AppRoute.QA_PDFS, "PDF for Q&A", Icons.Rounded.PictureAsPdf),
    DrawerEntry(AppRoute.FAQS, "FAQs", Icons.AutoMirrored.Rounded.HelpOutline),
    DrawerEntry(AppRoute.SAVED, "Saved / Offline", Icons.Rounded.Bookmark),
    DrawerEntry(AppRoute.SETTINGS, "App Settings", Icons.Rounded.Settings)
)

@Composable
fun QurickDrawerContent(
    currentRoute: AppRoute,
    onSelectRoute: (AppRoute) -> Unit,
    onClose: () -> Unit
) {
    val tokens = QurickThemeTokens.colors
    ModalDrawerSheet(
        modifier = Modifier.width(300.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalGradientBrush)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Qurick",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            text = "Assam BA Study Portal",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .testTag("close_drawer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close menu",
                            tint = Color.White
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                mainDrawerEntries.forEach { entry ->
                    DrawerMenuItemRow(
                        entry = entry,
                        selected = currentRoute == entry.route,
                        onClick = {
                            onSelectRoute(entry.route)
                            onClose()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = tokens.cardBorder)
                Spacer(modifier = Modifier.height(6.dp))

                DrawerMenuItemRow(
                    entry = DrawerEntry(AppRoute.ADMIN, "Admin Panel", Icons.Rounded.Shield, isAccent = true),
                    selected = currentRoute == AppRoute.ADMIN,
                    onClick = {
                        onSelectRoute(AppRoute.ADMIN)
                        onClose()
                    }
                )
            }
        }
    }
}

@Composable
private fun DrawerMenuItemRow(
    entry: DrawerEntry,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tokens = QurickThemeTokens.colors
    val bg = when {
        selected -> MaterialTheme.colorScheme.primaryContainer
        entry.isAccent -> tokens.amberBg.copy(alpha = 0.55f)
        else -> Color.Transparent
    }
    val fg = when {
        selected -> MaterialTheme.colorScheme.onPrimaryContainer
        entry.isAccent -> tokens.amberFg
        else -> MaterialTheme.colorScheme.onSurface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp)
            .testTag("drawer_item_${entry.route.route}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = entry.icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = entry.label,
            style = MaterialTheme.typography.titleSmall,
            color = fg
        )
    }
}
