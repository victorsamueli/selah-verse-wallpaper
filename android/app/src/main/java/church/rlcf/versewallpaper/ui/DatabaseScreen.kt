package church.rlcf.versewallpaper.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import church.rlcf.versewallpaper.data.PlanData
import church.rlcf.versewallpaper.data.VerseItem
import church.rlcf.versewallpaper.data.VerseRepository

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DatabaseScreen(
    uiState: MainUiState,
    onSelectList: (String) -> Unit,
    onAddCuratedList: (String) -> Unit,
    onRemoveCuratedList: (String) -> Unit,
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
    var showCuratedCatalog by remember { mutableStateOf(false) }
    var previewCsvPlan by remember { mutableStateOf<PlanData?>(null) }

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
                text = "Add predefined curated lists (read-only) or build your own Custom Databases—paste, import CSV/TSV, or Share from any Bible app.",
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

        // Predefined Curated Lists Catalog Entry Card
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showCuratedCatalog = true },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.LibraryBooks,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Predefined Curated Lists",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Preview CSV & add RLCF 2027 & 2026 plans (${uiState.curatedPlans.size} available)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedButton(onClick = { showCuratedCatalog = true }) {
                        Text("Browse")
                    }
                }
            }
        }

        // Your Databases (only user-added curated lists + user custom databases)
        item {
            Text(
                text = "Your Databases (${uiState.visibleLists.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
        }

        if (uiState.visibleLists.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "No databases added yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Browse Predefined Curated Lists above or create your own Custom Database to start memorizing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        items(uiState.visibleLists, key = { it.id }) { list ->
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
                            text = if (list.isCustom) list.label else "${list.label} · RLCF ${list.year}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "${list.verses.size} verses · ${if (list.isCustom) "Custom database" else "Curated · Read-only"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (list.isCustom) {
                        IconButton(onClick = { onDeleteCustomDatabase(list.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete custom database")
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Read-only curated list",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        IconButton(onClick = { onRemoveCuratedList(list.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete curated database")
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

    // Dialog: Predefined Curated Lists Catalog
    if (showCuratedCatalog) {
        AlertDialog(
            onDismissRequest = { showCuratedCatalog = false },
            title = { Text("Predefined Curated Lists") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Inspect any list's CSV or add it to Your Databases below. Predefined verses are read-only and cannot be modified.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    uiState.curatedPlans.forEach { plan ->
                        val isAdded = plan.id in uiState.prefs.addedCuratedIds
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            ),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "${plan.label} · RLCF ${plan.year}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${plan.verses.size} verses · Read-only curated plan",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = { previewCsvPlan = plan },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("View CSV", fontSize = 12.sp, maxLines = 1)
                                    }
                                    if (!isAdded) {
                                        Button(
                                            onClick = {
                                                selectedTag = "All"
                                                onAddCuratedList(plan.id)
                                                showCuratedCatalog = false
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Add", fontSize = 12.sp, maxLines = 1)
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = {
                                                selectedTag = "All"
                                                onSelectList(plan.id)
                                                showCuratedCatalog = false
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text("Open", fontSize = 12.sp, maxLines = 1)
                                        }
                                        IconButton(onClick = { onRemoveCuratedList(plan.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove curated database")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCuratedCatalog = false }) { Text("Close") }
            },
        )
    }

    // Dialog: Read-Only CSV Preview for a Curated List
    previewCsvPlan?.let { plan ->
        val csvText = remember(plan.id) { VerseRepository.toCsvPreview(plan) }
        val isAdded = plan.id in uiState.prefs.addedCuratedIds
        AlertDialog(
            onDismissRequest = { previewCsvPlan = null },
            title = { Text("${plan.label} · CSV Preview") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${plan.verses.size} rows · Read-only curated CSV",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    HorizontalDivider()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                            .verticalScroll(rememberScrollState())
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        Text(
                            text = csvText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    selectedTag = "All"
                    if (!isAdded) {
                        onAddCuratedList(plan.id)
                    } else {
                        onSelectList(plan.id)
                    }
                    previewCsvPlan = null
                    showCuratedCatalog = false
                }) {
                    Text(if (isAdded) "Open Database" else "+ Add & Open")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("${plan.id}.csv", csvText))
                    }) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Copy")
                    }
                    TextButton(onClick = { previewCsvPlan = null }) { Text("Close") }
                }
            },
        )
    }
}
