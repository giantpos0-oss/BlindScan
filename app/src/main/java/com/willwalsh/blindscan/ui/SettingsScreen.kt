package com.willwalsh.blindscan.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.activity.compose.BackHandler
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.willwalsh.blindscan.LocalSettings
import com.willwalsh.blindscan.Voice
import java.util.Locale

private enum class SettingsPage(val title: String) {
    DOCUMENTS("Reading scanned documents"),
    LIVE("Live mode"),
    SPEECH("Speech"),
    ACCURACY("Accuracy and speed"),
    CAMERA("Camera and positioning"),
    ASK("Ask a question"),
    UPDATES("Updates"),
    PROBLEMS("Problems"),
}

/** Settings, grouped: a list of categories, each opening its own screen. */
@Composable
fun SettingsScreen(onUp: () -> Unit) {
    val s = LocalSettings.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val crash = (context.applicationContext as com.willwalsh.blindscan.BlindScanApp).crashFile
    var page by rememberSaveable { mutableStateOf<SettingsPage?>(null) }
    // The update notification was tapped: go straight to Updates.
    androidx.compose.runtime.LaunchedEffect(com.willwalsh.blindscan.update.Updater.openRequested.value) {
        if (com.willwalsh.blindscan.update.Updater.openRequested.value) {
            page = SettingsPage.UPDATES; com.willwalsh.blindscan.update.Updater.openRequested.value = false
        }
    }
    val open = page
    if (open == null) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            TopBar("Settings", onUp = onUp)
            for (p in SettingsPage.entries) {
                if (p == SettingsPage.PROBLEMS && !crash.exists()) continue
                BigButton(p.title, onClick = { page = p })
            }
        }
        return
    }
    val notes = com.willwalsh.blindscan.update.Updater.notesOpen
    val inNotes = open == SettingsPage.UPDATES && notes.value
    // From the release notes, up goes back to Updates; otherwise to the list of settings.
    val goUp: () -> Unit = { if (inNotes) { notes.value = false } else { page = null } }
    BackHandler { goUp() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
        TopBar(if (inNotes) "Release notes" else open.title, onUp = goUp)
        when (open) {
            SettingsPage.UPDATES -> com.willwalsh.blindscan.update.UpdatesSection("BlindScan", com.willwalsh.blindscan.update.Updater.currentVersion)
            SettingsPage.DOCUMENTS -> {
                Section("Read scanned documents with")
                VoiceChoice(s.documentVoice) { s.documentVoice = it }
            }
            SettingsPage.LIVE -> {
                Section("Read live mode with")
                VoiceChoice(s.liveVoice) { s.liveVoice = it }
                Toggle("Best accuracy in live mode (slower)", s.liveBestAccuracy) { s.liveBestAccuracy = it }
            }
            SettingsPage.SPEECH -> {
                // Speech engine: the phone's default, or one chosen just for BlindScan.
                val reader = LocalReader.current
                val engines = androidx.compose.runtime.remember { reader.engines() }
                Section("Speech engine for Android text to speech")
                Column(Modifier.selectableGroup()) {
                    val choices = listOf("" to "Same as the phone (set in Android's Text-to-speech settings)") + engines
                    for ((pkg, label) in choices) {
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 56.dp)
                                .selectable(selected = s.ttsEngine == pkg, role = Role.RadioButton, onClick = {
                                    s.ttsEngine = pkg
                                    reader.useEngine(pkg)
                                })
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = s.ttsEngine == pkg, onClick = null)
                            Text(label, fontSize = 19.sp, modifier = Modifier.padding(start = 12.dp))
                        }
                    }
                }
                BigButton("Hear a sample", onClick = {
                    reader.rate = s.speechRate // the speed set below, not the one from before
                    reader.sayNow("This is how BlindScan sounds with this speech engine.")
                })
                Text(
                    "This is the voice BlindScan uses when it reads with Android text to speech. When it reads with " +
                        "your screen reader, your screen reader's own voice is used.",
                    fontSize = 18.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                val rateText = String.format(Locale.getDefault(), "%.1f times normal speed", s.speechRate)
                Text("Speech rate for Android text to speech: $rateText", fontSize = 19.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                Slider(
                    value = s.speechRate,
                    onValueChange = { s.speechRate = (Math.round(it * 10) / 10f) },
                    valueRange = 0.5f..3.0f,
                    steps = 24,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .semantics { contentDescription = "Speech rate"; stateDescription = rateText },
                )
            }
            SettingsPage.ACCURACY -> {
                Toggle("Correct unclear words using an English dictionary (numbers are never changed)", s.wordCorrection) { s.wordCorrection = it }
                Toggle("Experimental fast math engine (XNNPACK). May be faster; turns itself off if a scan fails", s.fastMath) { s.fastMath = it }
                Toggle("Batch scanning: scan several pages, then read them together", s.batchMode) { s.batchMode = it }
            }
            SettingsPage.CAMERA -> {
                Toggle("Spoken positioning prompts", s.guidance) { s.guidance = it }
                Toggle("Vibrate when ready to scan", s.vibration) { s.vibration = it }
                Toggle("Volume buttons take the picture", s.volumeCapture) { s.volumeCapture = it }
                Toggle("Turn the light on automatically in dim places", s.autoLight) { s.autoLight = it }
                Toggle("Tilt prompts (for pages lying flat)", s.tiltHints) { s.tiltHints = it }
                Toggle("Scan automatically when ready", s.autoScan) { s.autoScan = it }
            }
            SettingsPage.ASK -> {
                Section("Answers come from")
                Column(Modifier.selectableGroup()) {
                    for (c in com.willwalsh.blindscan.AskEngineChoice.entries) {
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 56.dp)
                                .selectable(selected = s.askEngine == c, role = Role.RadioButton, onClick = { s.askEngine = c })
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = s.askEngine == c, onClick = null)
                            Text(c.label, fontSize = 19.sp, modifier = Modifier.padding(start = 12.dp))
                        }
                    }
                }
                Toggle("After a spoken question, listen for the next one", s.askListenAgain) { s.askListenAgain = it }
                Text(
                    "BlindScan's online AI needs no account or key. When it answers, the document's text, and the photo " +
                        "for a one-page document, are sent to it and to OpenAI to answer your question. BlindScan's service doesn't keep them. " +
                        "The phone's built-in AI keeps everything on the phone, but isn't on every phone, and isn't on " +
                        "rooted phones or phones with an unlocked bootloader.",
                    fontSize = 18.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            SettingsPage.PROBLEMS -> {
                BigButton("Share crash report", onClick = {
                    val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(android.content.Intent.EXTRA_SUBJECT, "BlindScan crash report")
                        putExtra(android.content.Intent.EXTRA_TEXT, runCatching { crash.readText() }.getOrDefault("(could not read the report)"))
                    }
                    runCatching { context.startActivity(android.content.Intent.createChooser(send, "Share crash report")) }
                })
                BigButton("Delete crash report", onClick = {
                    crash.delete()
                    page = null
                    val view = (context as? android.app.Activity)?.window?.decorView
                    @Suppress("DEPRECATION")
                    view?.announceForAccessibility("Crash report deleted.")
                })
            }
        }
    }
}

@Composable
private fun Section(title: String) {
    Text(
        title, fontSize = 21.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 4.dp).semantics { heading() },
    )
}

@Composable
private fun VoiceChoice(current: Voice, onChange: (Voice) -> Unit) {
    Column(Modifier.selectableGroup()) {
        for ((v, label) in listOf(Voice.SCREEN_READER to "My screen reader", Voice.TEXT_TO_SPEECH to "Android text to speech, with DVR controls")) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .selectable(selected = current == v, role = Role.RadioButton, onClick = { onChange(v) })
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = current == v, onClick = null)
                Text(label, fontSize = 19.sp, modifier = Modifier.padding(start = 12.dp))
            }
        }
    }
}

@Composable
internal fun Toggle(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = value, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 19.sp, modifier = Modifier.weight(1f))
        Switch(checked = value, onCheckedChange = null)
    }
}
