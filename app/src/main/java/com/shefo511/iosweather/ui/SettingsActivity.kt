package com.shefo511.iosweather.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.core.content.FileProvider
import com.shefo511.iosweather.update.Updater
import com.shefo511.iosweather.download.DownloadService
import com.shefo511.iosweather.download.Downloads
import android.widget.LinearLayout
import com.shefo511.iosweather.BuildConfig
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class SettingsActivity : GlassActivity() {
    private lateinit var status: android.widget.TextView
    private lateinit var bar: android.widget.ProgressBar
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = screen()
        GlassUi.add(root, GlassUi.text(this, "Settings", 32f, GlassUi.TEXT, true), 16)
        val general = glassGroup()
        general.addView(row("Wallpaper") { startActivity(Intent(this, WallpapersActivity::class.java)) })
        general.addView(row("Change Passcode") { startActivity(Intent(this, PasscodeActivity::class.java)) })
        GlassUi.add(root, general, 16)
        val update = glassGroup()
        update.addView(row("Check for Updates") { checkUpdates(update) })
        status = GlassUi.text(this, "Version " + BuildConfig.VERSION_NAME, 13f, GlassUi.MUTED)
        GlassUi.add(update, status, 8)
        bar = android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        bar.visibility = android.view.View.GONE
        GlassUi.add(update, bar, 10)
        GlassUi.add(root, update, 0)
    }
    private var action: android.view.View? = null

    private fun checkUpdates(container: LinearLayout) {
        status.text = "Checking…"
        action?.let { container.removeView(it) }
        thread {
            try {
                val conn = URL("https://api.github.com/repos/shefo511/IOS-WEATHER/releases/latest")
                    .openConnection() as HttpURLConnection
                conn.connectTimeout = 10000; conn.readTimeout = 10000
                conn.setRequestProperty("Accept", "application/vnd.github+json")
                if (conn.responseCode != 200) error("Update server returned " + conn.responseCode + ".")
                val release = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                conn.disconnect()
                val tag = release.getString("tag_name")
                val assets = release.getJSONArray("assets")
                val apk = (0 until assets.length()).map { assets.getJSONObject(it) }
                    .firstOrNull { it.getString("name").endsWith(".apk") }
                runOnUiThread {
                    if (!Updater.isNewer(tag, BuildConfig.VERSION_NAME)) {
                        status.text = "You're up to date (" + BuildConfig.VERSION_NAME + ")."
                    } else if (apk == null) {
                        status.text = tag + " has no installable file yet."
                    } else {
                        status.text = "Available: " + tag
                        val button = row("Download and install") {
                            download(apk.getString("browser_download_url"), apk.optString("digest"))
                        }
                        action = button
                        GlassUi.add(container, button, 0)
                    }
                }
            } catch (_: java.io.IOException) {
                runOnUiThread { status.text = "No connection. Check your network and try again." }
            } catch (e: Exception) {
                runOnUiThread { status.text = e.message ?: "Could not check for updates." }
            }
        }
    }

    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private var watching = false
    private val watch = object : Runnable {
        override fun run() {
            val now = Downloads.update
            if (now != null) {
                val (done, total) = now
                bar.visibility = android.view.View.VISIBLE
                bar.progress = if (total > 0) (done * 100 / total).toInt() else 0
                status.text = if (total > 0) "${Downloads.size(done)} of ${Downloads.size(total)} · ${done * 100 / total}%"
                    else Downloads.size(done)
                watching = true
            } else if (watching) {
                Downloads.updateStatus?.let {
                    bar.visibility = android.view.View.GONE
                    status.text = if (it == "ready") "Ready. Tap the notification or Install." else it
                    watching = false
                    if (it == "ready") install()
                }
            }
            handler.postDelayed(this, 400)
        }
    }

    override fun onResume() { super.onResume(); watching = watching || Downloads.update != null; handler.post(watch) }
    override fun onPause() { handler.removeCallbacks(watch); super.onPause() }

    private fun install() {
        val file = java.io.File(cacheDir, "updates/update.apk")
        if (!file.exists()) return
        val uri = FileProvider.getUriForFile(this, "$packageName.files", file)
        VaultLock.external = true
        startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
    }

    private fun download(url: String, digest: String) {
        if (!packageManager.canRequestPackageInstalls()) {
            status.text = "Allow installs from this app, then tap again."
            VaultLock.external = true
            startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName")))
            return
        }
        askNotifications()
        status.text = "Downloading…"
        watching = true
        Downloads.updateStatus = null
        startForegroundService(Intent(this, DownloadService::class.java).putExtra("update", url).putExtra("digest", digest))
    }
}
