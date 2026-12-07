package church.rlcf.versewallpaper

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import church.rlcf.versewallpaper.ui.DatabaseScreen
import church.rlcf.versewallpaper.ui.GuidedTourDialog
import church.rlcf.versewallpaper.ui.HomeScreen
import church.rlcf.versewallpaper.ui.MainUiState
import church.rlcf.versewallpaper.ui.MainViewModel
import church.rlcf.versewallpaper.ui.QuickSaveVerseDialog
import church.rlcf.versewallpaper.ui.ScheduleScreen
import church.rlcf.versewallpaper.ui.SettingsBottomSheet
import church.rlcf.versewallpaper.ui.StudioPreviewMode
import church.rlcf.versewallpaper.ui.StudioScreen
import church.rlcf.versewallpaper.ui.theme.CosmosVerseTheme
import church.rlcf.versewallpaper.ui.theme.isAppDarkTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleShareIntent(intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            val uiState by viewModel.uiState.collectAsState()
            val isDark = isAppDarkTheme(uiState.prefs.themeAppearance)
            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                )
            }
            CosmosVerseTheme(
                appearance = uiState.prefs.themeAppearance,
                accent = uiState.prefs.themeAccent,
            ) {
                SelahApp(viewModel, uiState)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShareIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSystemState()
    }

    private fun handleShareIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true) {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            viewModel.handleIncomingSharedText(sharedText)
            intent.action = null
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelahApp(
    viewModel: MainViewModel,
    uiState: MainUiState,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(onClick = viewModel::openGuidedTour) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = "Guided Tour",
                        )
                    }
                },
                title = { Text("Selah", fontWeight = FontWeight.SemiBold) },
                actions = {
                    IconButton(onClick = { showSettingsSheet = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Schedule & Settings",
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                    label = { Text("Home") },
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                    label = { Text("Studio") },
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null) },
                    label = { Text("Database") },
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Rounded.Schedule, contentDescription = null) },
                    label = { Text("Schedule") },
                )
            }
        },
    ) { innerPadding ->
        when (selectedTab) {
            0 -> HomeScreen(
                uiState = uiState,
                onToggleWallpaper = viewModel::toggleWallpaperOutput,
                onToggleWidget = viewModel::toggleWidgetOutput,
                onTargetSelected = viewModel::selectTarget,
                onOpenStudioWallpaper = {
                    viewModel.setPreviewMode(StudioPreviewMode.WALLPAPER)
                    selectedTab = 1
                },
                onOpenStudioWidget = {
                    viewModel.setPreviewMode(StudioPreviewMode.WIDGET)
                    selectedTab = 1
                },
                modifier = Modifier.padding(innerPadding),
            )
            1 -> StudioScreen(
                uiState = uiState,
                onPreviewModeChange = viewModel::setPreviewMode,
                onStyleChange = viewModel::updateStyle,
                onSelectBackdrop = viewModel::selectBackdrop,
                onLoadThumbnail = viewModel::loadBackdropThumbnail,
                onImportCustomPhoto = viewModel::importCustomWallpaper,
                onDeleteCustomBackdrop = viewModel::deleteCustomWallpaper,
                onDownloadFont = viewModel::downloadFont,
                onDeleteFont = viewModel::deleteFont,
                onResetPin = viewModel::clearPinnedVerse,
                onApplyOutput = viewModel::applyCurrentOutput,
                modifier = Modifier.padding(innerPadding),
            )
            2 -> DatabaseScreen(
                uiState = uiState,
                onSelectList = viewModel::selectList,
                onAddCuratedList = viewModel::addCuratedList,
                onRemoveCuratedList = viewModel::removeCuratedList,
                onSelectVerse = { verse ->
                    viewModel.selectAndPinVerse(verse)
                    selectedTab = 0
                },
                onCreateCustomDatabase = viewModel::createCustomList,
                onImportDelimitedUri = viewModel::importDelimitedUri,
                onDeleteCustomDatabase = viewModel::deleteCustomList,
                onDeleteCustomVerse = viewModel::deleteCustomVerse,
                onOpenQuickSave = viewModel::openQuickSave,
                sampleCsvProvider = viewModel::sampleCsvContent,
                modifier = Modifier.padding(innerPadding),
            )
            else -> ScheduleScreen(
                uiState = uiState,
                onToggleAutoSwitch = viewModel::toggleAutoSwitch,
                onUpdateScheduleConfig = viewModel::updateScheduleConfig,
                onApplyNow = viewModel::applyCurrentOutput,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }

    if (uiState.showGuidedTour) {
        GuidedTourDialog(onDismiss = viewModel::dismissGuidedTour)
    }

    if (showSettingsSheet) {
        SettingsBottomSheet(
            uiState = uiState,
            onDismiss = { showSettingsSheet = false },
            onSelectAppearance = viewModel::selectThemeAppearance,
            onSelectAccent = viewModel::selectThemeAccent,
            onMessage = viewModel::emitMessage,
        )
    }

    uiState.pendingQuickSave?.let { quick ->
        QuickSaveVerseDialog(
            initialRawText = quick.rawText,
            customDatabases = uiState.customDatabases,
            activeCustomDbId = uiState.activeList?.takeIf { it.isCustom }?.id,
            showPasteBox = quick.showPasteBox,
            onDismiss = viewModel::dismissQuickSave,
            onSave = viewModel::saveQuickVerse,
        )
    }
}
