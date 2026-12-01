package app.dadsidekick.alerts

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.dadsidekick.DadSidekickApp
import app.dadsidekick.data.HouseholdStore
import app.dadsidekick.logic.NudgePlanner
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/** Checks about once an hour (and right after something urgent is added) who needs reminding. */
class AlertWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val ctx = applicationContext
        val household = HouseholdStore(ctx).load() ?: return Result.success()
        val repo = (ctx as DadSidekickApp).items
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val today = LocalDate.now().toString()
        val sentToday = if (prefs.getString(KEY_DAY, null) == today) prefs.getInt(KEY_COUNT, 0) else 0

        val now = System.currentTimeMillis()
        val plan = NudgePlanner.plan(repo.allItems(), now, LocalDateTime.now().toLocalTime(), sentToday)
        if (!Notifications.canPost(ctx)) return Result.success()

        if (plan.doerNudges.isNotEmpty()) {
            Notifications.showDoerNudge(ctx, plan.doerNudges, household)
            plan.doerNudges.forEach { repo.markNudged(it.id, now) }
            prefs.edit().putString(KEY_DAY, today).putInt(KEY_COUNT, sentToday + plan.doerNudges.size).apply()
        }
        plan.plannerPrompts.forEach {
            Notifications.showPlannerMissed(ctx, it, household)
            repo.markMissedPrompted(it.id)
        }
        return Result.success()
    }

    companion object {
        private const val PREFS = "nudges"
        private const val KEY_DAY = "day"
        private const val KEY_COUNT = "count"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<AlertWorker>(1, TimeUnit.HOURS).build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork("nudges", ExistingPeriodicWorkPolicy.UPDATE, request)
        }

        /** A check a few seconds from now, e.g. after an urgent item is added. */
        fun checkSoon(context: Context) {
            val request = OneTimeWorkRequestBuilder<AlertWorker>().setInitialDelay(5, TimeUnit.SECONDS).build()
            WorkManager.getInstance(context).enqueueUniqueWork("nudges-now", ExistingWorkPolicy.REPLACE, request)
        }
    }
}
