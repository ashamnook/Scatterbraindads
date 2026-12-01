package app.dadsidekick

import android.app.Application
import app.dadsidekick.alerts.AlertWorker
import app.dadsidekick.alerts.Notifications
import app.dadsidekick.data.AppDatabase
import app.dadsidekick.data.ItemRepository
import app.dadsidekick.data.LocalItemRepository

class DadSidekickApp : Application() {

    val items: ItemRepository by lazy { LocalItemRepository(AppDatabase.get(this).items()) }

    override fun onCreate() {
        super.onCreate()
        Notifications.createChannel(this)
        AlertWorker.schedule(this)
    }
}
