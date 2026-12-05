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
import androidx.compose.material.icons.rounded.Schedule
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
import church.rlcf.versewallpaper.ui.ListsScreen
import church.rlcf.versewallpaper.ui.MainViewModel
import church.rlcf.versewallpaper.ui.ScheduleScreen
import church.rlcf.versewallpaper.ui.StudioScreen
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
                SelahApp(viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSystemState()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelahApp(viewModel: MainViewModel) {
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
                title = { Text("Selah") },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                    label = { Text("Studio") },
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.CollectionsBookmark, contentDescription = null) },
                    label = { Text("Lists") },
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.Schedule, contentDescription = null) },
                    label = { Text("Schedule") },
                )
            }
        },
    ) { innerPadding ->
        when (selectedTab) {
            0 -> StudioScreen(
                uiState = uiState,
                onPreviewModeChange = viewModel::setPreviewMode,
                onStyleChange = viewModel::updateStyle,
                onSelectBackdrop = viewModel::selectBackdrop,
                onLoadThumbnail = viewModel::loadBackdropThumbnail,
                onImportCustomPhoto = viewModel::importCustomWallpaper,
                onDeleteCustomBackdrop = viewModel::deleteCustomWallpaper,
                onResetPin = viewModel::clearPinnedVerse,
                onApplyOutput = viewModel::applyCurrentOutput,
                modifier = Modifier.padding(innerPadding),
            )
            1 -> ListsScreen(
                uiState = uiState,
                onSelectList = viewModel::selectList,
                onSelectVerse = { verse ->
                    viewModel.selectAndPinVerse(verse)
                    selectedTab = 0
                },
                onCreateCustomList = viewModel::createCustomList,
                onImportDelimitedUri = viewModel::importDelimitedUri,
                onDeleteCustomList = viewModel::deleteCustomList,
                onAddCustomVerse = viewModel::addCustomVerse,
                onDeleteCustomVerse = viewModel::deleteCustomVerse,
                sampleCsvProvider = viewModel::sampleCsvContent,
                modifier = Modifier.padding(innerPadding),
            )
            else -> ScheduleScreen(
                uiState = uiState,
                onOutputModeSelected = viewModel::setOutputMode,
                onTargetSelected = viewModel::selectTarget,
                onToggleAutoSwitch = viewModel::toggleAutoSwitch,
                onPinWidget = viewModel::pinWidgetToHomeScreen,
                onDownloadPack = viewModel::downloadPack,
                onDeletePack = viewModel::deletePack,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
