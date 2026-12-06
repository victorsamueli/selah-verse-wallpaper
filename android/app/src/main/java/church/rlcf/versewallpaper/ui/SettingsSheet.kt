package church.rlcf.versewallpaper.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import church.rlcf.versewallpaper.data.DownloadState
import church.rlcf.versewallpaper.data.PlanData
import church.rlcf.versewallpaper.data.PlanId
import church.rlcf.versewallpaper.data.WallpaperTarget

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    uiState: MainUiState,
    onDismiss: () -> Unit,
    onTargetSelected: (WallpaperTarget) -> Unit,
    onToggleAutoSwitch: (Boolean) -> Unit,
    onPinWidget: () -> Unit,
    onDownloadPack: (PlanData) -> Unit,
    onDeletePack: (PlanId) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val powerManager = remember(context) {
        context.getSystemService(Context.POWER_SERVICE) as PowerManager
    }
    val isBatteryUnrestricted = remember(context, uiState.prefs.autoSwitchEnabled) {
        powerManager.isIgnoringBatteryOptimizations(context.packageName)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Schedule & Output Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )

            // Wallpaper Target
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Wallpaper Target",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        WallpaperTarget.entries.forEachIndexed { idx, target ->
                            SegmentedButton(
                                selected = uiState.prefs.target == target,
                                onClick = { onTargetSelected(target) },
                                shape = SegmentedButtonDefaults.itemShape(idx, WallpaperTarget.entries.size),
                            ) {
                                Text(target.label, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Pin Widget Shortcut
            Button(
                onClick = onPinWidget,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (uiState.hasPlacedWidgets) "Add Another Home Widget" else "Add Selah Widget to Home Screen")
            }

            // Sunday 12:00 AM Auto-Switch
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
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

            // Optional Extra Wallpaper Packs
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Optional Extra Wallpaper Packs",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    uiState.packStatuses.forEach { status ->
                        val planId = PlanId.fromSlug(status.plan.id)
                        val dlState = uiState.downloadStates[planId]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(status.plan.label, style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = if (status.isDownloaded) "Downloaded (${status.downloadedMb})"
                                    else "${status.plan.verses.size} extra backdrops",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (status.isDownloaded) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Downloaded", tint = MaterialTheme.colorScheme.primary)
                                IconButton(onClick = { onDeletePack(planId) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete extra pack")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { onDownloadPack(status.plan) },
                                    enabled = dlState !is DownloadState.Downloading,
                                ) {
                                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Get")
                                }
                            }
                        }
                        if (dlState is DownloadState.Downloading) {
                            LinearProgressIndicator(
                                progress = { dlState.progress },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
