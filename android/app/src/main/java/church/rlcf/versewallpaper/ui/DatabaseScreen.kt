package church.rlcf.versewallpaper.ui

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import church.rlcf.versewallpaper.data.VerseItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DatabaseScreen(
    uiState: MainUiState,
    onSelectList: (String) -> Unit,
    onSelectVerse: (VerseItem) -> Unit,
    onCreateCustomDatabase: (String) -> Unit,
    onImportDelimitedUri: (String, Uri) -> Unit,
    onDeleteCustomDatabase: (String) -> Unit,
    onDeleteCustomVerse: (listId: String, verseId: String) -> Unit,
    onOpenQuickSave: (rawText: String?, showPasteBox: Boolean) -> Unit,
    sampleCsvProvider: () -> String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf("All") }

    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var importListName by remember { mutableStateOf("Imported Database") }
    var showNewDbDialog by remember { mutableStateOf(false) }
    var newDbName by remember { mutableStateOf("") }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            importListName = "Imported Database"
            pendingImportUri = uri
        }
    }

    val activeList = uiState.activeList
    val allTags = remember(activeList) {
        val tags = mutableListOf("All")
        val verses = activeList?.verses.orEmpty()
        if (verses.any { it.verseType.equals("PRO", ignoreCase = true) }) tags += "Promises"
        if (verses.any { it.verseType.equals("CMD", ignoreCase = true) }) tags += "Commands"
        tags += verses.flatMap { it.tags }.distinct().sorted()
        tags.distinct()
    }

    val filteredVerses = remember(activeList, selectedTag, query) {
        val base = activeList?.verses.orEmpty()
        base.filter { v ->
            val matchesTag = when (selectedTag) {
                "All" -> true
                "Promises" -> v.verseType.equals("PRO", ignoreCase = true)
                "Commands" -> v.verseType.equals("CMD", ignoreCase = true)
                else -> v.tags.any { it.equals(selectedTag, ignoreCase = true) }
            }
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                v.reference.lowercase().contains(q) ||
                v.text.lowercase().contains(q) ||
                v.tags.any { it.lowercase().contains(q) } ||
                "week ${v.weekNumber}".contains(q)
            matchesTag && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Scripture Database",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Use 2026 plans or create your own Custom Database—paste verses, import CSV/TSV, or Share straight from any Bible app.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Button(onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        val clip = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
                        onOpenQuickSave(clip?.takeIf { it.isNotBlank() }, true)
                    }) {
                        Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Paste Verse")
                    }
                }
                item {
                    OutlinedButton(onClick = { onOpenQuickSave(null, false) }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Manual")
                    }
                }
                item {
                    OutlinedButton(onClick = {
                        filePicker.launch(arrayOf("text/*", "text/csv", "text/tab-separated-values", "*/*"))
                    }) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Import CSV/TSV")
                    }
                }
                item {
                    OutlinedButton(onClick = {
                        newDbName = ""
                        showNewDbDialog = true
                    }) {
                        Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("New Database")
                    }
                }
                item {
                    AssistChip(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_SUBJECT, "selah_sample_verses.csv")
                                putExtra(Intent.EXTRA_TEXT, sampleCsvProvider())
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Sample CSV"))
                        },
                        label = { Text("Sample CSV") },
                        leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    )
                }
            }
        }

        // All Databases (Custom + Built-in RLCF)
        items(uiState.allLists, key = { it.id }) { list ->
            val isSelected = uiState.prefs.selectedListId == list.id
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    else MaterialTheme.colorScheme.surface,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedTag = "All"
                        onSelectList(list.id)
                    },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = {
                            selectedTag = "All"
                            onSelectList(list.id)
                        },
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (list.isCustom) list.label else "${list.label} · RLCF 2026",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "${list.verses.size} verses · ${if (list.isCustom) "Custom database" else "Weekly 2026 plan"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (list.isCustom) {
                        IconButton(onClick = { onDeleteCustomDatabase(list.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete custom database")
                        }
                    }
                }
            }
        }

        // Search & Tag Filters
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Verses in ${activeList?.label ?: "Database"} (${filteredVerses.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search verse, reference, tag, or week #…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            LazyRow(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(allTags) { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = { selectedTag = tag },
                        label = { Text(tag) },
                    )
                }
            }
        }

        items(filteredVerses, key = { it.id }) { verse ->
            val isActive = uiState.activeVerse?.id == verse.id
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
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
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = verse.weekBadgeText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (activeList?.isCustom == true) {
                            IconButton(
                                onClick = { onDeleteCustomVerse(activeList.id, verse.id) },
                                modifier = Modifier.size(24.dp),
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete verse", modifier = Modifier.size(16.dp))
                            }
                        }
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
                    if (verse.tags.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            verse.tags.forEach { tag ->
                                SuggestionChip(
                                    onClick = { selectedTag = tag },
                                    label = { Text("#$tag", style = MaterialTheme.typography.labelSmall) },
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    // Dialog: Name imported CSV/TSV database
    pendingImportUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingImportUri = null },
            title = { Text("Import CSV / TSV Database") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Columns supported: verse, reference, tags, translation (optional).",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = importListName,
                        onValueChange = { importListName = it },
                        label = { Text("Database Name") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onImportDelimitedUri(importListName, uri)
                    pendingImportUri = null
                }) { Text("Import") }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportUri = null }) { Text("Cancel") }
            },
        )
    }

    // Dialog: New empty custom database
    if (showNewDbDialog) {
        AlertDialog(
            onDismissRequest = { showNewDbDialog = false },
            title = { Text("Create Custom Database") },
            text = {
                OutlinedTextField(
                    value = newDbName,
                    onValueChange = { newDbName = it },
                    label = { Text("Database Name (e.g. Daily Peace)") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newDbName.isNotBlank()) {
                        onCreateCustomDatabase(newDbName)
                    }
                    showNewDbDialog = false
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewDbDialog = false }) { Text("Cancel") }
            },
        )
    }
}
