package app.dadsidekick.capture

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import app.dadsidekick.data.Item
import app.dadsidekick.parse.DateReader
import app.dadsidekick.parse.DueFormatter
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Voice capture uses Android's own speech recogniser (Google's on a Pixel).
 * The app never records or stores audio itself; it only receives the text.
 */
object Capture {
    fun speechIntent(): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-GB")
        putExtra(RecognizerIntent.EXTRA_PROMPT, "What needs doing, and when?")
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
    }

    fun textFrom(resultCode: Int, data: Intent?): String? {
        if (resultCode != Activity.RESULT_OK) return null
        return data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }
}

object ItemFactory {
    private val zone: ZoneId get() = ZoneId.systemDefault()

    fun fromSpeech(spoken: String, now: LocalDateTime = LocalDateTime.now()): Item {
        val parsed = DateReader.parse(spoken, now)
        return Item(
            text = parsed.title,
            dueAt = parsed.due?.atZone(zone)?.toInstant()?.toEpochMilli(),
            hasTime = parsed.hasTime,
        )
    }

    fun dueLocal(item: Item): LocalDateTime? =
        item.dueAt?.let { LocalDateTime.ofInstant(Instant.ofEpochMilli(it), zone) }

    fun toMillis(local: LocalDateTime): Long = local.atZone(zone).toInstant().toEpochMilli()

    /** "Physio · Thu 3pm" for toasts and snackbars. */
    fun summary(item: Item, now: LocalDateTime = LocalDateTime.now()): String {
        val due = dueLocal(item) ?: return item.text
        return "${item.text} · ${DueFormatter.label(due, item.hasTime, now)}"
    }
}
