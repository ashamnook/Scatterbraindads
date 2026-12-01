package app.dadsidekick

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModelProvider
import app.dadsidekick.alerts.Notifications
import app.dadsidekick.data.Role
import app.dadsidekick.ui.AppRoot
import app.dadsidekick.ui.AppViewModel
import app.dadsidekick.ui.SidekickTheme
import app.dadsidekick.ui.WithBrandSplash

class MainActivity : ComponentActivity() {

    private val askNotifications = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    private lateinit var vm: AppViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        // Android shows the Parentoo logo on cream while the app starts (Theme.DadSidekick.Starting).
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        val app = application as DadSidekickApp
        vm = ViewModelProvider(this, AppViewModel.factory(app.items, app.household, this))[AppViewModel::class.java]
        openAsRequested(intent)

        setContent {
            SidekickTheme { WithBrandSplash { AppRoot(vm) } }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openAsRequested(intent)
    }

    /** A notification opens the view it's meant for (the doer's nudge, or the planner's prompt). */
    private fun openAsRequested(intent: Intent?) {
        val wanted = intent?.getStringExtra(Notifications.EXTRA_ROLE) ?: return
        runCatching { Role.valueOf(wanted) }.getOrNull()?.let(vm::setRole)
    }
}
