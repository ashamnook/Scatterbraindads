package app.dadsidekick.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * One thing to do. [dueAt] is epoch millis; [hasTime] is false for day-only items ("by Friday").
 * [alertedAt] records when a deadline alert mentioned it, so it is never alerted twice.
 * String ids so the same items can move to a shared (cloud) list in the next step.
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
    val alertedAt: Long? = null,
)
