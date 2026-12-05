package church.rlcf.versewallpaper.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import church.rlcf.versewallpaper.data.DownloadState
import church.rlcf.versewallpaper.data.WallpaperTarget

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    uiState: MainUiState,
    onTargetSelected: (WallpaperTarget) -> Unit,
    onApplyNow: () -> Unit,
    onToggleAutoSwitch: (Boolean) -> Unit,
    onResetToCurrentWeek: () -> Unit,
    onNavigateToLibrary: () -> Unit,
    onDownloadActivePlan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showClockGuide by remember { mutableStateOf(false) }

    val activeStatus = uiState.planStatuses.firstOrNull {
        it.plan.id == uiState.prefs.selectedPlan.slug
    }
    val activeDownload = uiState.downloadStates[uiState.prefs.selectedPlan]
    val powerManager = remember(context) {
        context.getSystemService(Context.POWER_SERVICE) as PowerManager
    }
    val isBatteryUnrestricted = remember(context, uiState.prefs.autoSwitchEnabled) {
        powerManager.isIgnoringBatteryOptimizations(context.packageName)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = uiState.prefs.selectedPlan.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = if (uiState.isPreviewCustomWeek) {
                        "Previewing Week ${uiState.previewVerse?.weekNumber ?: ""}"
                    } else {
                        "This Week's Memory Verse"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (uiState.isPreviewCustomWeek) {
                    IconButton(onClick = onResetToCurrentWeek) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = "Back to this week",
                        )
                    }
                }
                IconButton(onClick = { showClockGuide = !showClockGuide }) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = "Toggle lock-screen clock safe-zone guide",
                        tint = if (showClockGuide) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Banner if active plan package isn't downloaded yet
        if (activeStatus != null && !activeStatus.isDownloaded) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                ),
                shape = RoundedCornerShape(16.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Using starter backdrop",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = if (activeDownload is DownloadState.Downloading) {
                                activeDownload.message
                            } else {
                                "Download ${activeStatus.plan.label} artworks for all weekly backgrounds."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onDownloadActivePlan,
                        enabled = activeDownload !is DownloadState.Downloading,
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Download")
                    }
                }
            }
        }

        // 9:16 Phone Preview Frame
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.54f)
                    .aspectRatio(9f / 16f)
                    .clip(RoundedCornerShape(28.dp))
                    .border(2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                val bmp = uiState.previewBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = uiState.previewVerse?.reference ?: "Wallpaper preview",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                }

                // Optional mock lock-screen clock overlay so user sees safe-zone clearance
                if (showClockGuide) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 24.dp, bottom = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "12:00",
                                style = MaterialTheme.typography.displayMedium,
                                color = Color.White.copy(alpha = 0.82f),
                                fontWeight = FontWeight.Light,
                            )
                            Text(
                                text = "Sun, Dec 6",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.78f),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(72.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White.copy(alpha = 0.5f)),
                        )
                    }
                }
            }
        }

        // Target Selector (Lock / Home / Both)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Wallpaper Target",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                WallpaperTarget.entries.forEachIndexed { index, target ->
                    SegmentedButton(
                        selected = uiState.prefs.target == target,
                        onClick = { onTargetSelected(target) },
                        shape = SegmentedButtonDefaults.itemShape(index, WallpaperTarget.entries.size),
                    ) {
                        Text(target.label, maxLines = 1)
                    }
                }
            }
        }

        // Primary Apply Button
        Button(
            onClick = onApplyNow,
            enabled = !uiState.isApplying && uiState.previewVerse != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            if (uiState.isApplying) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(Modifier.width(10.dp))
                Text("Applying…")
            } else {
                Icon(Icons.Rounded.Wallpaper, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Apply to ${uiState.prefs.target.label}")
            }
        }

        // Sunday 12:00 AM Auto-Switch Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Auto-change every Sunday 12:00 AM",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = if (uiState.prefs.autoSwitchEnabled) {
                                "Next switch: ${uiState.nextSundayFormatted}"
                            } else {
                                "Paused — manual apply only"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = uiState.prefs.autoSwitchEnabled,
                        onCheckedChange = onToggleAutoSwitch,
                    )
                }

                if (uiState.prefs.autoSwitchEnabled && (!uiState.canScheduleExactAlarms || !isBatteryUnrestricted)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (!uiState.canScheduleExactAlarms && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            AssistChip(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                    context.startActivity(intent)
                                },
                                label = { Text("Allow Exact Alarm") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Alarm, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                            )
                        }
                        if (!isBatteryUnrestricted) {
                            AssistChip(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                    context.startActivity(intent)
                                },
                                label = { Text("Unrestricted Battery") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.BatterySaver, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
    }
}
