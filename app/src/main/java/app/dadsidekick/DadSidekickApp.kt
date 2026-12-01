package app.dadsidekick

import android.app.Application
import app.dadsidekick.alerts.AlertWorker
import app.dadsidekick.alerts.Notifications
import app.dadsidekick.data.AppDatabase
import app.dadsidekick.data.HouseholdStore
import app.dadsidekick.data.INFO_PLACEHOLDER
import app.dadsidekick.data.InfoEntry
import app.dadsidekick.data.ItemRepository
import app.dadsidekick.data.LocalItemRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DadSidekickApp : Application() {

    val items: ItemRepository by lazy { LocalItemRepository(AppDatabase.get(this).items()) }
    val household: HouseholdStore by lazy { HouseholdStore(this) }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        Notifications.createChannels(this)
        AlertWorker.schedule(this)
        seedNeedToKnow()
    }

    /** Starter Need-to-know rows for the planner to fill in. No personal details are built in. */
    private fun seedNeedToKnow() {
        if (household.seeded) return
        scope.launch {
            if (items.info().isEmpty()) {
                listOf("Nappies", "Wipes", "Formula", "Health visitor").forEachIndexed { i, label ->
                    items.saveInfo(InfoEntry(label = label, value = INFO_PLACEHOLDER, sort = i))
                }
            }
            household.seeded = true
        }
    }
}
