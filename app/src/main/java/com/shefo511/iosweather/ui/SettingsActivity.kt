package com.shefo511.iosweather.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.core.content.FileProvider
import com.shefo511.iosweather.update.Updater
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.shefo511.iosweather.BuildConfig
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class SettingsActivity : AppCompatActivity() {
    private lateinit var status: android.widget.TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = GlassUi.page(this)
        GlassUi.add(root, GlassUi.text(this, "Settings", 30f, GlassUi.TEXT, true), 18)
        val about = GlassUi.card(this)
        GlassUi.add(about, GlassUi.text(this, "iOS Weather", 18f, GlassUi.TEXT, true), 4)
        GlassUi.add(about, GlassUi.text(this, "Version " + BuildConfig.VERSION_NAME, 13f, GlassUi.MUTED), 0)
        GlassUi.add(root, about, 14)
        val update = GlassUi.card(this)
        GlassUi.add(update, GlassUi.text(this, "Software Update", 17f, GlassUi.TEXT, true), 4)
        status = GlassUi.text(this, "Check GitHub for the latest release.", 13f, GlassUi.MUTED)
        GlassUi.add(update, status, 10)
        GlassUi.add(update, GlassUi.button(this, "Check for Updates") { checkUpdates(update) }, 0)
        GlassUi.add(root, update, 14)
        GlassUi.add(root, GlassUi.text(this, "Dark appearance is always enabled.", 12f, GlassUi.MUTED), 0)
        setContentView(root)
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
                        val button = GlassUi.button(this, "Download and install") {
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
