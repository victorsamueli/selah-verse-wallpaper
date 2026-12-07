package church.rlcf.versewallpaper.ui

import android.app.TimePickerDialog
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import church.rlcf.versewallpaper.data.ScheduleCadence
import church.rlcf.versewallpaper.data.ScheduleConfig
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val SUNDAY_FIRST_DAYS = listOf(
    DayOfWeek.SUNDAY,
    DayOfWeek.MONDAY,
    DayOfWeek.TUESDAY,
    DayOfWeek.WEDNESDAY,
    DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY,
    DayOfWeek.SATURDAY,
)

@Composable
fun ScheduleScreen(
    uiState: MainUiState,
    onToggleAutoSwitch: (Boolean) -> Unit,
    onUpdateScheduleConfig: (ScheduleConfig) -> Unit,
    onApplyNow: () -> Unit,
    onDownloadPack: (PlanData) -> Unit,
    onDeletePack: (PlanId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val schedule = uiState.prefs.scheduleConfig
    val powerManager = remember(context) {
        context.getSystemService(Context.POWER_SERVICE) as PowerManager
    }
    val isBatteryUnrestricted = remember(context, uiState.prefs.autoSwitchEnabled) {
        powerManager.isIgnoringBatteryOptimizations(context.packageName)
    }

    val formattedTime = remember(schedule.hour, schedule.minute) {
        LocalTime.of(schedule.hour.coerceIn(0, 23), schedule.minute.coerceIn(0, 59))
            .format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Wallpaper & Widget Schedule",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Choose when Selah automatically refreshes your Lock Screen, Home Screen, and Widget with the next verse.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Auto-Change Cadence & Time Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Automatic Rotation",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = if (uiState.prefs.autoSwitchEnabled) {
                                "Next update: ${uiState.nextTriggerFormatted}"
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

                Text(
                    text = "Frequency",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ScheduleCadence.entries.forEachIndexed { idx, cadence ->
                        SegmentedButton(
                            selected = schedule.cadence == cadence,
                            onClick = { onUpdateScheduleConfig(schedule.copy(cadence = cadence)) },
                            enabled = uiState.prefs.autoSwitchEnabled,
                            shape = SegmentedButtonDefaults.itemShape(idx, ScheduleCadence.entries.size),
                        ) {
                            Text(cadence.label, fontSize = 13.sp, maxLines = 1)
                        }
                    }
                }

                if (schedule.cadence == ScheduleCadence.WEEKLY) {
                    Text(
                        text = "Change Day",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(SUNDAY_FIRST_DAYS) { day ->
                            FilterChip(
                                selected = schedule.dayOfWeek == day,
                                onClick = {
                                    onUpdateScheduleConfig(schedule.copy(dayOfWeekValue = day.value))
                                },
                                enabled = uiState.prefs.autoSwitchEnabled,
                                label = {
                                    Text(day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH))
                                },
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Change Time",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    OutlinedButton(
                        enabled = uiState.prefs.autoSwitchEnabled,
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, selectedHour, selectedMinute ->
                                    onUpdateScheduleConfig(
                                        schedule.copy(hour = selectedHour, minute = selectedMinute)
                                    )
                                },
                                schedule.hour,
                                schedule.minute,
                                false,
                            ).show()
                        },
                    ) {
                        Icon(Icons.Rounded.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pick Time")
                    }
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

        Button(
            onClick = onApplyNow,
            enabled = !uiState.isApplying,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                if (uiState.isApplying) "Applying..."
                else "Apply Active Verse Now (${uiState.prefs.target.label})"
            )
        }

        // Optional Extra Wallpaper Packs
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Optional Extra Wallpaper Packs",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Download full archival verse backdrops from GitHub when offline high-resolution images are needed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "Downloaded",
                                tint = MaterialTheme.colorScheme.primary,
                            )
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

        Spacer(Modifier.height(10.dp))
    }
}
