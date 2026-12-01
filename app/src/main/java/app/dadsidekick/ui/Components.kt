package app.dadsidekick.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChildFriendly
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role as SemanticsRole
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import app.dadsidekick.capture.ItemFactory
import app.dadsidekick.data.Category
import app.dadsidekick.data.Household
import app.dadsidekick.data.Item
import app.dadsidekick.data.Role
import app.dadsidekick.data.Urgency
import app.dadsidekick.logic.Mood
import app.dadsidekick.logic.Person
import app.dadsidekick.parse.DueFormatter
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

// ---------- Words that depend on whose view it is ----------

fun categoryLabel(c: Category, viewer: Role, h: Household): String = when (c) {
    Category.BABY -> h.babyName
    Category.PARTNER -> if (viewer == Role.DOER) h.plannerName else "you"
    Category.ME -> if (viewer == Role.DOER) "me" else h.doerName
    Category.OTHERS -> "others"
}

fun categoryIcon(c: Category): ImageVector = when (c) {
    Category.BABY -> Icons.Filled.ChildFriendly
    Category.PARTNER -> Icons.Filled.Favorite
    Category.ME -> Icons.Filled.Person
    Category.OTHERS -> Icons.Filled.Groups
}

fun urgencyLabel(u: Urgency): String = when (u) {
    Urgency.WHENEVER -> "Whenever"
    Urgency.SOON -> "Soon"
    Urgency.URGENT -> "Urgent"
}

fun isOverdue(item: Item, nowMillis: Long): Boolean {
    val due = ItemFactory.dueLocal(item) ?: return false
    val now = LocalDateTime.ofInstant(Instant.ofEpochMilli(nowMillis), ZoneId.systemDefault())
    return DueFormatter.isOverdue(due, item.hasTime, now)
}

fun dueLabel(item: Item, nowMillis: Long): String? {
    val due = ItemFactory.dueLocal(item) ?: return null
    val now = LocalDateTime.ofInstant(Instant.ofEpochMilli(nowMillis), ZoneId.systemDefault())
    return DueFormatter.label(due, item.hasTime, now)
}

// ---------- Small building blocks ----------

@Composable
fun Tag(text: String, swatch: Swatch, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = swatch.ink,
        modifier = modifier.clip(RoundedCornerShape(12.dp)).background(swatch.tint).padding(horizontal = 10.dp, vertical = 3.dp),
    )
}

@Composable
fun OverdueTag(label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Palette.Overdue.tint).padding(horizontal = 10.dp, vertical = 3.dp),
    ) {
        Icon(Icons.Filled.Warning, contentDescription = null, tint = Palette.Overdue.ink, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text("Overdue · $label", style = MaterialTheme.typography.labelMedium, color = Palette.Overdue.ink)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text, style = MaterialTheme.typography.titleLarge,
        modifier = modifier.padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 12.dp).semantics { heading() },
    )
}

@Composable
fun IconBubble(icon: ImageVector, swatch: Swatch, size: Int = 44) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size.dp).clip(CircleShape).background(swatch.tint),
    ) {
        Icon(icon, contentDescription = null, tint = swatch.ink, modifier = Modifier.size((size * 0.55).dp))
    }
}

@Composable
fun CardBox(modifier: Modifier = Modifier, background: Color = Palette.Card, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = background,
        shadowElevation = 1.dp,
    ) { content() }
}

/**
 * A rounded pill. With [selected] set it is a choice (radio button, or a tab via [choiceRole]) and
 * its group should use Modifier.selectableGroup(); with [selected] null it is a plain action button.
 * Selection shows as fill plus a strong border, not colour alone. At least 48dp tall.
 */
@Composable
fun Pill(
    text: String, selected: Boolean?, swatch: Swatch, onClick: () -> Unit,
    icon: ImageVector? = null, modifier: Modifier = Modifier, choiceRole: SemanticsRole = SemanticsRole.RadioButton,
) {
    val on = selected == true
    val interaction = if (selected == null) {
        Modifier.clickable(role = SemanticsRole.Button, onClick = onClick)
    } else {
        Modifier.selectable(selected = on, role = choiceRole, onClick = onClick)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(if (on) swatch.tint else Palette.Card)
            .border(2.dp, if (on) swatch.ink else Palette.Edge, RoundedCornerShape(24.dp))
            .then(interaction)
            .padding(horizontal = 14.dp),
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = swatch.ink, modifier = Modifier.size(18.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = if (on) swatch.ink else Palette.Ink,
        )
    }
}

@Composable
fun BigButton(text: String, swatch: Swatch, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(36.dp),
        colors = ButtonDefaults.buttonColors(containerColor = swatch.ring, contentColor = swatch.ink),
        contentPadding = PaddingValues(horizontal = 24.dp),
        modifier = modifier.fillMaxWidth().heightIn(min = 72.dp),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.titleLarge)
    }
}

/** The round tick target on each task. */
@Composable
fun TickCircle(ring: Color, label: String, onTick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onTick)
            .semantics { contentDescription = label; role = SemanticsRole.Button },
    ) {
        Box(Modifier.size(28.dp).clip(CircleShape).background(Palette.Card).border(3.dp, ring, CircleShape))
    }
}

@Composable
fun DoneRow(text: String, note: String?, onUndo: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF7F1EA))
            .padding(start = 12.dp, end = 4.dp),
    ) {
        Box(Modifier.size(28.dp).clip(CircleShape).background(Palette.Done.tint), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = Palette.Done.ink, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(text, style = MaterialTheme.typography.bodyLarge, color = Palette.Muted, textDecoration = TextDecoration.LineThrough)
            if (note != null) Text(note, style = MaterialTheme.typography.bodyMedium, color = Palette.Muted)
        }
        TextButton(onClick = onUndo, modifier = Modifier.semantics { contentDescription = "Not done yet: $text" }) {
            Text("Undo", color = Palette.Doer.ink, style = MaterialTheme.typography.labelLarge)
        }
    }
}

// ---------- Mood avatars ----------

fun swatchFor(p: Person): Swatch = when (p) {
    Person.DOER -> Palette.Doer
    Person.PLANNER -> Palette.Planner
    Person.BABY -> Palette.Baby
}

/** Swipeable row of the three avatars. [actionFor] returns the button label and action, or null. */
@Composable
fun MoodRow(moods: List<Mood>, actionFor: (Mood) -> Pair<String, () -> Unit>?) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.semantics { contentDescription = "How everyone is doing. Swipe for more." },
    ) {
        items(moods, key = { it.person.name }) { mood ->
            val sw = swatchFor(mood.person)
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.width(300.dp).clip(RoundedCornerShape(24.dp)).background(sw.tint).padding(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.semantics(mergeDescendants = true) {},
                ) {
                    Box(Modifier.size(92.dp).clip(CircleShape).background(Palette.Card), contentAlignment = Alignment.Center) {
                        AvatarFace(mood.person, mood.face, mood.name)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(mood.name, style = MaterialTheme.typography.titleLarge, color = sw.ink)
                            Tag(mood.face.label, Swatch(Palette.Card, sw.ink))
                        }
                        Text(
                            mood.says,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Palette.Ink,
                            modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(Palette.Card).padding(horizontal = 10.dp, vertical = 8.dp),
                        )
                    }
                }
                actionFor(mood)?.let { (label, act) ->
                    Button(
                        onClick = act,
                        colors = ButtonDefaults.buttonColors(containerColor = Palette.Card, contentColor = sw.ink),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
                    ) { Text(label, style = MaterialTheme.typography.labelLarge) }
                }
            }
        }
    }
}
