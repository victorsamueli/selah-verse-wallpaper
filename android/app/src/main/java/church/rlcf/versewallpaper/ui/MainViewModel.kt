package church.rlcf.versewallpaper.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import church.rlcf.versewallpaper.data.BackdropItem
import church.rlcf.versewallpaper.data.DelimitedVerseParser
import church.rlcf.versewallpaper.data.DownloadState
import church.rlcf.versewallpaper.data.FontCatalog
import church.rlcf.versewallpaper.data.FontSpec
import church.rlcf.versewallpaper.data.OutputMode
import church.rlcf.versewallpaper.data.PlanData
import church.rlcf.versewallpaper.data.PlanId
import church.rlcf.versewallpaper.data.PlanPackageManager
import church.rlcf.versewallpaper.data.ScheduleCadence
import church.rlcf.versewallpaper.data.ScheduleConfig
import church.rlcf.versewallpaper.data.StudioStyle
import church.rlcf.versewallpaper.data.ThemeAccent
import church.rlcf.versewallpaper.data.ThemeAppearance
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

data class PendingQuickSave(
    val rawText: String?,
    val showPasteBox: Boolean,
)

data class MainUiState(
    val prefs: UserPrefsState = UserPrefsState(),
    val curatedPlans: List<PlanData> = emptyList(),
    val visibleLists: List<PlanData> = emptyList(),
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
    val downloadedFontIds: Set<String> = emptySet(),
    val downloadingFontIds: Set<String> = emptySet(),
    val nextTriggerFormatted: String = "",
    val canScheduleExactAlarms: Boolean = true,
    val hasPlacedWidgets: Boolean = false,
    val showGuidedTour: Boolean = false,
    val pendingQuickSave: PendingQuickSave? = null,
) {
    val customDatabases: List<PlanData>
        get() = visibleLists.filter { it.isCustom }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = VerseRepository(application)
    private val prefs = UserPreferences(application)
    private val catalog = WallpaperCatalog(application)
    private val packageManager = PlanPackageManager(application)
    private val wallpaperRenderer = VerseWallpaperRenderer(application, catalog)
    private val applier = WallpaperApplier(application)

    private val _previewMode = MutableStateFlow(StudioPreviewMode.WALLPAPER)
    private val _downloadStates = MutableStateFlow<Map<PlanId, DownloadState>>(emptyMap())
    private val _downloadingFontIds = MutableStateFlow<Set<String>>(emptySet())
    private val _refreshTick = MutableStateFlow(0)
    private val _tourOverride = MutableStateFlow<Boolean?>(null)
    private val _pendingQuickSave = MutableStateFlow<PendingQuickSave?>(null)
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
                _tourOverride,
                _pendingQuickSave,
                _downloadingFontIds,
            ) { values ->
                val prefState = values[0] as UserPrefsState
                val previewMode = values[1] as StudioPreviewMode
                @Suppress("UNCHECKED_CAST")
                val downloads = values[2] as Map<PlanId, DownloadState>
                val tourOverride = values[4] as Boolean?
                val quickSave = values[5] as PendingQuickSave?
                @Suppress("UNCHECKED_CAST")
                val downloadingFonts = values[6] as Set<String>

                val curatedPlans = withContext(Dispatchers.IO) { repo.loadBuiltInPlans() }
                val visibleLists = withContext(Dispatchers.IO) {
                    repo.loadVisibleLists(prefState.addedCuratedIds)
                }
                val activeList = visibleLists.firstOrNull { it.id == prefState.selectedListId }
                    ?: visibleLists.firstOrNull()
                val activeVerse = if (activeList != null) {
                    repo.getActiveVerse(
                        listId = activeList.id,
                        pinnedVerseId = prefState.pinnedVerseId,
                        today = LocalDate.now(),
                        cadence = prefState.scheduleConfig.cadence,
                    )
                } else {
                    VerseItem(
                        id = "empty_placeholder",
                        weekNumber = 1,
                        text = "Add a database in Database tab to display a verse.",
                        reference = "Selah",
                    )
                }
                val backdrops = withContext(Dispatchers.IO) { catalog.allBackdrops() }
                val downloadedFonts = withContext(Dispatchers.IO) {
                    FontCatalog.downloadedFontIds(application)
                }
                val packStatuses = curatedPlans.map { plan ->
                    val id = PlanId.fromSlug(plan.id)
                    val downloaded = packageManager.isPlanDownloaded(plan)
                    val bytes = packageManager.downloadedBytes(id)
                    PackStatusUi(
                        plan = plan,
                        isDownloaded = downloaded,
                        downloadedMb = String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f)),
                    )
                }
                val nextTrigger = SundayMidnightScheduler.nextTrigger(config = prefState.scheduleConfig)
                    .format(DateTimeFormatter.ofPattern("EEE, MMM d 'at' h:mm a", Locale.ENGLISH))

                MainUiState(
                    prefs = prefState,
                    curatedPlans = curatedPlans,
                    visibleLists = visibleLists,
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
                    downloadedFontIds = downloadedFonts,
                    downloadingFontIds = downloadingFonts,
                    nextTriggerFormatted = nextTrigger,
                    canScheduleExactAlarms = SundayMidnightScheduler.canScheduleExactAlarms(application),
                    hasPlacedWidgets = SelahWidgetProvider.hasPlacedWidgets(application),
                    showGuidedTour = tourOverride ?: !prefState.hasCompletedOnboarding,
                    pendingQuickSave = quickSave,
                )
            }.collect { next ->
                _uiState.value = next
                if (next.prefs.autoSwitchEnabled && next.prefs.outputMode != OutputMode.NONE) {
                    SundayMidnightScheduler.scheduleNext(application, next.prefs.scheduleConfig)
                }
                next.activeVerse?.let { verse ->
                    renderPreviews(
                        backdropId = next.prefs.selectedBackdropId,
                        verse = verse,
                        style = next.prefs.style,
                        cadence = next.prefs.scheduleConfig.cadence,
                    )
                }
            }
        }
    }

    private fun renderPreviews(
        backdropId: String,
        verse: VerseItem,
        style: StudioStyle,
        cadence: ScheduleCadence,
    ) {
        previewRenderJob?.cancel()
        previewRenderJob = viewModelScope.launch {
            val (wallBmp, widgetBmp) = withContext(Dispatchers.Default) {
                val wall = wallpaperRenderer.renderForDevice(
                    backdropId = backdropId,
                    verse = verse,
                    style = style,
                    cadence = cadence,
                    targetWidth = 720,
                    targetHeight = 1280,
                )
                val wid = VerseWidgetRenderer.renderWidgetBitmap(
                    context = getApplication(),
                    verse = verse,
                    style = style,
                    cadence = cadence,
                    widthPx = 880,
                    heightPx = 480,
                )
                wall to wid
            }
            _uiState.update { it.copy(wallpaperPreviewBitmap = wallBmp, widgetPreviewBitmap = widgetBmp) }
        }
    }

    fun openGuidedTour() {
        _tourOverride.value = true
    }

    fun dismissGuidedTour() {
        _tourOverride.value = false
        viewModelScope.launch { prefs.setOnboardingCompleted(true) }
    }

    fun openQuickSave(rawText: String?, showPasteBox: Boolean) {
        _pendingQuickSave.value = PendingQuickSave(rawText = rawText, showPasteBox = showPasteBox)
    }

    fun dismissQuickSave() {
        _pendingQuickSave.value = null
    }

    fun handleIncomingSharedText(sharedText: String?) {
        if (sharedText.isNullOrBlank()) return
        _pendingQuickSave.value = PendingQuickSave(rawText = sharedText, showPasteBox = true)
    }

    fun saveQuickVerse(
        targetDbId: String?,
        newDbName: String?,
        text: String,
        reference: String,
        tagsRaw: String,
        translation: String,
        applyImmediately: Boolean,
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

        viewModelScope.launch {
            val dbId = withContext(Dispatchers.IO) {
                val targetList = if (!targetDbId.isNullOrBlank()) {
                    repo.getList(targetDbId)
                } else {
                    repo.createCustomList(newDbName?.trim().orEmpty().ifEmpty { "My Custom Database" })
                }
                val newVerse = VerseItem(
                    id = "custom_${UUID.randomUUID()}",
                    weekNumber = targetList.verses.size + 1,
                    text = cleanText,
                    reference = cleanRef,
                    translation = translation.trim(),
                    tags = tags,
                )
                repo.addOrUpdateCustomVerse(targetList.id, newVerse)
                prefs.setSelectedList(targetList.id, clearPin = false)
                prefs.setPinnedVerse(newVerse.id)
                targetList.label to newVerse
            }

            _pendingQuickSave.value = null
            _refreshTick.update { it + 1 }

            if (applyImmediately) {
                applyVerseToActiveOutputs(dbId.second)
            } else {
                _messages.tryEmit("Saved $cleanRef to '${dbId.first}'")
            }
        }
    }

    fun toggleWallpaperOutput(enabled: Boolean) {
        viewModelScope.launch {
            val current = _uiState.value.prefs
            val nextMode = OutputMode.fromFlags(
                wallpaperEnabled = enabled,
                widgetEnabled = current.outputMode.isWidgetEnabled,
            )
            prefs.setOutputMode(nextMode)
            if (enabled) {
                _uiState.value.activeVerse?.let { verse ->
                    applyWallpaperBitmap(verse, current.selectedBackdropId, current.style, current.target)
                    _messages.tryEmit("Wallpaper ON · Applied ${verse.reference}")
                }
            } else {
                _messages.tryEmit("Wallpaper updates paused")
            }
        }
    }

    fun toggleWidgetOutput(enabled: Boolean) {
        viewModelScope.launch {
            val current = _uiState.value.prefs
            val nextMode = OutputMode.fromFlags(
                wallpaperEnabled = current.outputMode.isWallpaperEnabled,
                widgetEnabled = enabled,
            )
            prefs.setOutputMode(nextMode)
            if (enabled) {
                SelahWidgetProvider.updateAllWidgets(getApplication())
                if (!SelahWidgetProvider.hasPlacedWidgets(getApplication())) {
                    pinWidgetToHomeScreen()
                } else {
                    _messages.tryEmit("Home Widget ON · Updated")
                }
            } else {
                _messages.tryEmit("Home Widget updates paused")
            }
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
            if (_uiState.value.prefs.outputMode.isWidgetEnabled) {
                SelahWidgetProvider.updateAllWidgets(getApplication())
            }
        }
    }

    fun selectAndPinVerse(verse: VerseItem) {
        viewModelScope.launch {
            prefs.setPinnedVerse(verse.id)
            if (_uiState.value.prefs.outputMode.isWidgetEnabled) {
                SelahWidgetProvider.updateAllWidgets(getApplication())
            }
        }
    }

    fun clearPinnedVerse() {
        viewModelScope.launch {
            prefs.setPinnedVerse(null)
            if (_uiState.value.prefs.outputMode.isWidgetEnabled) {
                SelahWidgetProvider.updateAllWidgets(getApplication())
            }
        }
    }

    fun createCustomList(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val created = repo.createCustomList(name)
            prefs.setSelectedList(created.id, clearPin = true)
            _refreshTick.update { it + 1 }
            _messages.tryEmit("Created database '${created.label}'")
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
            val remaining = repo.loadVisibleLists(prefs.current().addedCuratedIds)
            if (_uiState.value.prefs.selectedListId == listId) {
                prefs.setSelectedList(remaining.firstOrNull()?.id.orEmpty(), clearPin = true)
            }
            _refreshTick.update { it + 1 }
            _messages.tryEmit("Deleted custom database")
        }
    }

    fun addCuratedList(listId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            prefs.addCuratedList(listId)
            prefs.setSelectedList(listId, clearPin = true)
            _refreshTick.update { it + 1 }
            val label = repo.getList(listId).label
            _messages.tryEmit("Added & opened '$label'")
        }
    }

    fun removeCuratedList(listId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = prefs.current()
            val remaining = repo.loadVisibleLists(current.addedCuratedIds - listId)
            prefs.removeCuratedList(listId)
            if (current.selectedListId == listId) {
                prefs.setSelectedList(remaining.firstOrNull()?.id.orEmpty(), clearPin = true)
            }
            _refreshTick.update { it + 1 }
            _messages.tryEmit("Removed database from Your Databases")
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

    fun selectTarget(target: WallpaperTarget) {
        viewModelScope.launch {
            prefs.setTarget(target)
            val state = _uiState.value
            if (state.prefs.outputMode.isWallpaperEnabled) {
                state.activeVerse?.let { verse ->
                    applyWallpaperBitmap(verse, state.prefs.selectedBackdropId, state.prefs.style, target)
                    _messages.tryEmit("Wallpaper target: ${target.label}")
                }
            }
        }
    }

    fun toggleAutoSwitch(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setAutoSwitchEnabled(enabled)
            val config = _uiState.value.prefs.scheduleConfig
            if (enabled) {
                SundayMidnightScheduler.scheduleNext(getApplication(), config)
                _messages.tryEmit("Automatic schedule enabled")
            } else {
                SundayMidnightScheduler.cancel(getApplication())
                _messages.tryEmit("Schedule paused")
            }
        }
    }

    fun updateScheduleConfig(config: ScheduleConfig) {
        viewModelScope.launch {
            prefs.setScheduleConfig(config)
            val state = _uiState.value
            if (state.prefs.autoSwitchEnabled && state.prefs.outputMode != OutputMode.NONE) {
                SundayMidnightScheduler.scheduleNext(getApplication(), config)
            }
            val refreshedListId = state.activeList?.id ?: state.prefs.selectedListId
            val refreshedVerse = withContext(Dispatchers.IO) {
                repo.getActiveVerse(
                    listId = refreshedListId,
                    pinnedVerseId = state.prefs.pinnedVerseId,
                    today = LocalDate.now(),
                    cadence = config.cadence,
                )
            }
            if (state.prefs.outputMode.isWidgetEnabled) {
                SelahWidgetProvider.updateAllWidgets(getApplication())
            }
            if (state.prefs.outputMode.isWallpaperEnabled && state.prefs.lastAppliedVerseId != refreshedVerse.id) {
                applyWallpaperBitmap(refreshedVerse, state.prefs.selectedBackdropId, state.prefs.style, state.prefs.target)
                prefs.recordApplied(refreshedVerse.id)
            }
        }
    }

    fun applyCurrentOutput() {
        val verse = _uiState.value.activeVerse ?: return
        if (verse.id == "empty_placeholder") {
            _messages.tryEmit("Add a database in Database tab first")
            return
        }
        viewModelScope.launch {
            applyVerseToActiveOutputs(verse)
        }
    }

    private suspend fun applyVerseToActiveOutputs(verse: VerseItem) {
        val state = _uiState.value
        if (state.isApplying) return
        _uiState.update { it.copy(isApplying = true) }
        try {
            val mode = state.prefs.outputMode
            val applyWall = mode.isWallpaperEnabled || mode == OutputMode.NONE
            val applyWidget = mode.isWidgetEnabled

            if (applyWall) {
                if (mode == OutputMode.NONE) {
                    prefs.setOutputMode(OutputMode.WALLPAPER_ONLY)
                }
                applyWallpaperBitmap(
                    verse = verse,
                    backdropId = state.prefs.selectedBackdropId,
                    style = state.prefs.style,
                    target = state.prefs.target,
                    cadence = state.prefs.scheduleConfig.cadence,
                )
            }
            if (applyWidget) {
                SelahWidgetProvider.updateAllWidgets(getApplication())
            }
            prefs.recordApplied(verse.id)
            val msg = when {
                applyWall && applyWidget -> "Applied ${verse.reference} to ${state.prefs.target.label} & Widget"
                applyWidget -> "Updated Home Widget with ${verse.reference}"
                else -> "Applied ${verse.reference} to ${state.prefs.target.label}"
            }
            _messages.tryEmit(msg)
        } catch (t: Throwable) {
            _messages.tryEmit("Failed to apply: ${t.message}")
        } finally {
            _uiState.update { it.copy(isApplying = false) }
        }
    }

    private suspend fun applyWallpaperBitmap(
        verse: VerseItem,
        backdropId: String,
        style: StudioStyle,
        target: WallpaperTarget,
        cadence: ScheduleCadence = _uiState.value.prefs.scheduleConfig.cadence,
    ) {
        val fullBitmap = withContext(Dispatchers.Default) {
            wallpaperRenderer.renderForDevice(
                backdropId = backdropId,
                verse = verse,
                style = style,
                cadence = cadence,
            )
        }
        try {
            applier.applyBitmap(fullBitmap, target)
        } finally {
            fullBitmap.recycle()
        }
    }

    fun selectThemeAppearance(appearance: ThemeAppearance) {
        viewModelScope.launch { prefs.setThemeAppearance(appearance) }
    }

    fun selectThemeAccent(accent: ThemeAccent) {
        viewModelScope.launch { prefs.setThemeAccent(accent) }
    }

    fun downloadFont(spec: FontSpec) {
        if (spec.isBuiltIn || spec.id in _downloadingFontIds.value) return
        viewModelScope.launch {
            _downloadingFontIds.update { it + spec.id }
            val result = FontCatalog.downloadFont(getApplication(), spec)
            _downloadingFontIds.update { it - spec.id }
            if (result.isSuccess) {
                prefs.updateStyle { it.copy(fontId = spec.id) }
                _refreshTick.update { it + 1 }
                _messages.tryEmit("Downloaded ${spec.label}")
            } else {
                _messages.tryEmit("Font download failed: ${result.exceptionOrNull()?.message ?: "Check internet"}")
            }
        }
    }

    fun deleteFont(fontId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            FontCatalog.deleteFont(getApplication(), fontId)
            if (_uiState.value.prefs.style.fontId == fontId) {
                prefs.updateStyle { it.copy(fontId = "sans") }
            }
            _refreshTick.update { it + 1 }
            _messages.tryEmit("Removed downloaded font")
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

    fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }

    fun refreshSystemState() {
        viewModelScope.launch {
            val current = prefs.current()
            val placedNow = SelahWidgetProvider.hasPlacedWidgets(getApplication())
            if (placedNow && !current.wasWidgetPlaced) {
                prefs.setWasWidgetPlaced(true)
            } else if (current.wasWidgetPlaced && !placedNow && current.outputMode.isWidgetEnabled) {
                prefs.setOutputMode(
                    OutputMode.fromFlags(
                        wallpaperEnabled = current.outputMode.isWallpaperEnabled,
                        widgetEnabled = false,
                    ),
                )
                prefs.setWasWidgetPlaced(false)
                _messages.tryEmit("Home Widget removed · Turned OFF")
            }
            _refreshTick.update { it + 1 }
        }
    }
}
