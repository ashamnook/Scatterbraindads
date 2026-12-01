package app.dadsidekick.alerts

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import app.dadsidekick.MainActivity
import app.dadsidekick.R
import app.dadsidekick.capture.ItemFactory
import app.dadsidekick.data.Household
import app.dadsidekick.data.Item
import app.dadsidekick.data.Role
import app.dadsidekick.data.Urgency

object Notifications {
    private const val NUDGES = "nudges"
    private const val PLANNER = "planner"
    private const val NUDGE_ID = 1001
    const val EXTRA_ROLE = "open_as"

    fun createChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(NUDGES, "Gentle nudges", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Reminders for the things you've been asked to do. At most 3 a day."
            },
        )
        manager.createNotificationChannel(
            NotificationChannel(PLANNER, "Updates for the planner", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "When an urgent item misses its deadline."
            },
        )
    }

    fun canPost(context: Context): Boolean {
        val permitted = Build.VERSION.SDK_INT < 33 ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        return permitted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private fun openApp(context: Context, role: Role, requestCode: Int): PendingIntent = PendingIntent.getActivity(
        context,
        requestCode,
        Intent(context, MainActivity::class.java)
            .putExtra(EXTRA_ROLE, role.name)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    /** One calm nudge for the doer, with the detail he needs to act. */
    @SuppressLint("MissingPermission") // callers check canPost()
    fun showDoerNudge(context: Context, items: List<Item>, household: Household) {
        val first = items.first()
        val title = ItemFactory.summary(first)
        val detail = buildList {
            if (first.fromPlanner) add(if (first.urgency == Urgency.URGENT) "${household.plannerName} marked this urgent." else "From ${household.plannerName}.")
            first.info?.let { add("$it.") }
            if (items.size > 1) add("Plus ${items.size - 1} more.")
        }.joinToString(" ")
        val notification = NotificationCompat.Builder(context, NUDGES)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(detail)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detail))
            .setContentIntent(openApp(context, Role.DOER, 1))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()
        NotificationManagerCompat.from(context).notify(NUDGE_ID, notification)
    }

    /** Asks the planner what to do about a missed urgent deadline. The choices are in the app. */
    @SuppressLint("MissingPermission")
    fun showPlannerMissed(context: Context, item: Item, household: Household) {
        val text = "“${item.text}” wasn’t done in time. Move the deadline, take it yourself, or nudge ${household.doerName} again?"
        val notification = NotificationCompat.Builder(context, PLANNER)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("${item.text} missed its deadline")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openApp(context, Role.PLANNER, 2))
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(item.id.hashCode(), notification)
    }
}
