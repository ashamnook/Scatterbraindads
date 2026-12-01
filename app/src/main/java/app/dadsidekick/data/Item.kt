package app.dadsidekick.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/** Who a task is for, from the doer's point of view. Labels depend on whose view it is. */
enum class Category { BABY, PARTNER, ME, OTHERS }

/** Set by the planner. Decides how the doer gets reminded. */
enum class Urgency { WHENEVER, SOON, URGENT }

/**
 * One thing to do.
 * - [fromPlanner]: true when the planner sent it to the doer; false for the doer's own items (private to him).
 * - [dueAt] epoch millis; [hasTime] false for day-only items ("by Friday").
 * - [info]: a Need-to-know detail attached to it ("Pampers, size 3").
 * - [pendingQuestion]: the doer's last question, waiting for the planner's answer.
 * - [nudges]/[lastNudgeAt]: how often the doer has been reminded about it.
 * - [missedPrompted]: the planner has already been asked what to do about a missed urgent deadline.
 */
@Entity(tableName = "items")
data class Item(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val text: String,
    val dueAt: Long? = null,
    val hasTime: Boolean = false,
    val done: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val doneAt: Long? = null,
    val fromPlanner: Boolean = false,
    val category: Category = Category.ME,
    val urgency: Urgency? = null,
    val info: String? = null,
    val pendingQuestion: String? = null,
    val nudges: Int = 0,
    val lastNudgeAt: Long? = null,
    val missedPrompted: Boolean = false,
)

/** A question from the doer or an answer from the planner, attached to an item. */
@Entity(tableName = "messages")
data class Message(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val itemId: String,
    val fromPlanner: Boolean,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
)

/** Shown in Need to know until the planner fills a row in; never sent in a nudge. */
const val INFO_PLACEHOLDER = "Tap to add"

/** A standing detail the planner keeps for the doer ("Nappies: Pampers, size 3"). */
@Entity(tableName = "need_to_know")
data class InfoEntry(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val label: String,
    val value: String,
    val sort: Int = 0,
)
