package church.rlcf.versewallpaper.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import church.rlcf.versewallpaper.data.PlanData
import church.rlcf.versewallpaper.data.SharedVerseParser

/**
 * Unified dialog for:
 * - Pasting a verse copied from anywhere
 * - Receiving text shared directly from another Bible app (ACTION_SEND)
 * - Adding a manual custom verse into a chosen or newly created Custom Database
 */
@Composable
fun QuickSaveVerseDialog(
    initialRawText: String?,
    customDatabases: List<PlanData>,
    activeCustomDbId: String?,
    showPasteBox: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        targetDbId: String?,
        newDbName: String?,
        text: String,
        reference: String,
        tags: String,
        translation: String,
        applyImmediately: Boolean,
    ) -> Unit,
) {
    val parsedInitial = remember(initialRawText) {
        if (!initialRawText.isNullOrBlank()) SharedVerseParser.parse(initialRawText) else null
    }

    var rawPasteInput by remember { mutableStateOf(initialRawText.orEmpty()) }
    var verseText by remember { mutableStateOf(parsedInitial?.text.orEmpty()) }
    var reference by remember { mutableStateOf(parsedInitial?.reference.orEmpty()) }
    var translation by remember { mutableStateOf(parsedInitial?.translation.orEmpty().ifEmpty { "NASB" }) }
    var tags by remember { mutableStateOf("") }

    var createNewDb by remember { mutableStateOf(customDatabases.isEmpty()) }
    var selectedDbId by remember {
        mutableStateOf(
            activeCustomDbId?.takeIf { id -> customDatabases.any { it.id == id } }
                ?: customDatabases.firstOrNull()?.id
        )
    }
    var newDbName by remember { mutableStateOf("My Custom Database") }

    LaunchedEffect(initialRawText) {
        if (!initialRawText.isNullOrBlank()) {
            rawPasteInput = initialRawText
            val p = SharedVerseParser.parse(initialRawText)
            verseText = p.text
            reference = p.reference
            if (p.translation.isNotEmpty()) translation = p.translation
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when {
                    !initialRawText.isNullOrBlank() -> "Save Shared Verse"
                    showPasteBox -> "Paste Verse to Database"
                    else -> "Add Custom Verse"
                }
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (showPasteBox || !initialRawText.isNullOrBlank()) {
                    OutlinedTextField(
                        value = rawPasteInput,
                        onValueChange = { incoming ->
                            rawPasteInput = incoming
                            val p = SharedVerseParser.parse(incoming)
                            if (p.text.isNotEmpty()) verseText = p.text
                            if (p.reference.isNotEmpty()) reference = p.reference
                            if (p.translation.isNotEmpty()) translation = p.translation
                        },
                        label = { Text("Paste verse from Bible app or clipboard") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                OutlinedTextField(
                    value = verseText,
                    onValueChange = { verseText = it },
                    label = { Text("Verse Text") },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = reference,
                    onValueChange = { reference = it },
                    label = { Text("Reference (e.g. Psalm 23:1)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = translation,
                        onValueChange = { translation = it },
                        label = { Text("Translation") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f),
                    )
                    OutlinedTextField(
                        value = tags,
                        onValueChange = { tags = it },
                        label = { Text("Tags (peace, hope)") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f),
                    )
                }

                Text(
                    text = "Save into Custom Database",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(customDatabases, key = { it.id }) { db ->
                        FilterChip(
                            selected = !createNewDb && selectedDbId == db.id,
                            onClick = {
                                createNewDb = false
                                selectedDbId = db.id
                            },
                            label = { Text(db.label) },
                        )
                    }
                    item {
                        FilterChip(
                            selected = createNewDb,
                            onClick = { createNewDb = true },
                            label = { Text("+ New Database") },
                        )
                    }
                }
                if (createNewDb) {
                    OutlinedTextField(
                        value = newDbName,
                        onValueChange = { newDbName = it },
                        label = { Text("New Database Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    enabled = verseText.isNotBlank() && reference.isNotBlank(),
                    onClick = {
                        onSave(
                            if (createNewDb) null else selectedDbId,
                            if (createNewDb) newDbName else null,
                            verseText,
                            reference,
                            tags,
                            translation,
                            false,
                        )
                    },
                ) { Text("Save") }
                Button(
                    enabled = verseText.isNotBlank() && reference.isNotBlank(),
                    onClick = {
                        onSave(
                            if (createNewDb) null else selectedDbId,
                            if (createNewDb) newDbName else null,
                            verseText,
                            reference,
                            tags,
                            translation,
                            true,
                        )
                    },
                ) { Text("Save & Apply") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
