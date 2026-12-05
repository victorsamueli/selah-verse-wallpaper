package church.rlcf.versewallpaper.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import church.rlcf.versewallpaper.data.DownloadState
import church.rlcf.versewallpaper.data.PlanData
import church.rlcf.versewallpaper.data.PlanId
import church.rlcf.versewallpaper.data.VerseItem
import kotlin.math.roundToInt

private enum class VerseFilter(val label: String) {
    ALL("All"),
    PROMISES("Promises"),
    COMMANDS("Commands"),
}

@Composable
fun LibraryScreen(
    uiState: MainUiState,
    onSelectPlan: (PlanId) -> Unit,
    onDownloadPlan: (PlanData) -> Unit,
    onDeletePlan: (PlanId) -> Unit,
    onScrimChanged: (Float) -> Unit,
    onFontScaleChanged: (Float) -> Unit,
    onSelectVerse: (VerseItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    var filter by remember { mutableStateOf(VerseFilter.ALL) }
    var query by remember { mutableStateOf("") }

    val verses = remember(uiState.activePlan, filter, query) {
        val base = uiState.activePlan?.verses.orEmpty()
        base.filter { v ->
            val matchesType = when (filter) {
                VerseFilter.ALL -> true
                VerseFilter.PROMISES -> v.verseType.equals("PRO", ignoreCase = true)
                VerseFilter.COMMANDS -> v.verseType.equals("CMD", ignoreCase = true)
            }
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                v.reference.lowercase().contains(q) ||
                v.text.lowercase().contains(q) ||
                v.date.contains(q)
            matchesType && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "2026 RLCF Verse Plans",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Select your plan and download its AI cosmos artwork package for offline switching.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        items(uiState.planStatuses, key = { it.plan.id }) { status ->
            val planId = PlanId.fromSlug(status.plan.id)
            val isSelected = uiState.prefs.selectedPlan == planId
            val dlState = uiState.downloadStates[planId]

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    else MaterialTheme.colorScheme.surface,
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectPlan(planId) },
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { onSelectPlan(planId) },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = status.plan.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "${status.plan.verses.size} weekly verses · ${
                                    if (status.isDownloaded) "Offline (${status.downloadedMb})" else "Starter backdrop only"
                                }",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (status.isDownloaded) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Downloaded",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            IconButton(onClick = { onDeletePlan(planId) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete downloaded artworks",
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onDownloadPlan(status.plan) },
                                enabled = dlState !is DownloadState.Downloading,
                            ) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Get Pack")
                            }
                        }
                    }

                    if (dlState is DownloadState.Downloading) {
                        LinearProgressIndicator(
                            progress = { dlState.progress },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = dlState.message,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else if (dlState is DownloadState.Error) {
                        Text(
                            text = dlState.message,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }

        // Typography & Scrim Appearance Controls
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Wallpaper Style",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Backdrop Scrim Darkness: ${(uiState.prefs.scrimOpacity * 100).roundToInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Slider(
                        value = uiState.prefs.scrimOpacity,
                        onValueChange = onScrimChanged,
                        valueRange = 0.15f..0.80f,
                    )
                    Text(
                        text = "Verse Font Size: ${(uiState.prefs.fontScale * 100).roundToInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Slider(
                        value = uiState.prefs.fontScale,
                        onValueChange = onFontScaleChanged,
                        valueRange = 0.80f..1.35f,
                    )
                }
            }
        }

        // Week Browser Header + Search & Filters
        item {
            Text(
                text = "Browse All Weeks (${verses.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search verse, reference, or date…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VerseFilter.entries.forEach { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f.label) },
                    )
                }
            }
        }

        items(verses, key = { it.id }) { verse ->
            val isPreviewing = uiState.previewVerse?.id == verse.id
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isPreviewing) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    else MaterialTheme.colorScheme.surface,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectVerse(verse) },
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Week ${verse.weekNumber} · ${verse.date}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = verse.typeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    Text(
                        text = verse.reference,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = verse.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
