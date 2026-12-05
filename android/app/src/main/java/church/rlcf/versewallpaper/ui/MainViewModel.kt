package church.rlcf.versewallpaper.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import church.rlcf.versewallpaper.data.AppearanceSettings
import church.rlcf.versewallpaper.data.DownloadState
import church.rlcf.versewallpaper.data.PlanData
import church.rlcf.versewallpaper.data.PlanId
import church.rlcf.versewallpaper.data.PlanPackageManager
import church.rlcf.versewallpaper.data.UserPreferences
import church.rlcf.versewallpaper.data.UserPrefsState
import church.rlcf.versewallpaper.data.VerseItem
import church.rlcf.versewallpaper.data.VerseRepository
import church.rlcf.versewallpaper.data.WallpaperTarget
import church.rlcf.versewallpaper.scheduler.SundayMidnightScheduler
import church.rlcf.versewallpaper.wallpaper.VerseWallpaperRenderer
import church.rlcf.versewallpaper.wallpaper.WallpaperApplier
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

data class PlanStatusUi(
    val plan: PlanData,
    val isDownloaded: Boolean,
    val downloadedMb: String,
)

data class MainUiState(
    val prefs: UserPrefsState = UserPrefsState(),
    val activePlan: PlanData? = null,
    val previewVerse: VerseItem? = null,
    val isPreviewCustomWeek: Boolean = false,
    val previewBitmap: Bitmap? = null,
    val isApplying: Boolean = false,
    val planStatuses: List<PlanStatusUi> = emptyList(),
    val downloadStates: Map<PlanId, DownloadState> = emptyMap(),
    val nextSundayFormatted: String = "",
    val canScheduleExactAlarms: Boolean = true,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = VerseRepository(application)
    private val prefs = UserPreferences(application)
    private val packageManager = PlanPackageManager(application)
    private val renderer = VerseWallpaperRenderer(application, packageManager)
    private val applier = WallpaperApplier(application)

    private val _selectedPreviewVerse = MutableStateFlow<VerseItem?>(null)
    private val _downloadStates = MutableStateFlow<Map<PlanId, DownloadState>>(emptyMap())
    private val _packageRefreshTick = MutableStateFlow(0)
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var previewRenderJob: Job? = null

    init {
        viewModelScope.launch {
            val bundle = withContext(Dispatchers.IO) { repo.loadPlansBundle() }
            combine(
                prefs.stateFlow,
                _selectedPreviewVerse,
                _downloadStates,
                _packageRefreshTick,
            ) { prefState, customVerse, downloads, _ ->
                val activePlan = bundle.plans.firstOrNull { it.id == prefState.selectedPlan.slug }
                    ?: bundle.plans.first()
                val currentWeekVerse = VerseRepository.resolveVerseForDate(activePlan.verses, LocalDate.now())
                val previewVerse = customVerse ?: currentWeekVerse
                val statuses = bundle.plans.map { plan ->
                    val id = PlanId.fromSlug(plan.id)
                    val downloaded = packageManager.isPlanDownloaded(plan)
                    val bytes = packageManager.downloadedBytes(id)
                    PlanStatusUi(
                        plan = plan,
                        isDownloaded = downloaded,
                        downloadedMb = String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f)),
                    )
                }
                val nextSunday = SundayMidnightScheduler.nextSundayMidnight()
                    .format(DateTimeFormatter.ofPattern("EEE, MMM d 'at' h:mm a", Locale.ENGLISH))

                MainUiState(
                    prefs = prefState,
                    activePlan = activePlan,
                    previewVerse = previewVerse,
                    isPreviewCustomWeek = customVerse != null && customVerse.id != currentWeekVerse.id,
                    previewBitmap = _uiState.value.previewBitmap,
                    isApplying = _uiState.value.isApplying,
                    planStatuses = statuses,
                    downloadStates = downloads,
                    nextSundayFormatted = nextSunday,
                    canScheduleExactAlarms = SundayMidnightScheduler.canScheduleExactAlarms(application),
                )
            }.collect { next ->
                _uiState.value = next
                if (next.prefs.autoSwitchEnabled) {
                    SundayMidnightScheduler.scheduleNext(application)
                }
                next.previewVerse?.let { verse ->
                    renderPreview(next.prefs.selectedPlan, verse, next.prefs.scrimOpacity, next.prefs.fontScale)
                }
            }
        }
    }

    private fun renderPreview(
        planId: PlanId,
        verse: VerseItem,
        scrimOpacity: Float,
        fontScale: Float,
    ) {
        previewRenderJob?.cancel()
        previewRenderJob = viewModelScope.launch {
            val bmp = withContext(Dispatchers.Default) {
                renderer.renderForDevice(
                    planId = planId,
                    verse = verse,
                    appearance = AppearanceSettings(scrimOpacity = scrimOpacity, fontScale = fontScale),
                    targetWidth = 720,
                    targetHeight = 1280,
                )
            }
            _uiState.update { it.copy(previewBitmap = bmp) }
        }
    }

    fun selectPlan(planId: PlanId) {
        viewModelScope.launch {
            _selectedPreviewVerse.value = null
            prefs.setSelectedPlan(planId)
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

    fun updateScrimOpacity(value: Float) {
        viewModelScope.launch { prefs.setScrimOpacity(value) }
    }

    fun updateFontScale(value: Float) {
        viewModelScope.launch { prefs.setFontScale(value) }
    }

    fun previewVerse(verse: VerseItem) {
        _selectedPreviewVerse.value = verse
    }

    fun resetToCurrentWeek() {
        _selectedPreviewVerse.value = null
    }

    fun applyCurrentPreviewWallpaper() {
        val state = _uiState.value
        val verse = state.previewVerse ?: return
        if (state.isApplying) return

        viewModelScope.launch {
            _uiState.update { it.copy(isApplying = true) }
            try {
                val fullBitmap = withContext(Dispatchers.Default) {
                    renderer.renderForDevice(
                        planId = state.prefs.selectedPlan,
                        verse = verse,
                        appearance = AppearanceSettings(
                            scrimOpacity = state.prefs.scrimOpacity,
                            fontScale = state.prefs.fontScale,
                        ),
                    )
                }
                try {
                    applier.applyBitmap(fullBitmap, state.prefs.target)
                    prefs.recordApplied(verse.id)
                    _messages.tryEmit("Applied ${verse.reference} to ${state.prefs.target.label}")
                } finally {
                    fullBitmap.recycle()
                }
            } catch (t: Throwable) {
                _messages.tryEmit("Failed to apply wallpaper: ${t.message}")
            } finally {
                _uiState.update { it.copy(isApplying = false) }
            }
        }
    }

    fun downloadPlan(plan: PlanData) {
        val planId = PlanId.fromSlug(plan.id)
        val current = _downloadStates.value[planId]
        if (current is DownloadState.Downloading) return

        viewModelScope.launch {
            packageManager.downloadPlanPackage(plan).collect { dlState ->
                _downloadStates.update { it + (planId to dlState) }
                if (dlState is DownloadState.Completed) {
                    _packageRefreshTick.update { it + 1 }
                    _messages.tryEmit("Downloaded ${plan.label} (${dlState.fileCount} files)")
                } else if (dlState is DownloadState.Error) {
                    _messages.tryEmit(dlState.message)
                }
            }
        }
    }

    fun deletePlanPackage(planId: PlanId) {
        viewModelScope.launch {
            packageManager.deletePlanPackage(planId)
            _downloadStates.update { it - planId }
            _packageRefreshTick.update { it + 1 }
            _messages.tryEmit("Removed ${planId.displayName} offline artworks")
        }
    }

    fun refreshPermissionsState() {
        _packageRefreshTick.update { it + 1 }
    }
}
