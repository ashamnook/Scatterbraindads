package app.dadsidekick.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.ActivityNotFoundException
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.dadsidekick.capture.Capture
import app.dadsidekick.capture.ItemFactory
import app.dadsidekick.data.Item
import app.dadsidekick.parse.DateReader
import app.dadsidekick.parse.DueFormatter
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * The whole app for now: what to do, by when, and one big record button.
 * Tap the box to tick an item off (with Undo); tap the item to fix its wording or time.
 */
@Composable
fun HomeScreen(vm: HomeViewModel) {
    val rows by vm.rows.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<Item?>(null) }

    val speech = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val text = Capture.textFrom(result.resultCode, result.data) ?: return@rememberLauncherForActivityResult
        vm.addSpoken(text) { item ->
            scope.launch {
                val r = snackbar.showSnackbar(
                    message = "Added: ${ItemFactory.summary(item)}",
                    actionLabel = "Edit",
                    duration = SnackbarDuration.Long,
                )
                if (r == SnackbarResult.ActionPerformed) editing = item
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            RecordButton(onClick = {
                try {
                    speech.launch(Capture.speechIntent())
                } catch (e: ActivityNotFoundException) {
                    scope.launch { snackbar.showSnackbar("Voice input isn't available on this phone.") }
                }
            })
        },
    ) { padding ->
        if (rows.isEmpty()) {
            EmptyState(Modifier.padding(padding))
        } else {
            LazyColumn(contentPadding = padding) {
                item {
                    Text(
                        "To do",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                    )
                }
                items(rows, key = { it.item.id }) { row ->
                    ItemRow(
                        row = row,
                        onTick = {
                            vm.setDone(row.item.id, true)
                            scope.launch {
                                val r = snackbar.showSnackbar(
                                    message = "Done: ${row.item.text}",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short,
                                )
                                if (r == SnackbarResult.ActionPerformed) vm.setDone(row.item.id, false)
                            }
                        },
                        onOpen = { editing = row.item },
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    editing?.let { item ->
        EditDialog(
            item = item,
            onDismiss = { editing = null },
            onSave = { vm.save(it); editing = null },
            onDelete = { vm.delete(item.id); editing = null },
        )
    }
}

@Composable
private fun RecordButton(onClick: () -> Unit) {
    Surface(tonalElevation = 3.dp) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(36.dp),
            contentPadding = PaddingValues(horizontal = 24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(16.dp)
                .height(72.dp),
        ) {
            Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(12.dp))
            Text("Record", style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(
            "Nothing to do right now.\n\nTap Record and say what's on your mind, like “physio Thursday 3pm” or “nappies by Friday”.",
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun ItemRow(row: HomeRow, onTick: () -> Unit, onOpen: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Edit", onClick = onOpen)
            .heightIn(min = 64.dp)
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Checkbox(
            checked = false,
            onCheckedChange = { onTick() },
            modifier = Modifier.semantics { contentDescription = "Mark done: ${row.item.text}" },
        )
        Column(Modifier.weight(1f).padding(start = 4.dp, end = 8.dp)) {
            Text(row.item.text, style = MaterialTheme.typography.titleMedium)
            row.dueLabel?.let { label ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val colour = if (row.overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    if (row.overdue) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = colour, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        if (row.overdue) "Overdue · $label" else label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colour,
                    )
                }
            }
        }
    }
}

@Composable
private fun EditDialog(item: Item, onDismiss: () -> Unit, onSave: (Item) -> Unit, onDelete: () -> Unit) {
    val context = LocalContext.current
    var text by remember(item.id) { mutableStateOf(item.text) }
    var due by remember(item.id) { mutableStateOf(ItemFactory.dueLocal(item)) }
    var hasTime by remember(item.id) { mutableStateOf(item.hasTime) }

    fun pickDate() {
        val start = due?.toLocalDate() ?: LocalDate.now()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val time = if (hasTime) due?.toLocalTime() ?: DateReader.DATE_ONLY_TIME else DateReader.DATE_ONLY_TIME
                due = LocalDate.of(year, month + 1, dayOfMonth).atTime(time)
            },
            start.year, start.monthValue - 1, start.dayOfMonth,
        ).show()
    }

    fun pickTime() {
        val current = due
        val startHour = if (current != null && hasTime) current.hour else LocalDateTime.now().plusHours(1).hour
        val startMinute = if (current != null && hasTime) current.minute else 0
        TimePickerDialog(
            context,
            { _, hour, minute ->
                val now = LocalDateTime.now()
                val date = due?.toLocalDate()
                    ?: if (now.toLocalDate().atTime(hour, minute).isAfter(now)) now.toLocalDate() else now.toLocalDate().plusDays(1)
                due = date.atTime(hour, minute)
                hasTime = true
            },
            startHour, startMinute, DateFormat.is24HourFormat(context),
        ).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("What") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    due?.let { "Due ${DueFormatter.label(it, hasTime, LocalDateTime.now())}" } ?: "No due date",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = ::pickDate) { Text("Date") }
                    TextButton(onClick = ::pickTime) { Text("Time") }
                    if (due != null) {
                        TextButton(onClick = { due = null; hasTime = false }) { Text("Clear") }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val d = due
                onSave(
                    item.copy(
                        text = text.trim().ifEmpty { item.text },
                        dueAt = d?.let(ItemFactory::toMillis),
                        hasTime = d != null && hasTime,
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDelete) { Text("Delete") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}
