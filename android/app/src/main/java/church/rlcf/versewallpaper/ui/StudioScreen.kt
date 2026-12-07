package church.rlcf.versewallpaper.ui

import android.graphics.Bitmap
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.FormatAlignJustify
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import church.rlcf.versewallpaper.data.BackdropItem
import church.rlcf.versewallpaper.data.OutputMode
import church.rlcf.versewallpaper.data.StudioStyle
import church.rlcf.versewallpaper.data.VerseAlignment
import church.rlcf.versewallpaper.data.VerseFont
import church.rlcf.versewallpaper.data.VerticalZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.roundToInt

private enum class StudioDockTab {
    FONTS,
    TYPOGRAPHY,
    BACKDROP,
    COLOR,
    ADJUST,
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
    onResetPin: () -> Unit,
    onApplyOutput: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(StudioDockTab.BACKDROP) }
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
                // Widget preview over subtle ambient wallpaper backdrop so card opacity is visible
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

        // Studio Control Tray (mirrors the 5-icon inspiration layout)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(198.dp),
        ) {
            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                when (activeTab) {
                    StudioDockTab.FONTS -> FontsTray(
                        selected = style.font,
                        onSelect = { f -> onStyleChange { it.copy(font = f) } },
                    )
                    StudioDockTab.TYPOGRAPHY -> TypographyTray(
                        style = style,
                        onStyleChange = onStyleChange,
                    )
                    StudioDockTab.BACKDROP -> BackdropAndPositionTray(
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
                    StudioDockTab.COLOR -> ColorAndOpacityTray(
                        style = style,
                        isWidgetPreview = uiState.previewMode == StudioPreviewMode.WIDGET,
                        onStyleChange = onStyleChange,
                    )
                    StudioDockTab.ADJUST -> AdjustTray(
                        style = style,
                        onStyleChange = onStyleChange,
                    )
                }
            }
        }

        // 5-Icon Studio Dock Bar (Tt, AA, Backdrop/Pos, Color/Opacity, Adjust)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DockIconButton(
                selected = activeTab == StudioDockTab.FONTS,
                onClick = { activeTab = StudioDockTab.FONTS },
            ) {
                Text("Tt", fontSize = 18.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold)
            }
            DockIconButton(
                selected = activeTab == StudioDockTab.TYPOGRAPHY,
                onClick = { activeTab = StudioDockTab.TYPOGRAPHY },
            ) {
                Text("AA", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            DockIconButton(
                selected = activeTab == StudioDockTab.BACKDROP,
                onClick = { activeTab = StudioDockTab.BACKDROP },
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Backdrops & Position")
            }
            DockIconButton(
                selected = activeTab == StudioDockTab.COLOR,
                onClick = { activeTab = StudioDockTab.COLOR },
            ) {
                Icon(Icons.Rounded.Opacity, contentDescription = "Text Color & Opacity")
            }
            DockIconButton(
                selected = activeTab == StudioDockTab.ADJUST,
                onClick = { activeTab = StudioDockTab.ADJUST },
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = "Brightness, Blur & Dark Hue")
            }
        }
    }
}

@Composable
private fun DockIconButton(
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent,
        contentColor = if (selected) MaterialTheme.colorScheme.onSurface
        else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(38.dp),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@Composable
private fun FontsTray(
    selected: VerseFont,
    onSelect: (VerseFont) -> Unit,
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items(VerseFont.entries) { font ->
            val family = when (font) {
                VerseFont.SANS -> FontFamily.SansSerif
                VerseFont.SERIF -> FontFamily.Serif
                VerseFont.DISPLAY -> FontFamily.SansSerif
                VerseFont.MONO -> FontFamily.Monospace
                VerseFont.LIGHT -> FontFamily.SansSerif
            }
            val weight = when (font) {
                VerseFont.DISPLAY -> FontWeight.Bold
                VerseFont.LIGHT -> FontWeight.Light
                else -> FontWeight.Normal
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelect(font) }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.width(28.dp), contentAlignment = Alignment.CenterStart) {
                    if (selected == font) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Text(
                    text = font.label,
                    fontFamily = family,
                    fontWeight = weight,
                    fontSize = 16.sp,
                    color = if (selected == font) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TypographyTray(
    style: StudioStyle,
    onStyleChange: ((StudioStyle) -> StudioStyle) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Alignment row (Left, Center, Right, Justify)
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
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                    else Color.Transparent,
                ) {
                    Box(
                        modifier = Modifier.size(44.dp, 36.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(icon, contentDescription = align.label, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Line Height & Letter Spacing -/+ steppers (inspired by screenshot #4)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StepperControl(
                label = "Line Height (${String.format(Locale.US, "%.2f", style.lineHeightMultiplier)})",
                onMinus = { onStyleChange { it.copy(lineHeightMultiplier = (it.lineHeightMultiplier - 0.06f).coerceIn(0.95f, 1.65f)) } },
                onPlus = { onStyleChange { it.copy(lineHeightMultiplier = (it.lineHeightMultiplier + 0.06f).coerceIn(0.95f, 1.65f)) } },
                modifier = Modifier.weight(1f),
            )
            StepperControl(
                label = "Letter Spacing (${(style.letterSpacingEm * 100).roundToInt()})",
                onMinus = { onStyleChange { it.copy(letterSpacingEm = (it.letterSpacingEm - 0.015f).coerceIn(-0.02f, 0.18f)) } },
                onPlus = { onStyleChange { it.copy(letterSpacingEm = (it.letterSpacingEm + 0.015f).coerceIn(-0.02f, 0.18f)) } },
                modifier = Modifier.weight(1f),
            )
        }

        // Font Size slider
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Size", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(42.dp))
            Slider(
                value = style.fontScale,
                onValueChange = { v -> onStyleChange { it.copy(fontScale = v) } },
                valueRange = 0.75f..1.40f,
                modifier = Modifier.weight(1f),
            )
            Text(
                "${(style.fontScale * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.width(40.dp),
            )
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
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp),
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
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                )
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
private fun BackdropAndPositionTray(
    backdrops: List<BackdropItem>,
    selectedBackdropId: String,
    style: StudioStyle,
    onSelectBackdrop: (String) -> Unit,
    onLoadThumbnail: (BackdropItem) -> Bitmap?,
    onPickPhoto: () -> Unit,
    onDeleteCustom: (String) -> Unit,
    onStyleChange: ((StudioStyle) -> StudioStyle) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onPickPhoto,
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.size(54.dp, 82.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Add Photo", modifier = Modifier.size(20.dp))
                    Text("Photo", style = MaterialTheme.typography.labelSmall)
                }
            }

            if (backdrops.isNotEmpty()) {
                val selectedIdx = backdrops.indexOfFirst { it.id == selectedBackdropId }.coerceAtLeast(0)
                val halfMax = Int.MAX_VALUE / 2
                val startIndex = remember(backdrops.size) {
                    halfMax - (halfMax % backdrops.size) + selectedIdx
                }
                val listState = rememberLazyListState(initialFirstVisibleItemIndex = startIndex)
                LazyRow(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(
                        count = Int.MAX_VALUE,
                        key = { index -> index },
                    ) { index ->
                        val item = backdrops[index % backdrops.size]
                        val thumb by produceState<Bitmap?>(initialValue = null, item.id) {
                            value = withContext(Dispatchers.IO) { onLoadThumbnail(item) }
                        }
                        val isSelected = item.id == selectedBackdropId
                        Box(
                            modifier = Modifier
                                .size(54.dp, 82.dp)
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
            }
        }

        // Vertical Zone & Week Badge Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(VerticalZone.entries) { zone ->
                    FilterChip(
                        selected = style.verticalZone == zone,
                        onClick = { onStyleChange { it.copy(verticalZone = zone) } },
                        label = { Text(zone.label, fontSize = 11.sp) },
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Week #", style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.width(4.dp))
                Switch(
                    checked = style.showWeekBadge,
                    onCheckedChange = { checked -> onStyleChange { it.copy(showWeekBadge = checked) } },
                )
            }
        }
    }
}

@Composable
private fun ColorAndOpacityTray(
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
        Text("Text Color", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(TEXT_COLOR_PRESETS) { argb ->
                val selected = style.textColorArgb == argb
                Box(
                    modifier = Modifier
                        .size(34.dp)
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Text Opacity", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(96.dp))
            Slider(
                value = style.textOpacity,
                onValueChange = { v -> onStyleChange { it.copy(textOpacity = v) } },
                valueRange = 0.35f..1.0f,
                modifier = Modifier.weight(1f),
            )
            Text("${(style.textOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(38.dp))
        }
        if (isWidgetPreview) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Card Opacity", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(96.dp))
                Slider(
                    value = style.widgetCardOpacity,
                    onValueChange = { v -> onStyleChange { it.copy(widgetCardOpacity = v) } },
                    valueRange = 0.0f..1.0f,
                    modifier = Modifier.weight(1f),
                )
                Text("${(style.widgetCardOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(38.dp))
            }
        }
    }
}

@Composable
private fun AdjustTray(
    style: StudioStyle,
    onStyleChange: ((StudioStyle) -> StudioStyle) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Brightness", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(72.dp))
            Slider(
                value = style.brightness,
                onValueChange = { v -> onStyleChange { it.copy(brightness = v) } },
                valueRange = -0.55f..0.25f,
                modifier = Modifier.weight(1f),
            )
            Text("${(style.brightness * 100).roundToInt()}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(34.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Blur", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(72.dp))
            Slider(
                value = style.blurRadius,
                onValueChange = { v -> onStyleChange { it.copy(blurRadius = v) } },
                valueRange = 0f..25f,
                modifier = Modifier.weight(1f),
            )
            Text("${style.blurRadius.roundToInt()}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(34.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Dark Hue", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(72.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(DARK_HUE_PRESETS) { argb ->
                    val selected = style.hueColorArgb == argb
                    Box(
                        modifier = Modifier
                            .size(26.dp)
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
            Text("Hue Scrim", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(72.dp))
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
