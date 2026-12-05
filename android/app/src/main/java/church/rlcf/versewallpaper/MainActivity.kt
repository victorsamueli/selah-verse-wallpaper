package church.rlcf.versewallpaper

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import church.rlcf.versewallpaper.ui.LibraryScreen
import church.rlcf.versewallpaper.ui.MainViewModel
import church.rlcf.versewallpaper.ui.TodayScreen
import church.rlcf.versewallpaper.ui.theme.CosmosVerseTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            CosmosVerseTheme {
                RlcfWallpaperApp(viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissionsState()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RlcfWallpaperApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("RLCF Verse Wallpaper") },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                    label = { Text("Today") },
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.CollectionsBookmark, contentDescription = null) },
                    label = { Text("Plans & Library") },
                )
            }
        },
    ) { innerPadding ->
        if (selectedTab == 0) {
            TodayScreen(
                uiState = uiState,
                onTargetSelected = viewModel::selectTarget,
                onApplyNow = viewModel::applyCurrentPreviewWallpaper,
                onToggleAutoSwitch = viewModel::toggleAutoSwitch,
                onResetToCurrentWeek = viewModel::resetToCurrentWeek,
                onNavigateToLibrary = { selectedTab = 1 },
                onDownloadActivePlan = {
                    uiState.activePlan?.let(viewModel::downloadPlan)
                },
                modifier = Modifier.padding(innerPadding),
            )
        } else {
            LibraryScreen(
                uiState = uiState,
                onSelectPlan = viewModel::selectPlan,
                onDownloadPlan = viewModel::downloadPlan,
                onDeletePlan = viewModel::deletePlanPackage,
                onScrimChanged = viewModel::updateScrimOpacity,
                onFontScaleChanged = viewModel::updateFontScale,
                onSelectVerse = { verse ->
                    viewModel.previewVerse(verse)
                    selectedTab = 0
                },
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
