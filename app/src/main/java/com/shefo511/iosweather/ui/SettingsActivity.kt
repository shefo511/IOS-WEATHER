package com.shefo511.iosweather.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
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
    private fun checkUpdates(container: LinearLayout) {
        status.text = "Checking…"
        thread {
            try {
                val conn = URL("https://api.github.com/repos/shefo511/IOS-WEATHER/releases/latest")
                    .openConnection() as HttpURLConnection
                conn.connectTimeout = 10000; conn.readTimeout = 10000
                conn.setRequestProperty("Accept", "application/vnd.github+json")
                val release = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                conn.disconnect()
                val tag = release.optString("tag_name")
                val page = release.optString("html_url")
                val notes = release.optString("body").take(160)
                runOnUiThread {
                    if (tag.isNotBlank() && tag.removePrefix("v") != BuildConfig.VERSION_NAME) {
                        status.text = "Available: " + tag + "\n" + notes
                        GlassUi.add(container, GlassUi.button(this, "View release and download") {
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(page)))
                        }, 0)
                    } else status.text = "You're up to date (" + BuildConfig.VERSION_NAME + ")."
                }
            } catch (_: Exception) {
                runOnUiThread { status.text = "Could not check right now. Please try again later." }
            }
        }
    }
}
