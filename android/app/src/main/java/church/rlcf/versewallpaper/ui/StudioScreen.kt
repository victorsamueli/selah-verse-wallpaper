package church.rlcf.versewallpaper.ui

import android.graphics.Bitmap
import android.graphics.Typeface
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.FormatAlignJustify
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import church.rlcf.versewallpaper.data.BackdropItem
import church.rlcf.versewallpaper.data.BadgeFrameStyle
import church.rlcf.versewallpaper.data.BadgeTimeMode
import church.rlcf.versewallpaper.data.FontCatalog
import church.rlcf.versewallpaper.data.FontSpec
import church.rlcf.versewallpaper.data.OutputMode
import church.rlcf.versewallpaper.data.ScheduleCadence
import church.rlcf.versewallpaper.data.StudioStyle
import church.rlcf.versewallpaper.data.VerseAlignment
import church.rlcf.versewallpaper.data.VerseItem
import church.rlcf.versewallpaper.data.VerticalZone
import church.rlcf.versewallpaper.wallpaper.VerseTextLayoutHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.roundToInt

private enum class StudioDockTab {
    FONT_AND_COLOR,
    LAYOUT_AND_POSITION,
    TOP_BAR,
    SCENE_AND_ADJUST,
}

private val TEXT_COLOR_PRESETS = listOf(
    0xFFFFFFFF.toInt(),
    0xFF10131C.toInt(),
    0xFFCBD9F0.toInt(),
    0xFFF4D99B.toInt(),
    0xFFE2E6EC.toInt(),
    0xFFF2B8C6.toInt(),
    0xFFA4D4CC.toInt(),
    0xFF3E4656.toInt(),
)

private val DARK_HUE_PRESETS = listOf(
    0xFF050914.toInt(), // Obsidian
    0xFF0C1438.toInt(), // Deep Indigo
    0xFF082422.toInt(), // Midnight Teal
    0xFF24140B.toInt(), // Warm Espresso
    0xFF1E0E2E.toInt(), // Royal Plum
    0xFF000000.toInt(), // Pure Black
)

private val WIDGET_CARD_COLOR_PRESETS = listOf(
    0xFF0B1122.toInt(), // Deep Space
    0xFF141E46.toInt(), // Night Indigo
    0xFF0C291E.toInt(), // Pine Slate
    0xFF29170D.toInt(), // Roasted Umber
    0xFF2A1124.toInt(), // Burgundy Mist
    0xFF000000.toInt(), // Pure Black
    0xFF333D52.toInt(), // Frosted Slate
    0xFFF5F7FC.toInt(), // Soft Ivory
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioScreen(
    uiState: MainUiState,
    onPreviewModeChange: (StudioPreviewMode) -> Unit,
    onStyleChange: ((StudioStyle) -> StudioStyle) -> Unit,
    onSelectBackdrop: (String) -> Unit,
    onLoadThumbnail: (BackdropItem) -> Bitmap?,
    onImportCustomPhoto: (Uri) -> Unit,
    onDeleteCustomBackdrop: (String) -> Unit,
    onDownloadFont: (FontSpec) -> Unit,
    onDeleteFont: (String) -> Unit,
    onResetPin: () -> Unit,
    onApplyOutput: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(StudioDockTab.FONT_AND_COLOR) }
    var showClockGuide by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onImportCustomPhoto(uri)
    }

    val style = uiState.prefs.style

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Top preview controls + Apply pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.width(196.dp)) {
                StudioPreviewMode.entries.forEachIndexed { idx, mode ->
                    SegmentedButton(
                        selected = uiState.previewMode == mode,
                        onClick = { onPreviewModeChange(mode) },
                        shape = SegmentedButtonDefaults.itemShape(idx, StudioPreviewMode.entries.size),
                    ) {
                        Text(mode.label, fontSize = 12.sp, maxLines = 1)
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (uiState.isPinnedVerse) {
                    IconButton(onClick = onResetPin, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = "Return to scheduled verse",
                        )
                    }
                }
                if (uiState.previewMode == StudioPreviewMode.WALLPAPER) {
                    IconButton(
                        onClick = { showClockGuide = !showClockGuide },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = "Toggle lock-screen clock guide",
                            tint = if (showClockGuide) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.width(4.dp))
                Button(
                    onClick = onApplyOutput,
                    enabled = !uiState.isApplying && uiState.activeVerse != null,
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    if (uiState.isApplying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        val label = when (uiState.prefs.outputMode) {
                            OutputMode.WALLPAPER_ONLY -> "Apply"
                            OutputMode.WIDGET_ONLY -> "Update"
                            OutputMode.BOTH, OutputMode.NONE -> "Apply"
                        }
                        Text(label, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Upper Preview Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            if (uiState.previewMode == StudioPreviewMode.WALLPAPER) {
                Box(
                    modifier = Modifier
                        .aspectRatio(9f / 16f)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    val bmp = uiState.wallpaperPreviewBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = uiState.activeVerse?.reference ?: "Wallpaper preview",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }

                    if (showClockGuide) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 18.dp, bottom = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "12:00",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.Light,
                                )
                                Text(
                                    text = "Sun · Week ${uiState.activeVerse?.weekNumber ?: 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(56.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color.White.copy(alpha = 0.5f)),
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1B2B4B), Color(0xFF2B2246), Color(0xFF142D38))
                            )
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val widBmp = uiState.widgetPreviewBitmap
                    if (widBmp != null) {
                        Image(
                            bitmap = widBmp.asImageBitmap(),
                            contentDescription = "Widget preview",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                        )
                    } else {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                }
            }
        }

        // Studio 4-Tab Control Tray
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(228.dp),
        ) {
            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                when (activeTab) {
                    StudioDockTab.FONT_AND_COLOR -> FontAndColorTray(
                        style = style,
                        downloadedFontIds = uiState.downloadedFontIds,
                        downloadingFontIds = uiState.downloadingFontIds,
                        onStyleChange = onStyleChange,
                        onDownloadFont = onDownloadFont,
                        onDeleteFont = onDeleteFont,
                    )
                    StudioDockTab.LAYOUT_AND_POSITION -> LayoutAndPositionTray(
                        style = style,
                        isWidgetPreview = uiState.previewMode == StudioPreviewMode.WIDGET,
                        onStyleChange = onStyleChange,
                    )
                    StudioDockTab.TOP_BAR -> TopBarBadgeTray(
                        style = style,
                        activeVerse = uiState.activeVerse,
                        cadence = uiState.prefs.scheduleConfig.cadence,
                        onStyleChange = onStyleChange,
                    )
                    StudioDockTab.SCENE_AND_ADJUST -> SceneAndAdjustTray(
                        isWidgetPreview = uiState.previewMode == StudioPreviewMode.WIDGET,
                        backdrops = uiState.backdrops,
                        selectedBackdropId = uiState.prefs.selectedBackdropId,
                        style = style,
                        onSelectBackdrop = onSelectBackdrop,
                        onLoadThumbnail = onLoadThumbnail,
                        onPickPhoto = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onDeleteCustom = onDeleteCustomBackdrop,
                        onStyleChange = onStyleChange,
                    )
                }
            }
        }

        // 4-Icon Revamped Studio Dock Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DockIconButton(
                selected = activeTab == StudioDockTab.FONT_AND_COLOR,
                label = "Font",
                onClick = { activeTab = StudioDockTab.FONT_AND_COLOR },
            ) {
                Text("Tt", fontSize = 17.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold)
            }
            DockIconButton(
                selected = activeTab == StudioDockTab.LAYOUT_AND_POSITION,
                label = "Layout",
                onClick = { activeTab = StudioDockTab.LAYOUT_AND_POSITION },
            ) {
                Text("AA", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            DockIconButton(
                selected = activeTab == StudioDockTab.TOP_BAR,
                label = "Top Bar",
                onClick = { activeTab = StudioDockTab.TOP_BAR },
            ) {
                Icon(Icons.AutoMirrored.Rounded.Label, contentDescription = "Top Bar Badge Framing", modifier = Modifier.size(20.dp))
            }
            DockIconButton(
                selected = activeTab == StudioDockTab.SCENE_AND_ADJUST,
                label = "Scene",
                onClick = { activeTab = StudioDockTab.SCENE_AND_ADJUST },
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Backdrops & Adjust", modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun DockIconButton(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f) else Color.Transparent,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Column(
            modifier = Modifier
                .width(74.dp)
                .padding(vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Box(modifier = Modifier.height(22.dp), contentAlignment = Alignment.Center) {
                iconContent()
            }
            Text(label, fontSize = 10.sp, maxLines = 1)
        }
    }
}

@Composable
private fun FontAndColorTray(
    style: StudioStyle,
    downloadedFontIds: Set<String>,
    downloadingFontIds: Set<String>,
    onStyleChange: ((StudioStyle) -> StudioStyle) -> Unit,
    onDownloadFont: (FontSpec) -> Unit,
    onDeleteFont: (String) -> Unit,
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Color", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(42.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(TEXT_COLOR_PRESETS) { argb ->
                    val selected = style.textColorArgb == argb
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(argb))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.5f),
                                shape = CircleShape,
                            )
                            .clickable { onStyleChange { it.copy(textColorArgb = argb) } },
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Opacity", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(58.dp))
            Slider(
                value = style.textOpacity,
                onValueChange = { v -> onStyleChange { it.copy(textOpacity = v) } },
                valueRange = 0.35f..1.0f,
                modifier = Modifier.weight(1f),
            )
            Text("${(style.textOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(36.dp))
        }

        HorizontalDivider()

        Text("Fonts (built-in & downloadable)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FontCatalog.allFonts.forEach { spec ->
            val isDownloaded = spec.isBuiltIn || spec.id in downloadedFontIds
            val isDownloading = spec.id in downloadingFontIds
            val isSelected = style.fontId == spec.id
            val displayFamily = remember(spec.id, isDownloaded) {
                if (!spec.isBuiltIn && isDownloaded) {
                    runCatching {
                        val tf = Typeface.createFromFile(FontCatalog.fontFile(context, spec.id))
                        FontFamily(tf)
                    }.getOrElse { FontFamily.Serif }
                } else {
                    when (spec.id) {
                        "serif", "spectral", "shrikhand", "playfair", "lora", "cinzel", "cormorant" -> FontFamily.Serif
                        "mono" -> FontFamily.Monospace
                        "allura", "dancing_script", "casual" -> FontFamily.Cursive
                        else -> FontFamily.SansSerif
                    }
                }
            }
            val displayWeight = when (spec.id) {
                "display" -> FontWeight.Bold
                "light" -> FontWeight.Light
                else -> FontWeight.Normal
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        else Color.Transparent
                    )
                    .clickable {
                        if (isDownloaded) {
                            onStyleChange { it.copy(fontId = spec.id) }
                        } else if (!isDownloading) {
                            onDownloadFont(spec)
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.width(24.dp), contentAlignment = Alignment.CenterStart) {
                    if (isSelected) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Text(
                    text = spec.label,
                    fontFamily = displayFamily,
                    fontWeight = displayWeight,
                    fontSize = 15.sp,
                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                when {
                    isDownloading -> CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    !isDownloaded -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(spec.sizeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Icon(Icons.Rounded.CloudDownload, contentDescription = "Download ${spec.label}", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                    !spec.isBuiltIn -> {
                        IconButton(
                            onClick = { onDeleteFont(spec.id) },
                            modifier = Modifier.size(26.dp),
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${spec.label}", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LayoutAndPositionTray(
    style: StudioStyle,
    isWidgetPreview: Boolean,
    onStyleChange: ((StudioStyle) -> StudioStyle) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Alignment row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            val items = listOf(
                VerseAlignment.LEFT to Icons.AutoMirrored.Rounded.FormatAlignLeft,
                VerseAlignment.CENTER to Icons.Rounded.FormatAlignCenter,
                VerseAlignment.RIGHT to Icons.AutoMirrored.Rounded.FormatAlignRight,
                VerseAlignment.JUSTIFY to Icons.Rounded.FormatAlignJustify,
            )
            items.forEach { (align, icon) ->
                val isSelected = style.alignment == align
                Surface(
                    onClick = { onStyleChange { it.copy(alignment = align) } },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                ) {
                    Box(modifier = Modifier.size(44.dp, 34.dp), contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = align.label, modifier = Modifier.size(19.dp))
                    }
                }
            }
        }

        // Line Height & Letter Spacing steppers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StepperControl(
                label = "Line Height (${String.format(Locale.US, "%.2f", style.lineHeightMultiplier)})",
                onMinus = { onStyleChange { it.copy(lineHeightMultiplier = (it.lineHeightMultiplier - 0.06f).coerceIn(0.95f, 1.65f)) } },
                onPlus = { onStyleChange { it.copy(lineHeightMultiplier = (it.lineHeightMultiplier + 0.06f).coerceIn(0.95f, 1.65f)) } },
                modifier = Modifier.weight(1f),
            )
            StepperControl(
                label = "Spacing (${(style.letterSpacingEm * 100).roundToInt()})",
                onMinus = { onStyleChange { it.copy(letterSpacingEm = (it.letterSpacingEm - 0.015f).coerceIn(-0.02f, 0.18f)) } },
                onPlus = { onStyleChange { it.copy(letterSpacingEm = (it.letterSpacingEm + 0.015f).coerceIn(-0.02f, 0.18f)) } },
                modifier = Modifier.weight(1f),
            )
        }

        // Font Size slider
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Size", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(60.dp))
            Slider(
                value = style.fontScale,
                onValueChange = { v -> onStyleChange { it.copy(fontScale = v) } },
                valueRange = 0.75f..1.40f,
                modifier = Modifier.weight(1f),
            )
            Text("${(style.fontScale * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(38.dp))
        }

        // Wallpaper-only placement & margin controls
        if (!isWidgetPreview) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(VerticalZone.entries) { zone ->
                    FilterChip(
                        selected = style.verticalZone == zone,
                        onClick = { onStyleChange { it.copy(verticalZone = zone, verticalOffsetFraction = 0.0f) } },
                        label = { Text(zone.label, fontSize = 11.sp) },
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Fine Y", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(60.dp))
                Slider(
                    value = style.verticalOffsetFraction,
                    onValueChange = { v -> onStyleChange { it.copy(verticalOffsetFraction = v) } },
                    valueRange = -0.18f..0.18f,
                    modifier = Modifier.weight(1f),
                )
                val pct = (style.verticalOffsetFraction * 100).roundToInt()
                Text("${if (pct > 0) "+" else ""}$pct%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(38.dp))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Margin", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(60.dp))
                Slider(
                    value = style.horizontalPaddingFraction,
                    onValueChange = { v -> onStyleChange { it.copy(horizontalPaddingFraction = v) } },
                    valueRange = 0.05f..0.22f,
                    modifier = Modifier.weight(1f),
                )
                Text("${(style.horizontalPaddingFraction * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(38.dp))
            }
        }
    }
}

@Composable
private fun TopBarBadgeTray(
    style: StudioStyle,
    activeVerse: VerseItem?,
    cadence: ScheduleCadence,
    onStyleChange: ((StudioStyle) -> StudioStyle) -> Unit,
) {
    val previewLabel = remember(activeVerse, style, cadence) {
        activeVerse?.let { VerseTextLayoutHelper.buildTopBadgeText(it, style, cadence) }.orEmpty()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Show Top Bar", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    text = if (previewLabel.isNotBlank()) "Printing: $previewLabel" else "Hidden above verse",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = style.showWeekBadge,
                onCheckedChange = { checked -> onStyleChange { it.copy(showWeekBadge = checked) } },
            )
        }

        Text("Counter / Time Unit", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(BadgeTimeMode.entries) { mode ->
                val chipLabel = if (mode == BadgeTimeMode.AUTO) {
                    "Auto (${if (cadence == ScheduleCadence.DAILY) "Day" else "Week"})"
                } else {
                    mode.label
                }
                FilterChip(
                    selected = style.badgeTimeMode == mode,
                    enabled = style.showWeekBadge,
                    onClick = { onStyleChange { it.copy(badgeTimeMode = mode) } },
                    label = { Text(chipLabel, fontSize = 11.sp) },
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Include Tag (Promise / Command / #Tag)",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = style.showBadgeTags,
                enabled = style.showWeekBadge,
                onCheckedChange = { checked -> onStyleChange { it.copy(showBadgeTags = checked) } },
            )
        }

        Text("Frame Style", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(BadgeFrameStyle.entries) { frame ->
                FilterChip(
                    selected = style.badgeFrameStyle == frame,
                    enabled = style.showWeekBadge,
                    onClick = { onStyleChange { it.copy(badgeFrameStyle = frame) } },
                    label = { Text(frame.label, fontSize = 11.sp) },
                )
            }
        }
    }
}

@Composable
private fun StepperControl(
    label: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable { onMinus() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("−", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                }
                Text("|", color = MaterialTheme.colorScheme.outline)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable { onPlus() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("+", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SceneAndAdjustTray(
    isWidgetPreview: Boolean,
    backdrops: List<BackdropItem>,
    selectedBackdropId: String,
    style: StudioStyle,
    onSelectBackdrop: (String) -> Unit,
    onLoadThumbnail: (BackdropItem) -> Bitmap?,
    onPickPhoto: () -> Unit,
    onDeleteCustom: (String) -> Unit,
    onStyleChange: ((StudioStyle) -> StudioStyle) -> Unit,
) {
    if (isWidgetPreview) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Widget Card Appearance",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Card Colour", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(78.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    items(WIDGET_CARD_COLOR_PRESETS) { argb ->
                        val selected = style.widgetCardColorArgb == argb
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(argb))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape,
                                )
                                .clickable { onStyleChange { it.copy(widgetCardColorArgb = argb) } },
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Card Opacity", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(78.dp))
                Slider(
                    value = style.widgetCardOpacity,
                    onValueChange = { v -> onStyleChange { it.copy(widgetCardOpacity = v) } },
                    valueRange = 0.0f..1.0f,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "${(style.widgetCardOpacity * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.width(38.dp),
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Surface(
                    onClick = onPickPhoto,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.size(50.dp, 74.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Add Photo", modifier = Modifier.size(18.dp))
                        Text("Photo", fontSize = 10.sp)
                    }
                }
            }
            items(backdrops, key = { it.id }) { item ->
                val thumb by produceState<Bitmap?>(initialValue = null, item.id) {
                    value = withContext(Dispatchers.IO) { onLoadThumbnail(item) }
                }
                val isSelected = item.id == selectedBackdropId
                Box(
                    modifier = Modifier
                        .size(50.dp, 74.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable { onSelectBackdrop(item.id) },
                ) {
                    if (thumb != null) {
                        Image(
                            bitmap = thumb!!.asImageBitmap(),
                            contentDescription = item.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    }
                    if (item is BackdropItem.CustomFile) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(2.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.65f))
                                .clickable { onDeleteCustom(item.id) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Delete", tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Brightness", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(68.dp))
            Slider(
                value = style.brightness,
                onValueChange = { v -> onStyleChange { it.copy(brightness = v) } },
                valueRange = -0.55f..0.25f,
                modifier = Modifier.weight(1f),
            )
            Text("${(style.brightness * 100).roundToInt()}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(34.dp))
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Blur", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(68.dp))
            Slider(
                value = style.blurRadius,
                onValueChange = { v -> onStyleChange { it.copy(blurRadius = v) } },
                valueRange = 0f..25f,
                modifier = Modifier.weight(1f),
            )
            Text("${style.blurRadius.roundToInt()}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(34.dp))
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Dark Hue", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(68.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(DARK_HUE_PRESETS) { argb ->
                    val selected = style.hueColorArgb == argb
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(argb))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.4f),
                                shape = CircleShape,
                            )
                            .clickable { onStyleChange { it.copy(hueColorArgb = argb) } },
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Hue Scrim", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(68.dp))
            Slider(
                value = style.scrimOpacity,
                onValueChange = { v -> onStyleChange { it.copy(scrimOpacity = v) } },
                valueRange = 0.0f..0.85f,
                modifier = Modifier.weight(1f),
            )
            Text("${(style.scrimOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(34.dp))
        }
    }
}
