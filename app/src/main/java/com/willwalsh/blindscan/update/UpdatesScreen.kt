package com.willwalsh.blindscan.update

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.willwalsh.blindscan.ui.BigButton
import com.willwalsh.blindscan.ui.Toggle

/** Settings, Updates: check, read what's new, and install. */
@Composable
fun UpdatesSection(appName: String, version: String) {
    val scope = rememberCoroutineScope()
    var auto by remember { mutableStateOf(Updater.automatic) }
    Column(Modifier.padding(horizontal = 16.dp)) {
        Text("$appName version $version", fontSize = 17.sp, modifier = Modifier.padding(vertical = 4.dp))
        BigButton(if (Updater.busy.value) "Please wait" else "Check for new updates", onClick = {
            if (!Updater.busy.value) scope.launch { Updater.checkNow() }
        })
        // Read out by the screen reader as it changes: checking, downloading, installed.
        Text(Updater.status.value, fontSize = 17.sp, modifier = Modifier.padding(vertical = 4.dp).semantics { liveRegion = LiveRegionMode.Polite })
        Updater.available.value?.let { u ->
            BigButton("Download and install update", onClick = { if (!Updater.busy.value) scope.launch { Updater.install(u) } })
            Text("What's new", fontSize = 20.sp, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp).semantics { heading() })
            for (line in u.notes) {
                val isVersion = line.startsWith("Version ")
                Text(line, fontSize = if (isVersion) 19.sp else 17.sp,
                    modifier = Modifier.padding(vertical = 4.dp).then(if (isVersion) Modifier.semantics { heading() } else Modifier))
            }
        }
        Toggle("Check for updates automatically", auto) { auto = it; Updater.automatic = it }
        Text("Once a day, $appName checks for a new version and sends a notification when there is one. Tap the notification to see what's new and install it.",
            fontSize = 16.sp)
    }
}
