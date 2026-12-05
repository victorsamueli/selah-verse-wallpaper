package church.rlcf.versewallpaper.ui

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
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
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
import church.rlcf.versewallpaper.data.PlanData
import church.rlcf.versewallpaper.data.VerseItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ListsScreen(
    uiState: MainUiState,
    onSelectList: (String) -> Unit,
    onSelectVerse: (VerseItem) -> Unit,
    onCreateCustomList: (String) -> Unit,
    onImportDelimitedUri: (String, Uri) -> Unit,
    onDeleteCustomList: (String) -> Unit,
    onAddCustomVerse: (listId: String, text: String, reference: String, tags: String, translation: String) -> Unit,
    onDeleteCustomVerse: (listId: String, verseId: String) -> Unit,
    sampleCsvProvider: () -> String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf("All") }

    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var importListName by remember { mutableStateOf("Custom List") }
    var showNewListDialog by remember { mutableStateOf(false) }
    var newListName by remember { mutableStateOf("") }
    var showAddVerseDialog by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            importListName = "Imported Verses"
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
                text = "Verse Lists",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Built-in 2026 RLCF plans and your custom CSV/TSV lists.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    OutlinedButton(onClick = { showAddVerseDialog = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Verse")
                    }
                }
                item {
                    OutlinedButton(onClick = {
                        newListName = ""
                        showNewListDialog = true
                    }) {
                        Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("New List")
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

        // All Lists (Built-in RLCF + Custom)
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
                            text = "${list.verses.size} verses · ${if (list.isCustom) "Custom list" else "Weekly 2026 plan"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (list.isCustom) {
                        IconButton(onClick = { onDeleteCustomList(list.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete custom list")
                        }
                    }
                }
            }
        }

        // Search & Tag Filters
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Verses in ${activeList?.label ?: "List"} (${filteredVerses.size})",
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

    // Dialog: Name imported CSV/TSV list
    pendingImportUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingImportUri = null },
            title = { Text("Import CSV / TSV List") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Columns supported: verse, reference, tags, translation (optional).",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = importListName,
                        onValueChange = { importListName = it },
                        label = { Text("List Name") },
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

    // Dialog: New empty custom list
    if (showNewListDialog) {
        AlertDialog(
            onDismissRequest = { showNewListDialog = false },
            title = { Text("Create Custom List") },
            text = {
                OutlinedTextField(
                    value = newListName,
                    onValueChange = { newListName = it },
                    label = { Text("List Name (e.g. Peace & Comfort)") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newListName.isNotBlank()) {
                        onCreateCustomList(newListName)
                    }
                    showNewListDialog = false
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewListDialog = false }) { Text("Cancel") }
            },
        )
    }

    // Dialog: Add custom verse
    if (showAddVerseDialog) {
        var textInput by remember { mutableStateOf("") }
        var refInput by remember { mutableStateOf("") }
        var tagsInput by remember { mutableStateOf("") }
        var transInput by remember { mutableStateOf("NASB") }

        AlertDialog(
            onDismissRequest = { showAddVerseDialog = false },
            title = { Text("Add Custom Verse") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        label = { Text("Verse Text") },
                        minLines = 3,
                    )
                    OutlinedTextField(
                        value = refInput,
                        onValueChange = { refInput = it },
                        label = { Text("Reference (e.g. Psalm 23:1)") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = tagsInput,
                        onValueChange = { tagsInput = it },
                        label = { Text("Tags (e.g. peace, trust)") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = transInput,
                        onValueChange = { transInput = it },
                        label = { Text("Translation (optional)") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val targetId = activeList?.id ?: uiState.prefs.selectedListId
                    onAddCustomVerse(targetId, textInput, refInput, tagsInput, transInput)
                    showAddVerseDialog = false
                }) { Text("Add & Preview") }
            },
            dismissButton = {
                TextButton(onClick = { showAddVerseDialog = false }) { Text("Cancel") }
            },
        )
    }
}
