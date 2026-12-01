package app.dadsidekick.alerts

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.dadsidekick.DadSidekickApp
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/** Checks roughly once an hour whether today's one deadline alert is due. */
class AlertWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val repo = (applicationContext as DadSidekickApp).items
        val prefs = applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val lastDay = prefs.getString(KEY_LAST_DAY, null)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

        val now = LocalDateTime.now()
        val nowMillis = System.currentTimeMillis()
        val picks = AlertPlanner.pick(repo.openItems(), nowMillis, now.toLocalDate(), now.toLocalTime(), lastDay)
        if (picks.isEmpty() || !Notifications.canPost(applicationContext)) return Result.success()

        Notifications.showDeadline(applicationContext, picks, now)
        repo.markAlerted(picks.map { it.id }, nowMillis)
        prefs.edit().putString(KEY_LAST_DAY, now.toLocalDate().toString()).apply()
        return Result.success()
    }

    companion object {
        private const val PREFS = "alerts"
        private const val KEY_LAST_DAY = "last_alert_day"
        private const val WORK_NAME = "deadline-alerts"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<AlertWorker>(1, TimeUnit.HOURS).build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}
