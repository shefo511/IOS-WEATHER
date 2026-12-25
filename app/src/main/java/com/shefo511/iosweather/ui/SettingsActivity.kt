package com.shefo511.iosweather.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.core.content.FileProvider
import com.shefo511.iosweather.update.Updater
import android.widget.LinearLayout
import com.shefo511.iosweather.BuildConfig
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class SettingsActivity : GlassActivity() {
    private lateinit var status: android.widget.TextView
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
        GlassUi.add(update, status, 12)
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

    private var downloading = false

    private fun download(url: String, digest: String) {
        if (!packageManager.canRequestPackageInstalls()) {
            status.text = "Allow installs from this app, then tap again."
            VaultLock.external = true
            startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName")))
            return
        }
        if (downloading) return
        downloading = true
        status.text = "Downloading…"
        thread {
            try {
                val file = Updater.download(applicationContext, url, digest)
                val uri = FileProvider.getUriForFile(this, "$packageName.files", file)
                runOnUiThread {
                    status.text = "Ready to install."
                    VaultLock.external = true
                    startActivity(Intent(Intent.ACTION_VIEW)
                        .setDataAndType(uri, "application/vnd.android.package-archive")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
                }
            } catch (_: java.io.IOException) {
                runOnUiThread { status.text = "Download failed. Please try again." }
            } catch (e: Exception) {
                runOnUiThread { status.text = e.message ?: "Update failed." }
            } finally {
                downloading = false
            }
        }
    }
}
