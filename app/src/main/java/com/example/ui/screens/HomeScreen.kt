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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpCenter
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.AppRoute
import com.example.data.BannerEntity
import com.example.data.FestivalEntity
import com.example.data.NoticeEntity
import com.example.ui.QurickUiState
import com.example.ui.components.BadgeTag
import com.example.ui.components.MarqueeTicker
import com.example.ui.components.NoteListCard
import com.example.ui.components.QurickImage
import com.example.ui.components.SectionHeader
import com.example.ui.components.containsAssamese
import com.example.ui.components.localizedTitle
import com.example.ui.theme.AmberLight
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.AssameseFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.QurickThemeTokens
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    state: QurickUiState,
    onNavigate: (AppRoute) -> Unit,
    onNavigateKey: (String) -> Unit,
    onReadNote: (String) -> Unit,
    onOpenNotice: (NoticeEntity) -> Unit,
    onOpenFestival: (FestivalEntity) -> Unit
) {
    val tokens = QurickThemeTokens.colors
    val liveBanners = state.liveBanners
    val liveNotices = state.liveNotices
    val liveFestivals = state.liveFestivals
    val liveNotes = state.liveNotes

    val greeting = when (state.prefs.appLang) {
        AppLanguage.ASSAMESE -> "নমস্কাৰ, ছাত্ৰ-ছাত্ৰী!"
        AppLanguage.ENGLISH -> "Welcome Back, Student!"
        AppLanguage.BILINGUAL -> "নমস্কাৰ, ছাত্ৰ-ছাত্ৰী!"
    }
    val greetingSub = when (state.prefs.appLang) {
        AppLanguage.ASSAMESE -> "অসমৰ BA ডিগ্ৰী নোটছ, প্ৰশ্নোত্তৰ আৰু উৎসৱ আপডেট।"
        AppLanguage.ENGLISH -> "Assam BA degree notes, solved Q&As & campus updates."
        AppLanguage.BILINGUAL -> "Assam BA Degree • Major, Minor, AEC, SEC, MDC & VAC"
    }

    val continueNotes = buildList {
        val last = liveNotes.firstOrNull { it.id == state.prefs.lastOpenedNoteId }
        if (last != null) add(last)
        liveNotes.forEach { if (size < 2 && it.id != last?.id) add(it) }
    }

    val tickerText = if (liveNotices.isNotEmpty()) {
        liveNotices.joinToString("   •   ") { "${it.title} (${it.date})" }
    } else {
        "No live notices right now. Check back soon!"
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Greeting Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = if (containsAssamese(greeting)) AssameseFontFamily else InterFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = greetingSub,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = if (containsAssamese(greetingSub)) AssameseFontFamily else InterFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Text(
                            text = "BA Portal",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Auto-sliding Banner Carousel
            if (liveBanners.isNotEmpty()) {
                item {
                    BannerCarousel(
                        banners = liveBanners,
                        appLang = state.prefs.appLang,
                        onBannerClick = { onNavigateKey(it.gotoRoute) }
                    )
                }
            }

            // Latest Notices Ticker
            item {
                MarqueeTicker(
                    text = tickerText,
                    onClick = { onNavigate(AppRoute.NOTICES) }
                )
            }

            // 2x2 Quick Study Hub
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickHubCard(
                            title = "Syllabus",
                            subtitle = "Unit Tracker",
                            icon = Icons.Rounded.Checklist,
                            iconBg = tokens.emeraldBg,
                            iconFg = tokens.emeraldFg,
                            onClick = { onNavigate(AppRoute.SYLLABUS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_hub_syllabus")
                        )
                        QuickHubCard(
                            title = "PDF for Q&A",
                            subtitle = "Exam PDFs",
                            icon = Icons.Rounded.PictureAsPdf,
                            iconBg = tokens.cyanBg,
                            iconFg = tokens.cyanFg,
                            onClick = { onNavigate(AppRoute.QA_PDFS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_hub_qapdfs")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickHubCard(
                            title = "Notes",
                            subtitle = "Read & Learn",
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            iconBg = MaterialTheme.colorScheme.primaryContainer,
                            iconFg = MaterialTheme.colorScheme.onPrimaryContainer,
                            onClick = { onNavigate(AppRoute.NOTES) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_hub_notes")
                        )
                        QuickHubCard(
                            title = "Q&A",
                            subtitle = "Important Qs",
                            icon = Icons.AutoMirrored.Rounded.HelpCenter,
                            iconBg = tokens.indigoBg,
                            iconFg = tokens.indigoFg,
                            onClick = { onNavigate(AppRoute.QA) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_hub_qa")
                        )
                    }
                }
            }

            // Continue Reading
            if (continueNotes.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "Continue Reading",
                            actionLabel = "All Notes →",
                            onAction = { onNavigate(AppRoute.NOTES) }
                        )
                        continueNotes.forEach { note ->
                            NoteListCard(
                                note = note,
                                appLang = state.prefs.appLang,
                                isSaved = state.prefs.savedNoteIds.contains(note.id),
                                onRead = { onReadNote(note.id) }
                            )
                        }
                    }
                }
            }

            // Compact Orange/Amber Highlight Cards: Festivals & Notices
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HighlightCompactCard(
                        title = "Festivals",
                        subtitle = "College Programs",
                        icon = Icons.Rounded.Celebration,
                        bg = tokens.orangeBg,
                        borderColor = tokens.orangeBorder,
                        accentFg = tokens.orangeFg,
                        onClick = { onNavigate(AppRoute.FESTIVALS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("compact_festivals_card")
                    )
                    HighlightCompactCard(
                        title = "Notices",
                        subtitle = "Exam Alerts",
                        icon = Icons.Rounded.Campaign,
                        bg = tokens.amberBg,
                        borderColor = AmberPrimary.copy(alpha = 0.45f),
                        accentFg = tokens.amberFg,
                        onClick = { onNavigate(AppRoute.NOTICES) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("compact_notices_card")
                    )
                }
            }

            // Priority Exam Notices
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Priority Exam Notices",
                        actionLabel = "See All →",
                        onAction = { onNavigate(AppRoute.NOTICES) }
                    )
                    liveNotices.take(3).forEach { notice ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenNotice(notice) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, tokens.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (notice.pinned) tokens.roseBg else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (notice.pinned) Icons.Rounded.PushPin else Icons.Rounded.Campaign,
                                            contentDescription = null,
                                            tint = if (notice.pinned) tokens.roseFg else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (notice.pinned) {
                                            BadgeTag("PINNED", tokens.roseBg, tokens.roseFg)
                                        }
                                        Text(
                                            text = "${notice.category} • ${notice.date}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = notice.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Upcoming College Festivals Carousel
            if (liveFestivals.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "Upcoming College Festivals",
                            actionLabel = "View All →",
                            actionColor = tokens.orangeFg,
                            onAction = { onNavigate(AppRoute.FESTIVALS) }
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(liveFestivals, key = { it.id }) { fest ->
                                FestivalHomeCard(
                                    festival = fest,
                                    onClick = { onOpenFestival(fest) }
                                )
                            }
                        }
                    }
                }
            }

            // Recent Uploaded Notes
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Recent Uploaded Notes",
                        actionLabel = "Browse →",
                        onAction = { onNavigate(AppRoute.NOTES) }
                    )
                    liveNotes.take(4).forEach { note ->
                        NoteListCard(
                            note = note,
                            appLang = state.prefs.appLang,
                            isSaved = state.prefs.savedNoteIds.contains(note.id),
                            onRead = { onReadNote(note.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerCarousel(
    banners: List<BannerEntity>,
    appLang: AppLanguage,
    onBannerClick: (BannerEntity) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(banners.size) {
        if (banners.size > 1) {
            while (true) {
                delay(4500L)
                val next = (pagerState.currentPage + 1) % banners.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(22.dp))
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val banner = banners[page]
            val title = localizedTitle(appLang, banner.titleAs, banner.titleEn)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onBannerClick(banner) }
            ) {
                QurickImage(
                    imgRef = banner.imgRef,
                    contentDescription = banner.titleEn,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xE60F172A),
                                    Color(0xB3142864),
                                    Color(0x4D1E3B8B)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = if (containsAssamese(title)) AssameseFontFamily else InterFontFamily,
                            fontSize = 18.sp,
                            lineHeight = 24.sp
                        ),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (banner.sub.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = banner.sub,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onBannerClick(banner) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberLight,
                            contentColor = Color(0xFF0F172A)
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = "${banner.cta} →",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)
                        )
                    }
                }
            }
        }

        if (banners.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(banners.size) { index ->
                    val active = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (active) 20.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (active) AmberLight else Color.White.copy(alpha = 0.5f))
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickHubCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    iconFg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = QurickThemeTokens.colors
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, tokens.cardBorder),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = iconBg,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconFg,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HighlightCompactCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    bg: Color,
    borderColor: Color,
    accentFg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentFg,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = accentFg
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FestivalHomeCard(
    festival: FestivalEntity,
    onClick: () -> Unit
) {
    val tokens = QurickThemeTokens.colors
    Surface(
        modifier = Modifier
            .width(248.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, tokens.cardBorder),
        shadowElevation = 2.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
            ) {
                QurickImage(
                    imgRef = festival.imgRef,
                    contentDescription = festival.title,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = tokens.orangeFg,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = festival.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = festival.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = festival.college,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = tokens.orangeFg,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${festival.date} • ${festival.time}",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.orangeFg,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
