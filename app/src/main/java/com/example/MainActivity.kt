package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpCenter
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppRoute
import com.example.ui.QurickViewModel
import com.example.ui.components.FestivalDetailDialog
import com.example.ui.components.GlobalSearchPanel
import com.example.ui.components.NoteReaderModal
import com.example.ui.components.NoticeDetailDialog
import com.example.ui.components.PrivacyShieldOverlay
import com.example.ui.components.QurickDrawerContent
import com.example.ui.components.RoyalHeader
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.FaqsScreen
import com.example.ui.screens.FestivalsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.QaPdfsScreen
import com.example.ui.screens.QaScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SyllabusScreen
import com.example.ui.theme.QurickTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val viewModel: QurickViewModel = viewModel(factory = QurickViewModel.provideFactory(context))
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            // Dynamically apply/clear FLAG_SECURE based on Settings toggle
            LaunchedEffect(state.prefs.strictScreenshotLock) {
                if (state.prefs.strictScreenshotLock) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            // Show in-app privacy shield when app is paused / backgrounded
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_PAUSE -> viewModel.setAppBackgrounded(true)
                        Lifecycle.Event.ON_RESUME -> viewModel.setAppBackgrounded(false)
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            QurickTheme(darkTheme = state.prefs.darkMode) {
                QurickAppShell(viewModel = viewModel, state = state)
            }
        }
    }
}

@Composable
private fun QurickAppShell(
    viewModel: QurickViewModel,
    state: com.example.ui.QurickUiState
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(message = msg, duration = SnackbarDuration.Short)
            viewModel.clearToast()
        }
    }

    // Back navigation handling for drawer, search, and secondary routes
    BackHandler(
        enabled = drawerState.isOpen || state.searchQuery.isNotBlank() || state.route != AppRoute.HOME
    ) {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            state.searchQuery.isNotBlank() -> viewModel.updateSearchQuery("")
            state.route != AppRoute.HOME -> viewModel.navigate(AppRoute.HOME)
        }
    }

    val bottomNavItems = remember {
        listOf(
            Triple(AppRoute.HOME, "Home", Icons.Rounded.Home),
            Triple(AppRoute.NOTES, "Notes", Icons.AutoMirrored.Rounded.MenuBook),
            Triple(AppRoute.QA, "Q&A", Icons.AutoMirrored.Rounded.HelpCenter)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                QurickDrawerContent(
                    currentRoute = state.route,
                    onSelectRoute = { viewModel.navigate(it) },
                    onClose = { scope.launch { drawerState.close() } }
                )
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isExpanded = maxWidth >= 840.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (isExpanded) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            header = {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(Icons.Rounded.Menu, contentDescription = "Open menu")
                                }
                            },
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            bottomNavItems.forEach { (route, label, icon) ->
                                NavigationRailItem(
                                    selected = state.route == route,
                                    onClick = { viewModel.navigate(route) },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }

                    Scaffold(
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        topBar = {
                            RoyalHeader(
                                searchQuery = state.searchQuery,
                                onSearchChange = { viewModel.updateSearchQuery(it) },
                                unreadNoticeCount = state.pinnedNoticeCount,
                                onMenuClick = { scope.launch { drawerState.open() } },
                                onBrandClick = { viewModel.navigate(AppRoute.HOME) },
                                onBellClick = { viewModel.navigate(AppRoute.NOTICES) },
                                showExpandedNav = isExpanded,
                                currentRoute = state.route,
                                onNavigate = { viewModel.navigate(it) }
                            )
                        },
                        bottomBar = {
                            if (!isExpanded) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 6.dp,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    bottomNavItems.forEach { (route, label, icon) ->
                                        val selected = state.route == route && state.searchQuery.isBlank()
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.navigate(route) },
                                            icon = { Icon(icon, contentDescription = label) },
                                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                            ),
                                            modifier = Modifier.testTag("bottom_nav_${route.route}")
                                        )
                                    }
                                }
                            }
                        },
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    shape = RoundedCornerShape(14.dp),
                                    containerColor = MaterialTheme.colorScheme.onSurface,
                                    contentColor = MaterialTheme.colorScheme.surface
                                )
                            }
                        }
                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (state.searchQuery.isNotBlank()) {
                                GlobalSearchPanel(
                                    state = state,
                                    onReadNote = { viewModel.openReader(it) },
                                    onOpenNotice = { viewModel.openNotice(it) },
                                    onOpenFestival = { viewModel.openFestival(it) },
                                    onGoQa = { viewModel.navigate(AppRoute.QA) },
                                    onShowMessage = { viewModel.showToast(it) }
                                )
                            } else {
                                when (state.route) {
                                    AppRoute.HOME -> HomeScreen(
                                        state = state,
                                        onNavigate = { viewModel.navigate(it) },
                                        onNavigateKey = { viewModel.navigateByKey(it) },
                                        onReadNote = { viewModel.openReader(it) },
                                        onOpenNotice = { viewModel.openNotice(it) },
                                        onOpenFestival = { viewModel.openFestival(it) }
                                    )
                                    AppRoute.NOTES -> NotesScreen(
                                        state = state,
                                        onSelectCourse = { viewModel.setNoteFilterCourse(it) },
                                        onSelectSubject = { viewModel.setNoteFilterSubject(it) },
                                        onReadNote = { viewModel.openReader(it) },
                                        onToggleSaveNote = { viewModel.toggleSavedNote(it) }
                                    )
                                    AppRoute.QA -> QaScreen(
                                        state = state,
                                        onSelectSubject = { viewModel.setQaFilterSubject(it) },
                                        onSelectMarks = { viewModel.setQaFilterMarks(it) },
                                        onToggleRevised = { viewModel.toggleRevisedQa(it) }
                                    )
                                    AppRoute.SYLLABUS -> SyllabusScreen(
                                        state = state,
                                        onSelectSubject = { viewModel.setSyllabusFilterSubject(it) },
                                        onToggleUnit = { viewModel.toggleCompletedUnit(it) }
                                    )
                                    AppRoute.QA_PDFS -> QaPdfsScreen(
                                        state = state,
                                        onSelectSubject = { viewModel.setQaPdfFilterSubject(it) },
                                        onShowMessage = { viewModel.showToast(it) }
                                    )
                                    AppRoute.NOTICES -> NoticesScreen(
                                        state = state,
                                        onSelectCategory = { viewModel.setNoticeFilterCategory(it) },
                                        onOpenNotice = { viewModel.openNotice(it) }
                                    )
                                    AppRoute.FESTIVALS -> FestivalsScreen(
                                        state = state,
                                        onSelectCategory = { viewModel.setFestivalFilterCategory(it) },
                                        onOpenFestival = { viewModel.openFestival(it) },
                                        onToggleReminder = { viewModel.toggleFestivalReminder(it) }
                                    )
                                    AppRoute.CALENDAR -> CalendarScreen(
                                        state = state,
                                        onShowMessage = { viewModel.showToast(it) }
                                    )
                                    AppRoute.SAVED -> SavedScreen(
                                        state = state,
                                        onReadNote = { viewModel.openReader(it) },
                                        onToggleSaveNote = { viewModel.toggleSavedNote(it) },
                                        onOpenFestival = { id ->
                                            state.liveFestivals.firstOrNull { it.id == id }?.let {
                                                viewModel.openFestival(it)
                                            }
                                        }
                                    )
                                    AppRoute.FAQS -> FaqsScreen()
                                    AppRoute.SETTINGS -> SettingsScreen(
                                        state = state,
                                        onSetDarkMode = { viewModel.setDarkMode(it) },
                                        onSetLanguage = { viewModel.setAppLanguage(it) },
                                        onSetReaderFontSize = { viewModel.setReaderFontSize(it) },
                                        onSetNotifEnabled = { viewModel.setNotifEnabled(it) },
                                        onSetStrictScreenshotLock = { viewModel.setStrictScreenshotLock(it) }
                                    )
                                    AppRoute.ADMIN -> AdminScreen(
                                        state = state,
                                        viewModel = viewModel
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Full-screen Note Reader
        state.activeReaderNote?.let { note ->
            NoteReaderModal(
                note = note,
                fontSizeSp = state.prefs.readerFontSize,
                readerTheme = state.prefs.readerTheme,
                isSaved = state.prefs.savedNoteIds.contains(note.id),
                isCachedPdf = state.prefs.cachedPdfNoteIds.contains(note.id),
                onClose = { viewModel.closeReader() },
                onChangeFontSize = { viewModel.changeReaderFontSize(it) },
                onSetReaderTheme = { viewModel.setReaderTheme(it) },
                onToggleSave = { viewModel.toggleSavedNote(note.id) },
                onCachePdf = { viewModel.cacheNoteAsPdf(note.id) }
            )
        }

        // Notice Detail Dialog
        state.activeNotice?.let { notice ->
            NoticeDetailDialog(
                notice = notice,
                onDismiss = { viewModel.closeNotice() }
            )
        }

        // Festival Detail Dialog
        state.activeFestival?.let { festival ->
            FestivalDetailDialog(
                festival = festival,
                isReminded = state.prefs.reminderEventIds.contains(festival.id),
                onToggleReminder = { viewModel.toggleFestivalReminder(festival.id) },
                onDismiss = { viewModel.closeFestival() }
            )
        }

        // Lifecycle privacy shield overlay
        if (state.isAppBackgrounded) {
            PrivacyShieldOverlay()
        }
    }
}
