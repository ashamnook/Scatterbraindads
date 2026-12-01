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
import app.dadsidekick.data.Item
import java.time.LocalDateTime

object Notifications {
    private const val CHANNEL = "deadlines"
    private const val DEADLINE_ID = 1001

    fun createChannel(context: Context) {
        val channel = NotificationChannel(CHANNEL, "Deadlines", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "At most one a day, only for things with a real deadline."
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun canPost(context: Context): Boolean {
        val permitted = Build.VERSION.SDK_INT < 33 ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        return permitted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    @SuppressLint("MissingPermission") // checked by canPost() before calling
    fun showDeadline(context: Context, items: List<Item>, now: LocalDateTime) {
        val first = items.first()
        val more = items.size - 1
        val title = ItemFactory.summary(first, now)
        val text = if (more > 0) "Plus $more more due soon." else "Due soon. Tap to tick it off or change it."

        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()

        NotificationManagerCompat.from(context).notify(DEADLINE_ID, notification)
    }
}
