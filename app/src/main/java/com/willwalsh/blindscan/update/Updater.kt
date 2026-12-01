package com.willwalsh.blindscan.update

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Updates straight from the app's GitHub releases, like SandFly: check for a newer version, show
 * what's new from the release notes, and download and install it. Android always asks you to
 * confirm the install, because the app doesn't come from the Play Store.
 */
object Updater {
    data class Update(val version: String, val notes: List<String>, val apkUrl: String)

    /** The newer version, once a check has found one. */
    val available = mutableStateOf<Update?>(null)
    /** What's happening, in words: "Checking for updates.", "Downloading, 40 percent." */
    val status = mutableStateOf("")
    val busy = mutableStateOf(false)

    private lateinit var app: Context
    private lateinit var repo: String
    private lateinit var apkName: String
    private lateinit var appName: String
    private lateinit var current: String
    private var icon = 0
    private lateinit var activity: Class<*>
    var say: (String) -> Unit = {}
    /** Set when the update notification is tapped, so the app opens Settings, Updates. */
    val openRequested = mutableStateOf(false)

    const val EXTRA_OPEN_UPDATES = "open_updates"
    private const val CHANNEL = "updates"
    private const val NOTIFY_ID = 4711

    fun configure(context: Context, repo: String, apkName: String, appName: String, version: String, icon: Int, activity: Class<*>) {
        app = context.applicationContext; this.repo = repo; this.apkName = apkName; this.appName = appName
        current = version; this.icon = icon; this.activity = activity
    }

    val currentVersion: String get() = current

    private val prefs get() = app.getSharedPreferences("updates", Context.MODE_PRIVATE)
    var automatic: Boolean
        get() = prefs.getBoolean("automatic", true)
        set(v) { prefs.edit().putBoolean("automatic", v).apply(); schedule() }

    /** Showing the release notes of the new version, as their own screen. */
    val notesOpen = mutableStateOf(false)

    /**
     * Checks quietly, at app start and every 15 minutes in the background (the shortest Android
     * allows), and sends a notification the first time a new version shows up.
     */
    suspend fun checkQuietly() {
        if (!automatic) return
        val u = runCatching { find() }.getOrNull() ?: return
        available.value = u
        if (prefs.getString("notified", "") != u.version) { notify(u); prefs.edit().putString("notified", u.version).apply() }
    }

    /** Starts or stops the background checks, following Check for updates automatically. */
    fun schedule() {
        val wm = androidx.work.WorkManager.getInstance(app)
        if (!automatic) { wm.cancelUniqueWork("update-check"); return }
        val req = androidx.work.PeriodicWorkRequestBuilder<UpdateCheck>(15, java.util.concurrent.TimeUnit.MINUTES)
            .setConstraints(androidx.work.Constraints.Builder().setRequiredNetworkType(androidx.work.NetworkType.CONNECTED).build())
            .build()
        wm.enqueueUniquePeriodicWork("update-check", androidx.work.ExistingPeriodicWorkPolicy.KEEP, req)
    }

    /** The Check for new updates button. */
    suspend fun checkNow() {
        busy.value = true
        status.value = "Checking for updates."
        try {
            val u = find()
            prefs.edit().putLong("last_check", System.currentTimeMillis()).apply()
            available.value = u
            status.value = if (u == null) "$appName is up to date. You have version $current."
                else "Version ${u.version} is available. You have version $current."
        } catch (e: Exception) {
            status.value = "Couldn't check for updates. Check your internet connection and try again."
        } finally { busy.value = false }
        say(status.value)
    }

    private suspend fun find(): Update? = withContext(Dispatchers.IO) {
        val latest = JSONObject(get("https://api.github.com/repos/$repo/releases/latest"))
        val version = latest.optString("tag_name").removePrefix("v")
        if (version.isBlank() || compare(version, current) <= 0) return@withContext null
        val assets = latest.optJSONArray("assets")
        var url = "https://github.com/$repo/releases/download/v$version/$apkName"
        if (assets != null) for (i in 0 until assets.length()) {
            val a = assets.getJSONObject(i)
            if (a.optString("name") == apkName) url = a.optString("browser_download_url", url)
        }
        val notes = runCatching { notesSince(get("https://raw.githubusercontent.com/$repo/v$version/docs/release-notes.md")) }
            .getOrElse { listOf("Release notes aren't available right now.") }
        Update(version, notes, url)
    }

    /** Every release notes section newer than the version you have, as plain lines to read. */
    private fun notesSince(md: String): List<String> {
        val out = ArrayList<String>()
        var keep = false
        for (raw in md.lines()) {
            val line = raw.trim()
            val v = Regex("^##\\s+Version\\s+([0-9.]+)").find(line)?.groupValues?.get(1)
            if (v != null) { keep = compare(v, current) > 0; if (keep) out.add("Version $v"); continue }
            if (!keep || line.isEmpty() || line.startsWith("# ")) continue
            out.add(line.removePrefix("- ").replace("**", "").replace("`", ""))
        }
        return out
    }

    private fun compare(a: String, b: String): Int {
        val x = a.split('.').map { it.toIntOrNull() ?: 0 }; val y = b.split('.').map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(x.size, y.size)) { val d = x.getOrElse(i) { 0 } - y.getOrElse(i) { 0 }; if (d != 0) return d }
        return 0
    }

    private fun get(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.setRequestProperty("User-Agent", "$appName/$current (https://github.com/$repo)")
        c.setRequestProperty("Accept", "application/vnd.github+json")
        c.connectTimeout = 15000; c.readTimeout = 20000
        try {
            if (c.responseCode !in 200..299) throw java.io.IOException("HTTP ${c.responseCode}")
            return c.inputStream.bufferedReader().readText()
        } finally { c.disconnect() }
    }

    private fun notify(u: Update) {
        val nm = app.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Updates", NotificationManager.IMPORTANCE_DEFAULT))
        val open = PendingIntent.getActivity(app, 1, Intent(app, activity).putExtra(EXTRA_OPEN_UPDATES, true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(app, CHANNEL).setSmallIcon(icon)
            .setContentTitle("$appName ${u.version} is available")
            .setContentText("Tap to see what's new and install the update.")
            .setContentIntent(open).setAutoCancel(true).build()
        runCatching { NotificationManagerCompat.from(app).notify(NOTIFY_ID, n) }
    }

    /** The Download and install update button. */
    suspend fun install(u: Update) {
        if (!app.packageManager.canRequestPackageInstalls()) {
            status.value = "First allow $appName to install updates. Turn on Allow from this source, then come back and choose Download and install update again."
            say(status.value)
            runCatching {
                app.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${app.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            return
        }
        busy.value = true
        status.value = "Downloading version ${u.version}."
        say(status.value)
        try {
            withContext(Dispatchers.IO) {
                val pi = app.packageManager.packageInstaller
                val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
                params.setAppPackageName(app.packageName)
                val id = pi.createSession(params)
                try {
                pi.openSession(id).use { session ->
                    val c = URL(u.apkUrl).openConnection() as HttpURLConnection
                    c.setRequestProperty("User-Agent", "$appName/$current")
                    c.instanceFollowRedirects = true
                    c.connectTimeout = 15000; c.readTimeout = 30000
                    if (c.responseCode !in 200..299) throw java.io.IOException("HTTP ${c.responseCode}")
                    val total = c.contentLengthLong
                    var done = 0L; var lastSaid = 0
                    session.openWrite("update.apk", 0, if (total > 0) total else -1).use { out ->
                        c.inputStream.use { input ->
                            val buf = ByteArray(64 * 1024)
                            while (true) {
                                val n = input.read(buf); if (n < 0) break
                                out.write(buf, 0, n); done += n
                                if (total > 0) {
                                    // The status is read out by the screen reader each time it changes,
                                    // so it moves in steps of 10 percent, not on every bit of the download.
                                    val pct = (done * 100 / total).toInt()
                                    if (pct >= lastSaid + 10 && pct < 100) {
                                        lastSaid = pct - pct % 10
                                        status.value = "Downloading, $lastSaid percent."
                                    }
                                }
                            }
                        }
                        session.fsync(out)
                    }
                    c.disconnect()
                    val done2 = PendingIntent.getBroadcast(app, id, Intent(app, InstallResult::class.java),
                        PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0))
                    session.commit(done2.intentSender)
                }
                } catch (e: Exception) {
                    // A download that failed leaves nothing half-installed behind.
                    runCatching { pi.abandonSession(id) }
                    throw e
                }
            }
            status.value = "Downloaded. Confirm the install when Android asks."
            say(status.value)
        } catch (e: Exception) {
            status.value = "The update didn't download. Check your internet connection and try again."
            say(status.value)
        } finally { busy.value = false }
    }

    internal fun result(text: String) { status.value = text; say(text) }
}

/** Android's answer to an install: ask you to confirm, or say what went wrong. */
/** The background check, run by Android every 15 minutes or so while there's a connection. */
class UpdateCheck(context: Context, params: androidx.work.WorkerParameters) : androidx.work.CoroutineWorker(context, params) {
    override suspend fun doWork(): Result { runCatching { Updater.checkQuietly() }; return Result.success() }
}

class InstallResult : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                @Suppress("DEPRECATION")
                val confirm = intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT) ?: return
                confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { context.startActivity(confirm) }
            }
            PackageInstaller.STATUS_SUCCESS -> Updater.result("Update installed.")
            PackageInstaller.STATUS_FAILURE_ABORTED -> Updater.result("Install cancelled. Choose Download and install update to try again.")
            PackageInstaller.STATUS_FAILURE_CONFLICT, PackageInstaller.STATUS_FAILURE_INCOMPATIBLE ->
                Updater.result("The update couldn't be installed over this copy of the app.")
            PackageInstaller.STATUS_FAILURE_STORAGE -> Updater.result("Not enough storage space to install the update.")
            else -> Updater.result("The update didn't install. Try again in a moment.")
        }
    }
}
