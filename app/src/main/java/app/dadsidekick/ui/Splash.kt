package app.dadsidekick.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dadsidekick.R
import kotlinx.coroutines.delay

/**
 * Picks up from Android's launch screen (same logo, same cream) and adds the name and tagline
 * for a moment, then fades into the app. Shown each time the app starts; not again on rotation.
 */
@Composable
fun WithBrandSplash(content: @Composable () -> Unit) {
    var showing by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1200)
        showing = false
    }
    Box(Modifier.fillMaxSize()) {
        content()
        AnimatedVisibility(visible = showing, exit = fadeOut(tween(400))) {
            BrandSplash()
        }
    }
}

@Composable
private fun BrandSplash() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.Cream)
            .semantics(mergeDescendants = true) { contentDescription = "Parentoo. You think it, Parentoo handles it." },
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Image(painterResource(R.drawable.ic_parentoo_logo), contentDescription = null, modifier = Modifier.size(200.dp))
            Text("Parentoo", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Palette.Ink)
            Text(
                "You think it, Parentoo handles it.",
                style = MaterialTheme.typography.bodyLarge, color = Palette.Muted, textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp),
            )
        }
    }
}
