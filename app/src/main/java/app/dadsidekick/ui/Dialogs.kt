package app.dadsidekick.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import app.dadsidekick.data.Category
import app.dadsidekick.data.Household
import app.dadsidekick.data.InfoEntry
import app.dadsidekick.data.Item
import app.dadsidekick.data.Message
import app.dadsidekick.data.Role
import app.dadsidekick.data.Urgency

/**
 * A sheet pinned to the bottom of the screen, drawn inside the app's own window (not a separate
 * dialog window) so it always fits the phone. [content] scrolls; [footer] (the action buttons)
 * stays visible above the keyboard and the navigation bar. Back or a tap outside closes it.
 */
@Composable
fun BottomSheet(title: String, onDismiss: () -> Unit, footer: @Composable () -> Unit, content: @Composable () -> Unit) {
    BackHandler(onBack = onDismiss)
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x66000000))
            // Tap outside to close. Not a TalkBack element: Back and the Cancel/Close button do the same.
            .pointerInput(Unit) { detectTapGestures { onDismiss() } },
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = Palette.Card,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 24.dp)
                // Taps on the sheet itself must not close it.
                .pointerInput(Unit) { detectTapGestures { } }
                // TalkBack announces the sheet and keeps its reading inside it.
                .semantics { paneTitle = title; isTraversalGroup = true },
        ) {
            Column(Modifier.navigationBarsPadding().imePadding()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp),
                ) { content() }
                HorizontalDivider(color = Palette.Line)
                Box(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) { footer() }
            }
        }
    }
}

private val URGENCY_PLAN = mapOf(
    Urgency.WHENEVER to "add it to %s’s Sunday rundown. No pings.",
    Urgency.SOON to "nudge %s once, at a good moment.",
    Urgency.URGENT to "nudge %s now, and again before the deadline if it isn’t done.",
)

/**
 * Adding a task. The planner speaks or types it, picks urgency and checks the category;
 * the doer adds his own (no urgency). [onSpeak] fills the text from the speech recogniser.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddSheet(
    viewer: Role, household: Household, initialText: String,
    draftOf: (String) -> Draft, onSpeak: ((String) -> Unit) -> Unit,
    onSend: (Draft, Urgency?) -> Unit, onDismiss: () -> Unit,
) {
    val fromPlanner = viewer == Role.PLANNER
    var text by remember { mutableStateOf(initialText) }
    var urgency by remember { mutableStateOf(Urgency.SOON) }
    var categoryOverride by remember { mutableStateOf<Category?>(null) }
    val draft = remember(text) { if (text.isBlank()) null else draftOf(text) }
    val category = categoryOverride ?: draft?.category ?: if (fromPlanner) Category.OTHERS else Category.ME
    val accent = if (fromPlanner) Palette.Planner else Palette.Doer

    val title = if (fromPlanner) "What does ${household.doerName} need to do?" else "What needs doing, and when?"
    BottomSheet(title, onDismiss, footer = {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("Cancel") }
        Button(
            onClick = { draft?.let { onSend(it.copy(category = category), if (fromPlanner) urgency else null) } },
            enabled = draft != null,
            colors = ButtonDefaults.buttonColors(containerColor = accent.ring, contentColor = accent.ink),
            modifier = Modifier.weight(1f).heightIn(min = 52.dp),
        ) { Text(if (fromPlanner) "Send to ${household.doerName}" else "Add") }
    }
    }) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text, onValueChange = { text = it },
                label = { Text("Say or type it, e.g. “nappies by Friday”") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    draft?.let { onSend(it.copy(category = category), if (fromPlanner) urgency else null) }
                }),
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = { onSpeak { spoken -> text = spoken } },
                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(28.dp)).background(accent.tint),
            ) { Icon(Icons.Filled.Mic, contentDescription = "Speak it", tint = accent.ink) }
        }

        if (draft != null) {
            val preview = Item(text = draft.text, dueAt = draft.dueAt, hasTime = draft.hasTime)
            Text(
                "Reads as: “${draft.text}”" + (dueLabel(preview, System.currentTimeMillis())?.let { " · $it" } ?: " · no date"),
                style = MaterialTheme.typography.bodyMedium, color = Palette.Muted,
            )
            draft.info?.let { Text("Need to know added: $it", style = MaterialTheme.typography.bodyMedium, color = Palette.Muted) }
        }

        Text("For", style = MaterialTheme.typography.labelLarge, color = Palette.Muted)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.selectableGroup()) {
            Category.entries.forEach { c ->
                Pill(
                    categoryLabel(c, viewer, household).replaceFirstChar { it.uppercase() },
                    selected = c == category, swatch = Palette.category(c), icon = categoryIcon(c),
                    onClick = { categoryOverride = c },
                )
            }
        }

        if (fromPlanner) {
            Text("How urgent?", style = MaterialTheme.typography.labelLarge, color = Palette.Muted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.selectableGroup()) {
                Urgency.entries.forEach { u ->
                    Pill(urgencyLabel(u), selected = u == urgency, swatch = Palette.urgency(u), onClick = { urgency = u }, modifier = Modifier.weight(1f))
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Palette.Doer.tint.copy(alpha = 0.5f)).padding(12.dp),
            ) {
                Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = Palette.Doer.ink, modifier = Modifier.size(18.dp))
                Text(
                    "Parentoo will " + URGENCY_PLAN.getValue(urgency).format(household.doerName),
                    style = MaterialTheme.typography.bodyMedium, color = Palette.Doer.ink,
                )
            }
        }
    }
}

private val ASKS = listOf("Which brand?", "How many?", "By when exactly?", "Can it wait?")

/** A task's details: Need to know, the question thread, quick questions, and done. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailSheet(
    item: Item, messages: List<Message>, viewer: Role, household: Household, nowMillis: Long,
    onAsk: (String) -> Unit, onDone: () -> Unit, onDelete: () -> Unit, onDismiss: () -> Unit,
) {
    val sw = Palette.category(item.category)
    BottomSheet(item.text, onDismiss, footer = {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        val canDelete = (viewer == Role.PLANNER) == item.fromPlanner
        if (canDelete) TextButton(onClick = onDelete) { Text("Delete", color = Palette.Overdue.ink) }
        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("Close") }
        if (!item.done && viewer == Role.DOER) {
            Button(
                onClick = onDone,
                colors = ButtonDefaults.buttonColors(containerColor = Palette.Doer.ring, contentColor = Palette.Doer.ink),
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
            ) { Text("Mark done") }
        }
    }
    }) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            IconBubble(categoryIcon(item.category), sw, 52)
            Column {
                Text(item.text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                val who = when {
                    viewer == Role.DOER && item.fromPlanner -> "From ${household.plannerName}"
                    viewer == Role.PLANNER && item.fromPlanner -> "Sent to ${household.doerName}"
                    else -> "Yours"
                }
                val bits = listOfNotNull(who, item.urgency?.let(::urgencyLabel), dueLabel(item, nowMillis)?.let { "by $it" })
                Text(bits.joinToString(" · "), style = MaterialTheme.typography.bodyMedium, color = Palette.Muted)
            }
        }
        item.info?.let {
            Text(
                "Need to know: $it",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color_Note).padding(12.dp),
            )
        }
        messages.forEach { m ->
            val mine = (viewer == Role.PLANNER) == m.fromPlanner
            val bubble = if (m.fromPlanner) Palette.Planner else Palette.Doer
            val name = if (mine) "You" else if (m.fromPlanner) household.plannerName else household.doerName
            Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                Text(
                    "$name: ${m.text}",
                    style = MaterialTheme.typography.bodyMedium, color = bubble.ink,
                    modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(bubble.tint).padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
        if (viewer == Role.DOER && item.fromPlanner && !item.done) {
            Text("Ask ${household.plannerName}", style = MaterialTheme.typography.labelLarge, color = Palette.Muted)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ASKS.forEach { q -> Pill(q, selected = null, swatch = Palette.Doer, onClick = { onAsk(q) }) }
            }
        }
    }
}

private val Color_Note = androidx.compose.ui.graphics.Color(0xFFFFF4E8)

/** Add or edit a Need-to-know row. */
@Composable
fun InfoSheet(entry: InfoEntry?, onSave: (InfoEntry) -> Unit, onDelete: (() -> Unit)?, onDismiss: () -> Unit) {
    var label by remember { mutableStateOf(entry?.label.orEmpty()) }
    var value by remember { mutableStateOf(entry?.value?.takeIf { it != app.dadsidekick.data.INFO_PLACEHOLDER }.orEmpty()) }
    BottomSheet(if (entry == null) "Add to Need to know" else "Edit Need to know", onDismiss, footer = {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (onDelete != null) TextButton(onClick = onDelete) { Text("Delete", color = Palette.Overdue.ink) }
        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("Cancel") }
        Button(
            onClick = {
                val base = entry ?: InfoEntry(label = "", value = "", sort = 99)
                onSave(base.copy(label = label.trim(), value = value.trim().ifEmpty { app.dadsidekick.data.INFO_PLACEHOLDER }))
            },
            enabled = label.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = Palette.Planner.ring, contentColor = Palette.Planner.ink),
            modifier = Modifier.weight(1f).heightIn(min = 52.dp),
        ) { Text("Save") }
    }
    }) {
        Text(if (entry == null) "Add to Need to know" else "Edit Need to know", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        OutlinedTextField(label, { label = it }, label = { Text("What, e.g. Nappies") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value, { value = it }, label = { Text("Detail, e.g. Pampers, size 3") }, modifier = Modifier.fillMaxWidth())
    }
}

/** First launch: who's who. Names stay on this phone. */
@Composable
fun SetupScreen(onSave: (Household) -> Unit) {
    var planner by remember { mutableStateOf("") }
    var doer by remember { mutableStateOf("") }
    var baby by remember { mutableStateOf("") }
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize().background(Palette.Cream).verticalScroll(rememberScrollState()).padding(24.dp),
    ) {
        Spacer(Modifier.size(24.dp))
        Text("Welcome to Parentoo", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
        Text(
            "One of you plans, one of you does, and Parentoo keeps you both in sync. Who's who?",
            style = MaterialTheme.typography.bodyLarge, color = Palette.Muted,
        )
        OutlinedTextField(planner, { planner = it }, label = { Text("The planner (adds tasks)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(doer, { doer = it }, label = { Text("The doer (gets nudges)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(baby, { baby = it }, label = { Text("Baby's name") }, modifier = Modifier.fillMaxWidth())
        Text("Names stay on this phone. You can switch between both views at the top of the app.", style = MaterialTheme.typography.bodyMedium, color = Palette.Muted)
        Button(
            onClick = { onSave(Household(planner.trim(), doer.trim(), baby.trim())) },
            enabled = planner.isNotBlank() && doer.isNotBlank() && baby.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = Palette.Doer.ring, contentColor = Palette.Doer.ink),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) { Text("Let's go") }
    }
}
