package com.shefo511.iosweather.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.*
import androidx.core.content.FileProvider
import com.shefo511.iosweather.browser.VaultStore
import com.shefo511.iosweather.download.Downloads
import org.json.JSONObject

class DownloadsActivity : GlassActivity() {
    private lateinit var list: LinearLayout
    private val handler = Handler(Looper.getMainLooper())
    private var shown = ""
    private val tick = object : Runnable {
        override fun run() { render(); handler.postDelayed(this, 700) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = screen()
        GlassUi.add(root, GlassUi.text(this, "Downloads", 32f, GlassUi.TEXT, true), 16)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(list)
    }

    override fun onResume() { super.onResume(); shown = ""; handler.post(tick) }
    override fun onPause() { handler.removeCallbacks(tick); super.onPause() }

    private fun state(item: JSONObject): String {
        val id = item.optString("id")
        Downloads.progress[id]?.let { (done, total) ->
            return if (total > 0) "${Downloads.size(done)} of ${Downloads.size(total)} · ${done * 100 / total}%"
            else Downloads.size(done)
        }
        val size = Downloads.size(VaultStore.media(id).length())
        return when (item.optString("state")) {
            "done" -> size
            "failed" -> "Failed · tap to retry"
            else -> "Paused at $size · tap to resume"
        }
    }

    private fun render() {
        val items = Downloads.list()
        val key = items.joinToString { it.optString("id") + state(it) }
        if (key == shown) return
        shown = key
        list.removeAllViews()
        if (items.isEmpty()) list.addView(GlassUi.text(this, "No downloads yet", 15f, GlassUi.MUTED))
        items.forEach { item ->
            val group = glassGroup(20)
            val line = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(8), 0, dp(8)) }
            val video = item.optString("mime").startsWith("video")
            val frame = if (video && item.optString("state") == "done") frame(item.optString("id")) else null
            val picture = if (frame == null) Ios.icon(this, if (video) "play" else "download")
                else ImageView(this).apply { setImageBitmap(frame); scaleType = ImageView.ScaleType.CENTER_CROP }
            line.addView(picture, LinearLayout.LayoutParams(dp(72), dp(46)))
            val text = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), 0, 0, 0) }
            text.addView(GlassUi.text(this, item.optString("name"), 15f).apply { maxLines = 2 })
            text.addView(GlassUi.text(this, state(item), 12f, GlassUi.MUTED))
            line.addView(text, LinearLayout.LayoutParams(0, -2, 1f))
            line.addView(Ios.icon(this, "more") { options(item) }, LinearLayout.LayoutParams(dp(40), dp(40)))
            group.addView(line)
            group.setOnClickListener { tap(item) }
            GlassUi.add(list, group, 10)
        }
    }

    private val frames = HashMap<String, android.graphics.Bitmap?>()
    private fun frame(id: String) = frames.getOrPut(id) {
        runCatching {
            val r = android.media.MediaMetadataRetriever()
            r.setDataSource(VaultStore.media(id).path)
            val b = r.getScaledFrameAtTime(3_000_000, android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC, 240, 160)
            r.release()
            b
        }.getOrNull()
    }

    private fun tap(item: JSONObject) {
        val id = item.optString("id")
        val mime = item.optString("mime")
        when {
            Downloads.progress.containsKey(id) -> Downloads.stop.add(id)
            item.optString("state") != "done" -> Downloads.start(this, id)
            mime.startsWith("video") || mime.startsWith("audio") || mime.startsWith("image") ->
                startActivity(Intent(this, PlayerActivity::class.java).putExtra("id", id).putExtra("mime", mime))
            else -> external(item, Intent.ACTION_VIEW)
        }
    }

    private fun external(item: JSONObject, action: String) {
        val uri = FileProvider.getUriForFile(this, "$packageName.files", VaultStore.media(item.optString("id")),
            item.optString("name"))
        val mime = item.optString("mime").ifEmpty { "*/*" }
        val intent = Intent(action).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        if (action == Intent.ACTION_SEND) intent.setType(mime).putExtra(Intent.EXTRA_STREAM, uri)
        else intent.setDataAndType(uri, mime)
        VaultLock.external = true
        runCatching { startActivity(Intent.createChooser(intent, null)) }
    }

    private fun options(item: JSONObject) {
        val id = item.optString("id")
        val items = mutableListOf<Ios.Item>()
        if (Downloads.progress.containsKey(id)) items.add(Ios.Item("Pause") { Downloads.stop.add(id) })
        if (item.optString("state") == "done") items.add(Ios.Item("Share") { external(item, Intent.ACTION_SEND) })
        items.add(Ios.Item("Delete", true) { Downloads.remove(id); shown = "" })
        Ios.sheet(this, item.optString("name"), items)
    }
}
