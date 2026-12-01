package app.dadsidekick.ui

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.ChildFriendly
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role as SemanticsRole
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.dadsidekick.capture.Capture
import app.dadsidekick.capture.ItemFactory
import app.dadsidekick.data.Category
import app.dadsidekick.data.Household
import app.dadsidekick.data.INFO_PLACEHOLDER
import app.dadsidekick.data.InfoEntry
import app.dadsidekick.data.Item
import app.dadsidekick.data.Role
import app.dadsidekick.data.Urgency
import app.dadsidekick.logic.Person
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ANSWERS = mapOf(
    "Which brand?" to listOf("The usual one", "Whatever’s cheapest"),
    "How many?" to listOf("Two packs", "Just one"),
    "By when exactly?" to listOf("Tonight please", "Before the weekend"),
    "Can it wait?" to listOf("Yes, no rush", "No, today please"),
)

private sealed interface Sheet {
    data class Add(val text: String = "") : Sheet
    data class Detail(val itemId: String) : Sheet
    data class Info(val entry: InfoEntry?) : Sheet
}

@Composable
fun AppRoot(vm: AppViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    if (!state.loaded) {
        Box(Modifier.fillMaxSize().background(Palette.Cream))
        return
    }
    val household = state.household
    if (household == null) {
        SetupScreen(onSave = vm::saveHousehold)
        return
    }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var sheet by remember { mutableStateOf<Sheet?>(null) }
    var onSpoken by remember { mutableStateOf<((String) -> Unit)?>(null) }

    val speech = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        Capture.textFrom(result.resultCode, result.data)?.let { onSpoken?.invoke(it) }
        onSpoken = null
    }
    fun listen(then: (String) -> Unit) {
        onSpoken = then
        try {
            speech.launch(Capture.speechIntent())
        } catch (e: ActivityNotFoundException) {
            onSpoken = null
            scope.launch { snackbar.showSnackbar("Voice input isn't available on this phone.") }
        }
    }
    fun undoable(message: String, undo: () -> Unit) {
        scope.launch {
            if (snackbar.showSnackbar(message, actionLabel = "Undo", duration = SnackbarDuration.Short) == SnackbarResult.ActionPerformed) undo()
        }
    }
    val markDone = { item: Item ->
        vm.setDone(item.id, true)
        sheet = null
        undoable(if (item.fromPlanner) "Nice one! ${item.text} is done. ${household.plannerName} will see it." else "Nice one! ${item.text} is done.") {
            vm.setDone(item.id, false)
        }
    }

    // The sheets are drawn on top of the screen in the same window, so they always fit the phone.
    Box(Modifier.fillMaxSize()) {
    Scaffold(
        // While a sheet is open, TalkBack only sees the sheet.
        modifier = if (sheet != null) Modifier.clearAndSetSemantics { } else Modifier,
        containerColor = Palette.Cream,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = { RoleSwitch(household, state.role, vm::setRole) },
        bottomBar = {
            Box(Modifier.background(Palette.Cream).navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp)) {
                if (state.role == Role.PLANNER) {
                    BigButton("Add for ${household.doerName}", Palette.Planner, Icons.Filled.Mic, onClick = { sheet = Sheet.Add() })
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BigButton("Record", Palette.Doer, Icons.Filled.Mic, modifier = Modifier.weight(1f), onClick = {
                            listen { spoken ->
                                val item = vm.send(vm.draft(spoken, fromPlanner = false), fromPlanner = false, urgency = null)
                                undoable("Added: ${ItemFactory.summary(item)}") { vm.delete(item.id) }
                            }
                        })
                        // Not everyone can, or wants to, speak: typing is always one tap away.
                        IconButton(
                            onClick = { sheet = Sheet.Add() },
                            modifier = Modifier.size(72.dp).clip(CircleShape).background(Palette.Doer.tint),
                        ) { Icon(Icons.Filled.Keyboard, contentDescription = "Type a task", tint = Palette.Doer.ink, modifier = Modifier.size(30.dp)) }
                    }
                }
            }
        },
    ) { padding ->
        val modifier = Modifier.fillMaxSize().padding(padding)
        if (state.role == Role.PLANNER) {
            PlannerScreen(
                state, household, modifier,
                onAdd = { sheet = Sheet.Add() },
                onOpen = { sheet = Sheet.Detail(it.id) },
                onAnswer = { item, reply -> vm.answer(item.id, reply); scope.launch { snackbar.showSnackbar("Sent. Parentoo will pass it on.") } },
                onNudge = { item -> vm.nudgeAgain(item); scope.launch { snackbar.showSnackbar("Parentoo sent ${household.doerName} a gentle nudge.") } },
                onMoveTomorrow = vm::moveToTomorrow,
                onTakeOver = vm::takeItOver,
                onUndone = { vm.setDone(it.id, false) },
                onInfo = { sheet = Sheet.Info(it) },
            )
        } else {
            DoerScreen(
                state, household, modifier,
                onTick = markDone,
                onOpen = { sheet = Sheet.Detail(it.id) },
                onUndone = { vm.setDone(it.id, false) },
            )
        }
    }

    when (val s = sheet) {
        is Sheet.Add -> AddSheet(
            viewer = state.role, household = household, initialText = s.text,
            draftOf = { vm.draft(it, fromPlanner = state.role == Role.PLANNER) },
            onSpeak = { then -> listen(then) },
            onSend = { draft, urgency ->
                val fromPlanner = state.role == Role.PLANNER
                val item = vm.send(draft, fromPlanner, urgency)
                sheet = null
                undoable(if (fromPlanner) "Sent to ${household.doerName}: ${item.text}" else "Added: ${ItemFactory.summary(item)}") { vm.delete(item.id) }
            },
            onDismiss = { sheet = null },
        )
        is Sheet.Detail -> state.items.firstOrNull { it.id == s.itemId }?.let { item ->
            DetailSheet(
                item = item, messages = state.messages[item.id].orEmpty(), viewer = state.role, household = household,
                nowMillis = state.nowMillis,
                onAsk = { q -> vm.ask(item.id, q); scope.launch { snackbar.showSnackbar("Asked ${household.plannerName}: $q") } },
                onDone = { markDone(item) },
                onDelete = { vm.delete(item.id); sheet = null },
                onDismiss = { sheet = null },
            )
        }
        is Sheet.Info -> InfoSheet(
            entry = s.entry,
            onSave = { vm.saveInfo(it); sheet = null },
            onDelete = s.entry?.let { e -> { vm.deleteInfo(e.id); sheet = null } },
            onDismiss = { sheet = null },
        )
        null -> Unit
    }
    }
}

@Composable
private fun RoleSwitch(h: Household, role: Role, onRole: (Role) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().background(Palette.Cream).statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text("View as", style = MaterialTheme.typography.labelMedium, color = Palette.Muted)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f).selectableGroup()) {
            Pill(h.plannerName, role == Role.PLANNER, Palette.Planner, onClick = { onRole(Role.PLANNER) }, modifier = Modifier.weight(1f), choiceRole = SemanticsRole.Tab)
            Pill(h.doerName, role == Role.DOER, Palette.Doer, onClick = { onRole(Role.DOER) }, modifier = Modifier.weight(1f), choiceRole = SemanticsRole.Tab)
        }
    }
}

private fun LazyListScope.header(title: String, subtitle: String) {
    item {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)) {
            Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
            Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = Palette.Muted)
        }
    }
}

private fun planText(item: Item, h: Household): String = when {
    item.pendingQuestion != null -> "Waiting for your answer"
    item.urgency == Urgency.WHENEVER -> "In ${h.doerName}’s Sunday rundown"
    item.urgency == Urgency.URGENT && item.nudges == 0 -> "Nudging ${h.doerName} now"
    item.urgency == Urgency.URGENT && item.nudges == 1 -> "Nudged once · again 2h before"
    item.nudges > 0 -> "Nudged ${h.doerName}"
    else -> "Nudge planned for a good moment"
}

// ===================== Planner =====================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlannerScreen(
    state: UiState, h: Household, modifier: Modifier,
    onAdd: () -> Unit, onOpen: (Item) -> Unit, onAnswer: (Item, String) -> Unit, onNudge: (Item) -> Unit,
    onMoveTomorrow: (Item) -> Unit, onTakeOver: (Item) -> Unit, onUndone: (Item) -> Unit, onInfo: (InfoEntry?) -> Unit,
) {
    val sent = state.items.filter { it.fromPlanner }
    val open = sent.filter { !it.done }
    val done = sent.filter { it.done }.sortedByDescending { it.doneAt ?: 0 }
    val questions = open.filter { it.pendingQuestion != null }
    val missed = open.filter { it.urgency == Urgency.URGENT && it.dueAt != null && it.dueAt < state.nowMillis }

    LazyColumn(modifier, contentPadding = PaddingValues(bottom = 24.dp)) {
        header("${h.plannerName}’s View", "You think it, Parentoo handles it.")
        item {
            MoodRow(state.moods) { mood ->
                when (mood.person) {
                    Person.DOER -> mood.focus?.let { f -> "Give ${h.doerName} a nudge" to { onNudge(f) } }
                    Person.BABY -> if (mood.focus != null) "Ask ${h.doerName} to help" to onAdd else null
                    Person.PLANNER -> null
                }
            }
        }
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Palette.Planner.tint).padding(18.dp),
            ) {
                IconBubble(Icons.Filled.ChildFriendly, Swatch(Palette.Card, Palette.Planner.ink), 60)
                listOf(open.size to "with ${h.doerName}", done.size to "done", questions.size to "questions").forEach { (n, label) ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$n", style = MaterialTheme.typography.headlineMedium, color = Palette.Planner.ink)
                        Text(label, style = MaterialTheme.typography.labelMedium, color = Palette.Planner.ink)
                    }
                }
            }
        }

        if (missed.isNotEmpty()) {
            item { SectionTitle("Missed deadlines") }
            items(missed, key = { "missed-" + it.id }) { item ->
                CardBox(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), background = Palette.Overdue.tint) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = Palette.Overdue.ink)
                            Spacer(Modifier.width(8.dp))
                            Text("“${item.text}” wasn’t done in time", style = MaterialTheme.typography.titleMedium, color = Palette.Overdue.ink)
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Pill("Move to tomorrow", null, Palette.Overdue, onClick = { onMoveTomorrow(item) })
                            Pill("I’ll do it", null, Palette.Overdue, onClick = { onTakeOver(item) })
                            Pill("Nudge ${h.doerName} again", null, Palette.Overdue, onClick = { onNudge(item) })
                        }
                    }
                }
            }
        }

        if (questions.isNotEmpty()) {
            item { SectionTitle("${h.doerName}’s asking") }
            items(questions, key = { "q-" + it.id }) { item ->
                QuestionCard(item, onAnswer)
            }
        }

        item { SectionTitle("With ${h.doerName}") }
        if (open.isEmpty()) {
            item { Text("Nothing waiting. Add something and Parentoo takes it from there.", style = MaterialTheme.typography.bodyLarge, color = Palette.Muted, modifier = Modifier.padding(horizontal = 20.dp)) }
        }
        items(open, key = { it.id }) { item ->
            val cat = Palette.category(item.category)
            CardBox(Modifier.padding(horizontal = 16.dp, vertical = 6.dp).clickable(onClickLabel = "open details") { onOpen(item) }) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    IconBubble(categoryIcon(item.category), cat)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            item.urgency?.let { Tag(urgencyLabel(it), Palette.urgency(it)) }
                        }
                        val due = dueLabel(item, state.nowMillis)
                        Text(
                            listOfNotNull(due?.let { (if (isOverdue(item, state.nowMillis)) "Overdue, " else "By ") + it } ?: "No date", "For ${categoryLabel(item.category, Role.PLANNER, h)}").joinToString(" · "),
                            style = MaterialTheme.typography.bodyMedium, color = Palette.Muted,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = Palette.Doer.ink, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(planText(item, h), style = MaterialTheme.typography.labelLarge, color = Palette.Doer.ink)
                        }
                    }
                }
            }
        }

        item { SectionTitle("Done") }
        if (done.isEmpty()) item { Text("Nothing finished yet.", style = MaterialTheme.typography.bodyMedium, color = Palette.Muted, modifier = Modifier.padding(horizontal = 20.dp)) }
        items(done, key = { "done-" + it.id }) { item ->
            Box(Modifier.padding(horizontal = 16.dp, vertical = 3.dp)) { DoneRow(item.text, "Done by ${h.doerName}") { onUndone(item) } }
        }

        item {
            Column {
                SectionTitle("Need to know")
                Text(
                    "Added to ${h.doerName}’s nudges, so they don’t have to ask.",
                    style = MaterialTheme.typography.bodyMedium, color = Palette.Muted, modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
                )
            }
        }
        items(state.info, key = { "info-" + it.id }) { entry ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 3.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Palette.Card)
                    .clickable(onClickLabel = "edit") { onInfo(entry) }.heightIn(min = 56.dp).padding(horizontal = 16.dp),
            ) {
                Text(entry.label, style = MaterialTheme.typography.bodyLarge, color = Palette.Muted, modifier = Modifier.weight(1f))
                Text(entry.value, style = MaterialTheme.typography.titleMedium, color = if (entry.value == INFO_PLACEHOLDER) Palette.Muted else Palette.Ink)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Filled.Edit, contentDescription = null, tint = Palette.Muted, modifier = Modifier.size(18.dp))
            }
        }
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp).clip(RoundedCornerShape(16.dp)).clickable { onInfo(null) }.heightIn(min = 48.dp).padding(horizontal = 12.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = Palette.Planner.ink)
                Spacer(Modifier.width(6.dp))
                Text("Add a detail", style = MaterialTheme.typography.labelLarge, color = Palette.Planner.ink)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionCard(item: Item, onAnswer: (Item, String) -> Unit) {
    var typed by remember(item.id) { mutableStateOf("") }
    val question = item.pendingQuestion ?: return
    CardBox(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBubble(Icons.Filled.QuestionAnswer, Palette.Doer, 36)
                Spacer(Modifier.width(10.dp))
                Text("About ${item.text}", style = MaterialTheme.typography.labelLarge, color = Palette.Muted)
            }
            Text("“$question”", style = MaterialTheme.typography.titleLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (ANSWERS[question] ?: listOf("Yes", "No")).forEach { a ->
                    Pill(a, null, Palette.Planner, onClick = { onAnswer(item, a) })
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(typed, { typed = it }, label = { Text("Or type a reply") }, singleLine = true, modifier = Modifier.weight(1f))
                IconButton(onClick = { if (typed.isNotBlank()) onAnswer(item, typed.trim()) }, enabled = typed.isNotBlank()) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send reply", tint = Palette.Planner.ink)
                }
            }
        }
    }
}

// ===================== Doer =====================

@Composable
private fun DoerScreen(
    state: UiState, h: Household, modifier: Modifier,
    onTick: (Item) -> Unit, onOpen: (Item) -> Unit, onUndone: (Item) -> Unit,
) {
    var filter by remember { mutableStateOf<Category?>(null) }
    val matches = { it: Item -> filter == null || it.category == filter }
    val open = state.items.filter { !it.done && matches(it) }
    val done = state.items.filter { it.done && matches(it) }.sortedByDescending { it.doneAt ?: 0 }
    val total = state.items.size
    val doneAll = state.items.count { it.done }
    val today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.UK))

    LazyColumn(modifier, contentPadding = PaddingValues(bottom = 24.dp)) {
        header("Your View", today)
        item {
            MoodRow(state.moods) { mood ->
                val f = mood.focus ?: return@MoodRow null
                when (mood.person) {
                    Person.PLANNER -> "Do the next one: ${f.text}" to { onOpen(f) }
                    Person.BABY -> "Help ${h.babyName}: ${f.text}" to { onOpen(f) }
                    Person.DOER -> null
                }
            }
        }
        item {
            val left = total - doneAll
            val text = if (total > 0 && left == 0) "All done. Legend." else "$doneAll of $total done · $left to go"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Palette.Doer.tint).padding(18.dp),
            ) {
                IconBubble(Icons.Filled.AssignmentTurnedIn, Swatch(Palette.Card, Palette.Doer.ink), 60)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text, style = MaterialTheme.typography.titleLarge, color = Palette.Doer.ink)
                    LinearProgressIndicator(
                        progress = { if (total == 0) 0f else doneAll / total.toFloat() },
                        color = Color(0xFF5FB3A3), trackColor = Palette.Card,
                        modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)),
                    )
                }
            }
        }
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 16.dp).selectableGroup(),
            ) {
                Pill("All", filter == null, Swatch(Color(0xFFF1EBE3), Palette.Ink), onClick = { filter = null })
                Category.entries.forEach { c ->
                    Pill(
                        categoryLabel(c, Role.DOER, h).replaceFirstChar { it.uppercase() }, filter == c, Palette.category(c),
                        onClick = { filter = c }, icon = categoryIcon(c),
                    )
                }
            }
        }
        if (open.isEmpty()) {
            item { Text(if (filter == null) "All clear. Nice one." else "Nothing here right now.", style = MaterialTheme.typography.bodyLarge, color = Palette.Muted, modifier = Modifier.padding(24.dp)) }
        }
        items(open, key = { it.id }) { item -> DoerCard(item, state, h, onTick, onOpen) }

        item { SectionTitle("Done") }
        if (done.isEmpty()) item { Text("Nothing ticked off yet. Tap a circle above to mark something done.", style = MaterialTheme.typography.bodyMedium, color = Palette.Muted, modifier = Modifier.padding(horizontal = 20.dp)) }
        items(done, key = { "done-" + it.id }) { item ->
            Box(Modifier.padding(horizontal = 16.dp, vertical = 3.dp)) {
                DoneRow(item.text, if (item.fromPlanner) "${h.plannerName}’s been told" else null) { onUndone(item) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DoerCard(item: Item, state: UiState, h: Household, onTick: (Item) -> Unit, onOpen: (Item) -> Unit) {
    val cat = Palette.category(item.category)
    val last = state.messages[item.id]?.lastOrNull()
    val fromLine = when {
        !item.fromPlanner -> null
        last != null && last.fromPlanner -> "${h.plannerName} says: ${last.text}"
        item.pendingQuestion != null -> "You asked: ${item.pendingQuestion}"
        else -> listOfNotNull("From ${h.plannerName}", if (item.urgency == Urgency.URGENT) "urgent" else null, item.info).joinToString(" · ")
    }
    CardBox(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 80.dp).padding(horizontal = 8.dp)) {
            TickCircle(cat.ink, "Mark done: ${item.text}") { onTick(item) }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable(onClickLabel = "open details") { onOpen(item) }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(item.text, style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Tag("For ${categoryLabel(item.category, Role.DOER, h)}", cat)
                        dueLabel(item, state.nowMillis)?.let { label ->
                            if (isOverdue(item, state.nowMillis)) OverdueTag(label)
                            else Text(label, style = MaterialTheme.typography.bodyMedium, color = Palette.Muted)
                        }
                    }
                    if (fromLine != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = Palette.Planner.ink, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(fromLine, style = MaterialTheme.typography.labelLarge, color = Palette.Planner.ink)
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                IconBubble(categoryIcon(item.category), cat, 40)
            }
        }
    }
}
