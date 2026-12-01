package app.dadsidekick.capture

import android.content.ActivityNotFoundException
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import app.dadsidekick.DadSidekickApp
import app.dadsidekick.logic.Categoriser
import kotlinx.coroutines.launch

/** Opened by the home-screen widget: listen, save, confirm with a toast, close. No screen of its own. */
class CaptureActivity : ComponentActivity() {

    private val speech = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val text = Capture.textFrom(result.resultCode, result.data)
        if (text == null) {
            finish()
            return@registerForActivityResult
        }
        val app = application as DadSidekickApp
        val household = app.household.load()
        val item = ItemFactory.fromSpeech(text).copy(
            category = Categoriser.guess(text, household?.babyName.orEmpty(), household?.plannerName.orEmpty(), fromPlanner = false),
        )
        lifecycleScope.launch {
            app.items.save(item)
            Toast.makeText(applicationContext, "Added: ${ItemFactory.summary(item)}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) return // already listening; wait for the result
        try {
            speech.launch(Capture.speechIntent())
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Voice input isn't available on this phone.", Toast.LENGTH_LONG).show()
            finish()
        }
    }
}
