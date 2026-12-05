package church.rlcf.versewallpaper.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import church.rlcf.versewallpaper.data.BackdropItem
import church.rlcf.versewallpaper.data.DelimitedVerseParser
import church.rlcf.versewallpaper.data.DownloadState
import church.rlcf.versewallpaper.data.OutputMode
import church.rlcf.versewallpaper.data.PlanData
import church.rlcf.versewallpaper.data.PlanId
import church.rlcf.versewallpaper.data.PlanPackageManager
import church.rlcf.versewallpaper.data.StudioStyle
import church.rlcf.versewallpaper.data.UserPreferences
import church.rlcf.versewallpaper.data.UserPrefsState
import church.rlcf.versewallpaper.data.VerseItem
import church.rlcf.versewallpaper.data.VerseRepository
import church.rlcf.versewallpaper.data.WallpaperCatalog
import church.rlcf.versewallpaper.data.WallpaperTarget
import church.rlcf.versewallpaper.scheduler.SundayMidnightScheduler
import church.rlcf.versewallpaper.wallpaper.VerseWallpaperRenderer
import church.rlcf.versewallpaper.wallpaper.WallpaperApplier
import church.rlcf.versewallpaper.widget.SelahWidgetProvider
import church.rlcf.versewallpaper.widget.VerseWidgetRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

enum class StudioPreviewMode(val label: String) {
    WALLPAPER("Wallpaper"),
    WIDGET("Widget"),
}

data class PackStatusUi(
    val plan: PlanData,
    val isDownloaded: Boolean,
    val downloadedMb: String,
)

data class MainUiState(
    val prefs: UserPrefsState = UserPrefsState(),
    val allLists: List<PlanData> = emptyList(),
    val activeList: PlanData? = null,
    val activeVerse: VerseItem? = null,
    val isPinnedVerse: Boolean = false,
    val backdrops: List<BackdropItem> = emptyList(),
    val previewMode: StudioPreviewMode = StudioPreviewMode.WALLPAPER,
    val wallpaperPreviewBitmap: Bitmap? = null,
    val widgetPreviewBitmap: Bitmap? = null,
    val isApplying: Boolean = false,
    val packStatuses: List<PackStatusUi> = emptyList(),
    val downloadStates: Map<PlanId, DownloadState> = emptyMap(),
    val nextSundayFormatted: String = "",
    val canScheduleExactAlarms: Boolean = true,
    val hasPlacedWidgets: Boolean = false,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = VerseRepository(application)
    private val prefs = UserPreferences(application)
    private val catalog = WallpaperCatalog(application)
    private val packageManager = PlanPackageManager(application)
    private val wallpaperRenderer = VerseWallpaperRenderer(application, catalog)
    private val applier = WallpaperApplier(application)

    private val _previewMode = MutableStateFlow(StudioPreviewMode.WALLPAPER)
    private val _downloadStates = MutableStateFlow<Map<PlanId, DownloadState>>(emptyMap())
    private val _refreshTick = MutableStateFlow(0)
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var previewRenderJob: Job? = null

    init {
        viewModelScope.launch {
            combine(
                prefs.stateFlow,
                _previewMode,
                _downloadStates,
                _refreshTick,
            ) { prefState, previewMode, downloads, _ ->
                val lists = withContext(Dispatchers.IO) { repo.loadAllLists() }
                val activeList = lists.firstOrNull { it.id == prefState.selectedListId } ?: lists.first()
                val activeVerse = repo.getActiveVerse(activeList.id, prefState.pinnedVerseId, LocalDate.now())
                val backdrops = withContext(Dispatchers.IO) { catalog.allBackdrops() }
                val builtIn = lists.filterNot { it.isCustom }
                val packStatuses = builtIn.map { plan ->
                    val id = PlanId.fromSlug(plan.id)
                    val downloaded = packageManager.isPlanDownloaded(plan)
                    val bytes = packageManager.downloadedBytes(id)
                    PackStatusUi(
                        plan = plan,
                        isDownloaded = downloaded,
                        downloadedMb = String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f)),
                    )
                }
                val nextSunday = SundayMidnightScheduler.nextSundayMidnight()
                    .format(DateTimeFormatter.ofPattern("EEE, MMM d 'at' h:mm a", Locale.ENGLISH))

                MainUiState(
                    prefs = prefState,
                    allLists = lists,
                    activeList = activeList,
                    activeVerse = activeVerse,
                    isPinnedVerse = !prefState.pinnedVerseId.isNullOrBlank(),
                    backdrops = backdrops,
                    previewMode = previewMode,
                    wallpaperPreviewBitmap = _uiState.value.wallpaperPreviewBitmap,
                    widgetPreviewBitmap = _uiState.value.widgetPreviewBitmap,
                    isApplying = _uiState.value.isApplying,
                    packStatuses = packStatuses,
                    downloadStates = downloads,
                    nextSundayFormatted = nextSunday,
                    canScheduleExactAlarms = SundayMidnightScheduler.canScheduleExactAlarms(application),
                    hasPlacedWidgets = SelahWidgetProvider.hasPlacedWidgets(application),
                )
            }.collect { next ->
                _uiState.value = next
                if (next.prefs.autoSwitchEnabled) {
                    SundayMidnightScheduler.scheduleNext(application)
                }
                next.activeVerse?.let { verse ->
                    renderPreviews(next.prefs.selectedBackdropId, verse, next.prefs.style)
                }
            }
        }
    }

    private fun renderPreviews(backdropId: String, verse: VerseItem, style: StudioStyle) {
        previewRenderJob?.cancel()
        previewRenderJob = viewModelScope.launch {
            val (wallBmp, widgetBmp) = withContext(Dispatchers.Default) {
                val wall = wallpaperRenderer.renderForDevice(
                    backdropId = backdropId,
                    verse = verse,
                    style = style,
                    targetWidth = 720,
                    targetHeight = 1280,
                )
                val wid = VerseWidgetRenderer.renderWidgetBitmap(
                    verse = verse,
                    style = style,
                    widthPx = 880,
                    heightPx = 480,
                )
                wall to wid
            }
            _uiState.update { it.copy(wallpaperPreviewBitmap = wallBmp, widgetPreviewBitmap = widgetBmp) }
        }
    }

    fun setPreviewMode(mode: StudioPreviewMode) {
        _previewMode.value = mode
    }

    fun updateStyle(transform: (StudioStyle) -> StudioStyle) {
        viewModelScope.launch { prefs.updateStyle(transform) }
    }

    fun selectBackdrop(backdropId: String) {
        viewModelScope.launch { prefs.setSelectedBackdrop(backdropId) }
    }

    fun loadBackdropThumbnail(item: BackdropItem): Bitmap? = catalog.loadBitmap(item, maxDim = 240)

    fun importCustomWallpaper(uri: Uri) {
        viewModelScope.launch {
            val imported = catalog.importCustomWallpaper(uri)
            if (imported != null) {
                prefs.setSelectedBackdrop(imported.id)
                _refreshTick.update { it + 1 }
                _messages.tryEmit("Added custom wallpaper")
            } else {
                _messages.tryEmit("Could not read selected image")
            }
        }
    }

    fun deleteCustomWallpaper(backdropId: String) {
        viewModelScope.launch {
            catalog.deleteCustomWallpaper(backdropId)
            if (_uiState.value.prefs.selectedBackdropId == backdropId) {
                prefs.setSelectedBackdrop(WallpaperCatalog.DEFAULT_BACKDROP_ID)
            }
            _refreshTick.update { it + 1 }
            _messages.tryEmit("Removed custom wallpaper")
        }
    }

    fun selectList(listId: String) {
        viewModelScope.launch {
            prefs.setSelectedList(listId, clearPin = true)
            if (_uiState.value.prefs.outputMode != OutputMode.WALLPAPER_ONLY) {
                SelahWidgetProvider.updateAllWidgets(getApplication())
            }
        }
    }

    fun selectAndPinVerse(verse: VerseItem) {
        viewModelScope.launch {
            prefs.setPinnedVerse(verse.id)
            if (_uiState.value.prefs.outputMode != OutputMode.WALLPAPER_ONLY) {
                SelahWidgetProvider.updateAllWidgets(getApplication())
            }
        }
    }

    fun clearPinnedVerse() {
        viewModelScope.launch {
            prefs.setPinnedVerse(null)
            if (_uiState.value.prefs.outputMode != OutputMode.WALLPAPER_ONLY) {
                SelahWidgetProvider.updateAllWidgets(getApplication())
            }
        }
    }

    fun createCustomList(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val created = repo.createCustomList(name)
            prefs.setSelectedList(created.id, clearPin = true)
            _refreshTick.update { it + 1 }
            _messages.tryEmit("Created list '${created.label}'")
        }
    }

    fun importDelimitedUri(listName: String, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val raw = runCatching {
                getApplication<Application>().contentResolver.openInputStream(uri)
                    ?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (raw.isNullOrBlank()) {
                _messages.tryEmit("Selected file is empty or unreadable")
                return@launch
            }
            val (created, result) = repo.importDelimitedList(listName, raw)
            if (result.verses.isEmpty()) {
                repo.deleteCustomList(created.id)
                _messages.tryEmit("No valid verse + reference rows found in file")
                return@launch
            }
            prefs.setSelectedList(created.id, clearPin = true)
            _refreshTick.update { it + 1 }
            val skippedMsg = if (result.skippedRows > 0) " (${result.skippedRows} skipped)" else ""
            _messages.tryEmit("Imported ${result.verses.size} verses into '${created.label}'$skippedMsg")
        }
    }

    fun deleteCustomList(listId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.deleteCustomList(listId)
            if (_uiState.value.prefs.selectedListId == listId) {
                prefs.setSelectedList(PlanId.ADULT.slug, clearPin = true)
            }
            _refreshTick.update { it + 1 }
            _messages.tryEmit("Deleted custom list")
        }
    }

    fun addCustomVerse(
        targetListId: String,
        text: String,
        reference: String,
        tagsRaw: String,
        translation: String,
    ) {
        val cleanText = text.trim()
        val cleanRef = reference.trim()
        if (cleanText.isEmpty() || cleanRef.isEmpty()) {
            _messages.tryEmit("Verse text and reference are required")
            return
        }
        val tags = tagsRaw.split(',', ';', '|')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        viewModelScope.launch(Dispatchers.IO) {
            val currentList = repo.getList(targetListId)
            val listToUse = if (currentList.isCustom) {
                currentList
            } else {
                repo.createCustomList("My Custom Verses")
            }
            val newVerse = VerseItem(
                id = "custom_${UUID.randomUUID()}",
                weekNumber = listToUse.verses.size + 1,
                text = cleanText,
                reference = cleanRef,
                translation = translation.trim(),
                tags = tags,
            )
            repo.addOrUpdateCustomVerse(listToUse.id, newVerse)
            prefs.setSelectedList(listToUse.id, clearPin = false)
            prefs.setPinnedVerse(newVerse.id)
            _refreshTick.update { it + 1 }
            _messages.tryEmit("Added $cleanRef to '${listToUse.label}'")
        }
    }

    fun deleteCustomVerse(listId: String, verseId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.deleteCustomVerse(listId, verseId)
            if (_uiState.value.prefs.pinnedVerseId == verseId) {
                prefs.setPinnedVerse(null)
            }
            _refreshTick.update { it + 1 }
            _messages.tryEmit("Deleted verse")
        }
    }

    fun sampleCsvContent(): String = DelimitedVerseParser.generateSampleCsv()

    fun setOutputMode(mode: OutputMode) {
        viewModelScope.launch {
            prefs.setOutputMode(mode)
            if (mode == OutputMode.WIDGET_ONLY) {
                _previewMode.value = StudioPreviewMode.WIDGET
            } else if (mode == OutputMode.WALLPAPER_ONLY) {
                _previewMode.value = StudioPreviewMode.WALLPAPER
            }
        }
    }

    fun selectTarget(target: WallpaperTarget) {
        viewModelScope.launch { prefs.setTarget(target) }
    }

    fun toggleAutoSwitch(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setAutoSwitchEnabled(enabled)
            if (enabled) {
                SundayMidnightScheduler.scheduleNext(getApplication())
                _messages.tryEmit("Sunday 12:00 AM auto-switch enabled")
            } else {
                SundayMidnightScheduler.cancel(getApplication())
                _messages.tryEmit("Auto-switch paused")
            }
        }
    }

    fun applyCurrentOutput() {
        val state = _uiState.value
        val verse = state.activeVerse ?: return
        if (state.isApplying) return

        viewModelScope.launch {
            _uiState.update { it.copy(isApplying = true) }
            try {
                val mode = state.prefs.outputMode
                val shouldApplyWallpaper = mode == OutputMode.WALLPAPER_ONLY || mode == OutputMode.BOTH
                val shouldUpdateWidget = mode == OutputMode.WIDGET_ONLY || mode == OutputMode.BOTH

                if (shouldApplyWallpaper) {
                    val fullBitmap = withContext(Dispatchers.Default) {
                        wallpaperRenderer.renderForDevice(
                            backdropId = state.prefs.selectedBackdropId,
                            verse = verse,
                            style = state.prefs.style,
                        )
                    }
                    try {
                        applier.applyBitmap(fullBitmap, state.prefs.target)
                    } finally {
                        fullBitmap.recycle()
                    }
                }

                if (shouldUpdateWidget) {
                    SelahWidgetProvider.updateAllWidgets(getApplication())
                }

                prefs.recordApplied(verse.id)
                val msg = when (mode) {
                    OutputMode.WALLPAPER_ONLY -> "Applied ${verse.reference} to ${state.prefs.target.label}"
                    OutputMode.WIDGET_ONLY -> "Updated Home Widget with ${verse.reference}"
                    OutputMode.BOTH -> "Applied ${verse.reference} to ${state.prefs.target.label} & Widget"
                }
                _messages.tryEmit(msg)
            } catch (t: Throwable) {
                _messages.tryEmit("Failed to apply: ${t.message}")
            } finally {
                _uiState.update { it.copy(isApplying = false) }
            }
        }
    }

    fun pinWidgetToHomeScreen() {
        val requested = SelahWidgetProvider.requestPinWidget(getApplication())
        if (requested) {
            _messages.tryEmit("Confirm adding Selah Widget on your Home Screen")
        } else {
            _messages.tryEmit("Long-press your Home Screen → Widgets → Selah to add the widget")
        }
    }

    fun downloadPack(plan: PlanData) {
        val planId = PlanId.fromSlug(plan.id)
        val current = _downloadStates.value[planId]
        if (current is DownloadState.Downloading) return

        viewModelScope.launch {
            packageManager.downloadPlanPackage(plan).collect { dlState ->
                _downloadStates.update { it + (planId to dlState) }
                if (dlState is DownloadState.Completed) {
                    _refreshTick.update { it + 1 }
                    _messages.tryEmit("Downloaded ${plan.label} gallery (${dlState.fileCount} files)")
                } else if (dlState is DownloadState.Error) {
                    _messages.tryEmit(dlState.message)
                }
            }
        }
    }

    fun deletePack(planId: PlanId) {
        viewModelScope.launch {
            packageManager.deletePlanPackage(planId)
            _downloadStates.update { it - planId }
            _refreshTick.update { it + 1 }
            _messages.tryEmit("Removed ${planId.displayName} extra gallery")
        }
    }

    fun refreshSystemState() {
        _refreshTick.update { it + 1 }
    }
}
